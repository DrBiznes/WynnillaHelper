package com.wynnillahelper;

import com.wynnillahelper.platform.McBridge;
import com.wynnillahelper.respackopts.RespackoptsBridge;
import java.util.List;
import java.util.Locale;

/**
 * Switches Wynnilla's Respackopts "theme" option to dark when the WynnEdits Dark Theme resource
 * pack is enabled, and back when it is disabled again (only if this class was the one that
 * switched it).
 *
 * It only acts when WynnEdits Dark Theme is turned on or off, not on every check, so a theme the
 * user picks by hand afterwards is left alone. The last seen state is kept in the config so this
 * also holds across restarts.
 */
public final class ThemeSync {
    private static final String WYNNILLA_RPO_ID = "wynnilla";
    private static final String THEME_OPTION = "theme";
    private static final String DARK = "dark";
    private static final String TOAST_TITLE = "Wynnilla Helper";

    /** Checking once a second is plenty for a change made in the resource pack screen. */
    private static final int CHECK_INTERVAL_TICKS = 20;

    private final HelperConfig config;
    private int countdown = 0;
    private boolean failed = false;

    public ThemeSync(HelperConfig config) {
        this.config = config;
    }

    /**
     * True for any version of WynnEdits Dark Theme: the pack's file name, title or description
     * must mention both "WynnEdits" and "Dark".
     */
    static boolean isWynnEditsDark(String packText) {
        String text = packText.toLowerCase(Locale.ROOT).replaceAll("§.", "");
        return text.contains("wynnedits") && text.contains("dark");
    }

    public void tick() {
        if (failed || !config.matchWynnEditsTheme) return;
        if (--countdown > 0) return;
        countdown = CHECK_INTERVAL_TICKS;

        if (!RespackoptsBridge.isLoaded() || McBridge.reloadingResources()) return;

        try {
            update();
        } catch (Throwable t) {
            // Most likely a Respackopts update changed its internals. Stop for this session.
            failed = true;
            WynnillaHelperClient.LOGGER.warn("Wynnilla Helper: could not sync the Wynnilla theme with Respackopts", t);
        }
    }

    private void update() throws ReflectiveOperationException {
        List<String> packs = McBridge.enabledPackTexts();
        boolean darkPackOn = packs.stream().anyMatch(ThemeSync::isWynnEditsDark);
        if (darkPackOn == config.wynnEditsDarkSeen) return;

        RespackoptsBridge.EnumOption theme = RespackoptsBridge.findEnumOption(WYNNILLA_RPO_ID, THEME_OPTION);
        if (theme == null) return; // Wynnilla not installed (yet) or has no theme option: check again later

        String switchTo = null;
        if (darkPackOn) {
            if (!DARK.equals(theme.value()) && theme.values().contains(DARK)) {
                switchTo = DARK;
            }
        } else if (config.themeSetByHelper && DARK.equals(theme.value())) {
            switchTo = theme.defaultValue();
        }

        config.wynnEditsDarkSeen = darkPackOn;
        config.themeSetByHelper = darkPackOn && (switchTo != null || config.themeSetByHelper);
        config.save();

        if (switchTo != null) {
            RespackoptsBridge.setAndSave(theme, switchTo);
            WynnillaHelperClient.LOGGER.info(
                    "Set the Wynnilla theme to {} (WynnEdits Dark Theme {})", switchTo, darkPackOn ? "on" : "off");
            McBridge.toast(TOAST_TITLE, "Theme: " + switchTo);
        }
    }
}
