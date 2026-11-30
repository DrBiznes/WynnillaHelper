package com.wynnillahelper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Settings and first-run state, stored as config/wynnillahelper/config.json.
 * No Minecraft or Wynntils imports: this class is unaffected by version ports.
 */
public final class HelperConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Where the Wynnilla site publishes the generated info box content. */
    public String contentBaseUrl = "https://wynndex.github.io/wynnilla/generated/build/sources/";

    /** Left edge of the info box, in GUI pixels relative to the horizontal centre of the screen. */
    public float offsetFromCenterX = -116f;

    /** Top edge of the info box, in GUI pixels relative to the bottom of the screen. */
    public float offsetFromBottomY = -113f;

    public float boxWidth = 12f;
    public float boxHeight = 15f;

    /**
     * With Respackopts installed: switch Wynnilla to its dark theme while WynnEdits Dark Theme is
     * enabled, and back when it is disabled.
     */
    public boolean matchWynnEditsTheme = true;

    /** Set once the first automatic setup has succeeded. */
    public boolean setupDone = false;

    /** Whether WynnEdits Dark Theme was enabled at the last check, so only changes are acted on. */
    public boolean wynnEditsDarkSeen = false;

    /** Whether the current dark theme was set by the helper rather than by hand. */
    public boolean themeSetByHelper = false;

    private transient Path file;

    public static HelperConfig load(Path file) {
        HelperConfig config = null;
        if (Files.isRegularFile(file)) {
            try {
                config = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), HelperConfig.class);
            } catch (Exception e) {
                WynnillaHelperClient.LOGGER.warn("Could not read {}, using defaults", file, e);
            }
        }
        if (config == null) {
            config = new HelperConfig();
        }
        config.file = file;
        if (!Files.exists(file)) {
            config.save();
        }
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            WynnillaHelperClient.LOGGER.warn("Could not save {}", file, e);
        }
    }
}
