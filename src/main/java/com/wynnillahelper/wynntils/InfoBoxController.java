package com.wynnillahelper.wynntils;

import com.wynnillahelper.HelperConfig;
import com.wynnillahelper.layout.Layout;
import com.wynntils.core.components.Managers;
import com.wynntils.core.components.Models;
import com.wynntils.core.consumers.overlays.Overlay;
import com.wynntils.core.consumers.overlays.OverlayPosition;
import com.wynntils.core.consumers.overlays.OverlaySize;
import com.wynntils.core.consumers.overlays.SectionCoordinates;
import com.wynntils.core.persisted.config.Config;
import com.wynntils.core.persisted.config.OverlayGroupHolder;
import com.wynntils.features.overlays.InfoBoxFeature;
import com.wynntils.models.character.type.ClassType;
import com.wynntils.overlays.infobox.InfoBoxOverlay;
import com.wynntils.utils.render.type.HorizontalAlignment;
import com.wynntils.utils.render.type.TextShadow;
import com.wynntils.utils.render.type.VerticalAlignment;
import com.wynntils.utils.type.RenderElementType;
import java.util.List;
import java.util.Objects;

/**
 * Every Wynntils call in the mod lives here. It only uses Wynntils' public
 * config and overlay API, the same calls its own "Add Info Box" button makes.
 */
public final class InfoBoxController {
    /** Custom name that marks the info box this mod owns. */
    public static final String MANAGED_NAME = "Wynnilla (Helper)";

    /** Stand-in class name used in the enabled template while the box must stay hidden. */
    private static final String HIDDEN_CLASS = "Hidden";

    private static final float EPSILON = 0.001f;

    /** Outcome of {@link #apply}. */
    public enum Result {
        /** Wynntils is not ready yet, try again later. */
        NOT_READY,
        /** The box is up to date and nothing is waiting to be written to disk. */
        UP_TO_DATE,
        /** The box was changed in memory; call {@link #save} once things have settled. */
        NEEDS_SAVE
    }

    private InfoBoxController() {}

    /** Writes the Wynntils config to disk. */
    public static void save() {
        Managers.Config.saveConfig();
    }

    /** The current class as Wynntils names it ("Warrior"), or null when no character is active. */
    public static String currentClassName() {
        if (!Models.WorldState.onWorld() || !Models.Character.hasCharacter()) return null;

        ClassType classType = Models.Character.getClassType();
        if (classType == null || classType == ClassType.NONE) return null;

        return classType.getName();
    }

    /**
     * Creates the managed info box if needed and brings its content, style, layer and position up
     * to date. Changes to an existing box are only made in memory, the caller decides when to
     * {@link #save}. A newly created box is saved straight away so it is never left unnamed on disk.
     */
    public static Result apply(
            String className, String content, HelperConfig config, boolean hidden, int scaledWidth, int scaledHeight) {
        InfoBoxFeature feature = Managers.Feature.getFeatureInstance(InfoBoxFeature.class);
        if (feature == null || Managers.Overlay.getSections().size() < 9) return Result.NOT_READY;

        OverlayGroupHolder group = Managers.Overlay.getFeatureOverlayGroups(feature).stream()
                .filter(holder -> holder.getOverlayClass() == InfoBoxOverlay.class)
                .findFirst()
                .orElse(null);
        if (group == null) return Result.NOT_READY;

        InfoBoxOverlay box = findManaged(group);
        boolean created = box == null;
        if (created) {
            box = createBox(group);
        }

        boolean changed = false;

        changed |= set(box, "content", content);
        // While hidden, compare against a class name that never matches so the template is false
        changed |= set(box, "enabledTemplate", enabledTemplate(hidden ? HIDDEN_CLASS : className));
        changed |= set(box, "textShadow", TextShadow.NONE);

        if (Math.abs(box.getWidth() - config.boxWidth) > EPSILON
                || Math.abs(box.getHeight() - config.boxHeight) > EPSILON) {
            changed |= set(box, "size", new OverlaySize(config.boxWidth, config.boxHeight));
        }

        // Wynnilla must draw on the action bar layer so it sits under Wynncraft's own HUD text
        if (box.getRenderElementType() != RenderElementType.ACTION_BAR) {
            box.setRenderOrder(-1);
            set(box, "renderElement", RenderElementType.ACTION_BAR);
            changed = true;
        }

        changed |= updatePosition(box, config, scaledWidth, scaledHeight);

        if (created) {
            save();
            return Result.UP_TO_DATE;
        }

        return changed ? Result.NEEDS_SAVE : Result.UP_TO_DATE;
    }

