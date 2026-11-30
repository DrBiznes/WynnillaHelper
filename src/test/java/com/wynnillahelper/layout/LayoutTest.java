package com.wynnillahelper.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LayoutTest {
    private static final float DX = -116f;
    private static final float DY = -113.5f;
    private static final float BOX_HEIGHT = 15f;

    /** Wynntils' bottom-middle section, computed the way OverlayManager.calculateSections does. */
    private static int[] bottomMiddle(int width, int height) {
        return new int[] {width / 3, 2 * height / 3, 2 * width / 3, height};
    }

    /** Where Wynntils will draw a LEFT / MIDDLE aligned overlay given the stored offsets. */
    private static float[] renderPosition(int width, int height, float hOffset, float vOffset) {
        int[] s = bottomMiddle(width, height);
        float x = s[0] + hOffset;
        float y = (s[1] + s[3] - BOX_HEIGHT) / 2f + vOffset;
        return new float[] {x, y};
    }

    @Test
    void matchesTheReferencePlacementAt1440pGuiScale2() {
        // 2560x1440 at GUI scale 2. The hand-placed boxes were stored as horizontal 98.5, vertical 14.0;
        // the default is half a GUI pixel further left so the horizontal offset is a whole number.
        int width = 1280;
        int height = 720;
        int[] s = bottomMiddle(width, height);

        Layout.Target target = Layout.target(width, height, 2, DX, DY, true);

        assertEquals(98.0f, Layout.horizontalOffset(target.x(), s[0]), 0.0001f);
        assertEquals(14.0f, Layout.verticalOffset(target.y(), s[1], s[3], BOX_HEIGHT), 0.0001f);
    }

    @Test
    void staysAtTheSameDistanceFromCentreAndBottomAtEverySize() {
        int[][] sizes = {
            {1280, 720}, {960, 540}, {1920, 1080}, {640, 360}, {854, 480}, {683, 384}, {1707, 960}, {1720, 720}, {427, 240}
        };

        for (int[] size : sizes) {
            int width = size[0];
            int height = size[1];
            int[] s = bottomMiddle(width, height);

            Layout.Target target = Layout.target(width, height, 2, DX, DY, true);
            float[] drawn = renderPosition(
                    width,
                    height,
                    Layout.horizontalOffset(target.x(), s[0]),
                    Layout.verticalOffset(target.y(), s[1], s[3], BOX_HEIGHT));

            assertEquals((width / 2) + DX, drawn[0], 0.0001f, width + "x" + height + " x");
            assertEquals(height + DY, drawn[1], 0.0001f, width + "x" + height + " y");
        }
    }

    @Test
    void snapsToWholePhysicalPixels() {
        for (int scale = 1; scale <= 4; scale++) {
            Layout.Target target = Layout.target(853, 480, scale, DX, DY, true);

            assertEquals(Math.round(target.x() * scale), target.x() * scale, 0.0001f, "scale " + scale + " x");
            assertEquals(Math.round(target.y() * scale), target.y() * scale, 0.0001f, "scale " + scale + " y");
        }
    }

    @Test
    void doesNotSnapWhenDisabled() {
        Layout.Target target = Layout.target(853, 480, 3, DX, DY, false);

        assertEquals(426 + DX, target.x(), 0.0001f);
        assertEquals(480 + DY, target.y(), 0.0001f);
    }
}
