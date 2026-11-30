package com.wynnillahelper.layout;

/**
 * Placement maths for the Wynnilla info box.
 *
 * Wynncraft's own HUD is anchored to the horizontal centre and the bottom of the screen in GUI
 * pixels, so the info box must sit at a fixed GUI-pixel offset from those two lines. Wynntils
 * instead stores positions relative to one of nine screen sections whose edges are computed with
 * integer division, so the stored offset that produces the right spot changes with the window
 * size. This class converts between the two.
 *
 * No Minecraft or Wynntils imports: this class is unaffected by version ports.
 */
public final class Layout {
    private Layout() {}

    /** Top-left corner of the info box in GUI pixels. */
    public record Target(float x, float y) {}

    public static Target target(
            int scaledWidth,
            int scaledHeight,
            double guiScale,
            float offsetFromCenterX,
            float offsetFromBottomY,
            boolean snapToPixelGrid) {
        // Vanilla centres HUD elements on width / 2 using integer division.
        float x = (scaledWidth / 2) + offsetFromCenterX;
        float y = scaledHeight + offsetFromBottomY;

        if (snapToPixelGrid && guiScale >= 1) {
            x = (float) (Math.round(x * guiScale) / guiScale);
            y = (float) (Math.round(y * guiScale) / guiScale);
        }

        return new Target(x, y);
    }

    /** Wynntils horizontal offset for a LEFT aligned overlay in a section starting at sectionX1. */
    public static float horizontalOffset(float targetX, float sectionX1) {
        return targetX - sectionX1;
    }

    /** Wynntils vertical offset for a MIDDLE aligned overlay in a section spanning sectionY1..sectionY2. */
    public static float verticalOffset(float targetY, float sectionY1, float sectionY2, float boxHeight) {
        return targetY - (sectionY1 + sectionY2 - boxHeight) / 2f;
    }
}