    /**
     * Hides the managed info box, if there is one, without creating it or touching its content. Used
     * while the Wynnilla resource pack is off: without it the box would draw missing glyphs. The next
     * {@link #apply} shows it again.
     */
    public static Result hide() {
        InfoBoxFeature feature = Managers.Feature.getFeatureInstance(InfoBoxFeature.class);
        if (feature == null) return Result.NOT_READY;

        OverlayGroupHolder group = Managers.Overlay.getFeatureOverlayGroups(feature).stream()
                .filter(holder -> holder.getOverlayClass() == InfoBoxOverlay.class)
                .findFirst()
                .orElse(null);
        if (group == null) return Result.NOT_READY;

        InfoBoxOverlay box = findManaged(group);
        if (box == null) return Result.UP_TO_DATE;

        return set(box, "enabledTemplate", enabledTemplate(HIDDEN_CLASS)) ? Result.NEEDS_SAVE : Result.UP_TO_DATE;
    }

    private static String enabledTemplate(String shownFor) {
        return "and(eq_str(class(false;false);\"" + shownFor + "\"); not(has_no_gui))";
    }

    private static InfoBoxOverlay findManaged(OverlayGroupHolder group) {
        for (Overlay overlay : group.getOverlays()) {
            if (overlay instanceof InfoBoxOverlay infoBox
                    && MANAGED_NAME.equals(infoBox.getCustomName().get())) {
                return infoBox;
            }
        }
        return null;
    }

    private static InfoBoxOverlay createBox(OverlayGroupHolder group) {
        // Same sequence as Wynntils' own "Add Info Box" button
        Managers.Overlay.extendOverlayGroup(group);
        Managers.Config.reloadConfiguration(false);
        Managers.Config.saveConfig();
        Managers.Config.reloadConfiguration(true);

        List<? extends Overlay> overlays = group.getOverlays();
        InfoBoxOverlay box = (InfoBoxOverlay) overlays.get(overlays.size() - 1);
        box.setCustomName(MANAGED_NAME);
        return box;
    }

    /** Returns true if the position had to be changed. */
    private static boolean updatePosition(
            InfoBoxOverlay box, HelperConfig config, int scaledWidth, int scaledHeight) {
        Layout.Target target =
                Layout.target(scaledWidth, scaledHeight, config.offsetFromCenterX, config.offsetFromBottomY);

        SectionCoordinates section = Managers.Overlay.getSection(OverlayPosition.AnchorSection.BOTTOM_MIDDLE);
        float horizontalOffset = Layout.horizontalOffset(target.x(), section.x1());
        float verticalOffset = Layout.verticalOffset(target.y(), section.y1(), section.y2(), config.boxHeight);

        OverlayPosition current = box.getPosition();
        boolean same = current != null
                && current.getAnchorSection() == OverlayPosition.AnchorSection.BOTTOM_MIDDLE
                && current.getHorizontalAlignment() == HorizontalAlignment.LEFT
                && current.getVerticalAlignment() == VerticalAlignment.MIDDLE
                && Math.abs(current.getHorizontalOffset() - horizontalOffset) < EPSILON
                && Math.abs(current.getVerticalOffset() - verticalOffset) < EPSILON;
        if (same) return false;

        set(
                box,
                "position",
                new OverlayPosition(
                        verticalOffset,
                        horizontalOffset,
                        VerticalAlignment.MIDDLE,
                        HorizontalAlignment.LEFT,
                        OverlayPosition.AnchorSection.BOTTOM_MIDDLE));
        return true;
    }

    /** Sets a Wynntils config option by field name, if the value differs. Returns true if it did. */
    @SuppressWarnings("unchecked")
    private static <T> boolean set(Overlay overlay, String fieldName, T value) {
        Config<T> option = (Config<T>) overlay.getConfigOptionFromString(fieldName)
                .orElseThrow(() -> new IllegalStateException("Wynntils overlay has no config option " + fieldName));

        if (Objects.equals(option.get(), value)) return false;

        option.setValue(value);
        return true;
    }
}
