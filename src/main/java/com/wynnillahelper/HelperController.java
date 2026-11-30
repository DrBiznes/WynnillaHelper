package com.wynnillahelper;

import com.wynnillahelper.content.ContentStore;
import com.wynnillahelper.platform.McBridge;
import com.wynnillahelper.wynntils.InfoBoxController;

/**
 * Decides when the managed info box needs (re)applying: on first join, when the class changes,
 * when new content has been downloaded, and when the window size or GUI scale changes (both show
 * up as a change in the scaled window size).
 */
public final class HelperController {
    private static final String PACK_NAMESPACE = "wynnilla";
    private static final String TOAST_TITLE = "Wynnilla Helper";
    /** {@link #appliedKey} while the box is hidden because the resource pack is off. */
    private static final String NO_PACK_KEY = "no-pack";

    private final HelperConfig config;
    private final ContentStore content;

    /**
     * How long the box must stay unchanged before the Wynntils config is written to disk. Dragging
     * the window edge changes the size many times a second, and each save rewrites the whole
     * Wynntils config on the game thread.
     */
    private static final int SAVE_DELAY_TICKS = 20;

    private String appliedKey = "";
    /** Ticks left until the pending save, or 0 when nothing is waiting to be saved. */
    private int saveCountdown = 0;
    private boolean warnedPack = false;
    private boolean warnedContent = false;
    private boolean failed = false;

    public HelperController(HelperConfig config, ContentStore content) {
        this.config = config;
        this.content = content;
    }

    public void tick() {
        if (failed) return;

        try {
            // Runs outside the game too, so a change made just before leaving still gets saved
            if (saveCountdown > 0 && --saveCountdown == 0) {
                InfoBoxController.save();
            }

            if (McBridge.inGame()) {
                update();
            }
        } catch (Throwable t) {
            // Most likely a Wynntils update changed something this mod relies on.
            // Stop for this session instead of spamming or breaking the game.
            failed = true;
            WynnillaHelperClient.LOGGER.error("Wynnilla Helper stopped: could not update the Wynntils info box", t);
            McBridge.toast(TOAST_TITLE, "Setup failed. See log.");
        }
    }

    private void update() {
        // Checked by namespace, not by file name, so any version of the pack counts
        if (!McBridge.hasResourceNamespace(PACK_NAMESPACE)) {
            hideWithoutPack();
            return;
        }
        warnedPack = false;

        String className = InfoBoxController.currentClassName();
        if (className == null) return;

        String text = content.get(className);
        if (text == null) {
            if (content.isRefreshFinished() && !warnedContent) {
                warnedContent = true;
                McBridge.toast(TOAST_TITLE, "Download failed: " + className);
            }
            return;
        }

        int width = McBridge.scaledWidth();
        int height = McBridge.scaledHeight();

        // Wynntils hides the box itself in newer cutscenes (has_no_gui). Older ones only move the
        // camera or put the player in spectator mode, so those are handled here.
        boolean hidden = McBridge.cameraDetached();

        String key = className + "|" + text.hashCode() + "|" + width + "x" + height + "|" + hidden;
        if (key.equals(appliedKey)) return;

        boolean firstSetup = !config.setupDone;
        InfoBoxController.Result result = InfoBoxController.apply(className, text, config, hidden, width, height);
        if (result == InfoBoxController.Result.NOT_READY) {
            return; // try again next tick
        }

        appliedKey = key;
        if (result == InfoBoxController.Result.NEEDS_SAVE) {
            saveCountdown = SAVE_DELAY_TICKS; // restarts on every change, so a resize saves once
        }

        if (firstSetup) {
            config.setupDone = true;
            config.save();

            McBridge.toast(TOAST_TITLE, "Info box set up: " + className);
            WynnillaHelperClient.LOGGER.info("Set up the Wynnilla info box for {}", className);
        }
    }

    /**
     * The resource pack is off: hide the managed box so it does not draw missing glyphs. It is
     * shown again by the normal update as soon as the pack is back.
     */
    private void hideWithoutPack() {
        if (!appliedKey.equals(NO_PACK_KEY)) {
            InfoBoxController.Result result = InfoBoxController.hide();
            if (result == InfoBoxController.Result.NOT_READY) return;

            appliedKey = NO_PACK_KEY;
            if (result == InfoBoxController.Result.NEEDS_SAVE) {
                saveCountdown = SAVE_DELAY_TICKS;
                warnedPack = true;
                McBridge.toast(TOAST_TITLE, "Pack off. Info box hidden.");
                WynnillaHelperClient.LOGGER.info("Wynnilla resource pack not enabled, hid the info box");
            }
        }

        if (!warnedPack && InfoBoxController.currentClassName() != null) {
            warnedPack = true;
            McBridge.toast(TOAST_TITLE, "Enable the Wynnilla UI pack.");
        }
    }
}
