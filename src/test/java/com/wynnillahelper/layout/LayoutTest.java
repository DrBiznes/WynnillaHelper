package com.wynnillahelper.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LayoutTest {
    private static final float DX = -116f;
    private static final float DY = -113f;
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
        // the default is half a GUI pixel further left and down so the box sits on a whole GUI pixel.
        int width = 1280;
        int height = 720;
        int[] s = bottomMiddle(width, height);

        Layout.Target target = Layout.target(width, height, DX, DY);

        assertEquals(98.0f, Layout.horizontalOffset(target.x(), s[0]), 0.0001f);
        assertEquals(14.5f, Layout.verticalOffset(target.y(), s[1], s[3], BOX_HEIGHT), 0.0001f);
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

            Layout.Target target = Layout.target(width, height, DX, DY);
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
    void roundsFractionalOffsetsToWholeGuiPixels() {
        // -113.5 was the default up to 0.1.1 and is still in older config files
        Layout.Target target = Layout.target(853, 480, -116.5f, -113.5f);

        assertEquals(426 - 116, target.x(), 0.0001f);
        assertEquals(480 - 113, target.y(), 0.0001f);
    }
}
