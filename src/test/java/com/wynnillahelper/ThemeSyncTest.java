package com.wynnillahelper;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ThemeSyncTest {
    @Test
    void matchesAnyWynnEditsDarkVersion() {
        assertTrue(ThemeSync.isWynnEditsDark("file/WynnEdits - Dark Theme v3.5.zip\nWynnEdits - Dark Theme v3.5\nWynnEdits Dark Theme 3.5"));
        assertTrue(ThemeSync.isWynnEditsDark("file/WynnEdits - Dark Theme v4.0.zip"));
        assertTrue(ThemeSync.isWynnEditsDark("file/WynnEdits_DarkTheme_2.zip"));
        // Renamed file, but the description still names it
        assertTrue(ThemeSync.isWynnEditsDark("file/my-ui.zip\nmy-ui\n§9WynnEdits §8Dark Theme 5.0"));
    }

    @Test
    void ignoresOtherPacks() {
        assertFalse(ThemeSync.isWynnEditsDark("file/Wynnilla UI 1.1.0.zip\nWynnilla UI 1.1.0\nwynndex.github.io/wynnilla"));
        assertFalse(ThemeSync.isWynnEditsDark("file/WynnEdits - Light.zip"));
        assertFalse(ThemeSync.isWynnEditsDark("file/Dark Mode GUI.zip"));
    }
}
