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

    /**
     * The target is always a whole GUI pixel, which is a whole physical pixel at every GUI scale.
     * Wynntils draws text at whatever fractional position it is given, so this keeps it sharp.
     */
    public static Target target(
            int scaledWidth, int scaledHeight, float offsetFromCenterX, float offsetFromBottomY) {
        // Vanilla centres HUD elements on width / 2 using integer division.
        float x = Math.round((scaledWidth / 2) + offsetFromCenterX);
        float y = Math.round(scaledHeight + offsetFromBottomY);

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
