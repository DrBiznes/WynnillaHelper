# Wynnilla Helper: how it works, settings and development

## What it does

The first time you join a Wynncraft world with a character selected, the helper:

1. Adds one Wynntils info box named `Wynnilla (Helper)`.
2. Fills in the info box content and enabled template for your current class, and swaps them when
   you change class. One box covers all five classes.
3. Sets text shadow to none and moves the box to the Action Bar render layer.
4. Places it at a fixed distance from the centre and bottom of the screen, and recalculates that
   whenever the window size or GUI scale changes.
5. Shows a toast once to say it worked.

If the Wynnilla resource pack is not enabled, it hides its info box (so no missing glyphs are drawn)
and shows a toast telling you so. The box comes back as soon as the pack is enabled again. The
pack is recognised by its `wynnilla` namespace, so any version of it works.

### Dark theme with WynnEdits

If [Respackopts](https://modrinth.com/mod/respackopts) is installed, the helper keeps Wynnilla's
Respackopts `theme` option in step with the WynnEdits Dark Theme resource pack:

- WynnEdits Dark Theme turned on: `theme` is set to `dark` and resources are reloaded, with a
  toast.
- WynnEdits Dark Theme turned off: `theme` goes back to its default, but only if the helper was the
  one that set it to `dark`.

Any version of WynnEdits Dark Theme is recognised: the pack's file name, title or description must
mention both "WynnEdits" and "Dark". The helper only acts when that pack is turned on or off (the
last seen state is stored in the config), so a theme you pick by hand afterwards is left alone.

Info boxes you already set up by hand are left alone. Disable or delete them yourself in
Wynntils' overlay settings, otherwise Wynnilla is drawn twice.

Everything is written into the normal Wynntils config, so the box keeps working for the last class
you played if the helper is removed.

## Settings

`config/wynnillahelper/config.json`:

| Key | Default | Meaning |
| --- | --- | --- |
| `offsetFromCenterX` | `-116` | Left edge of the box, GUI pixels from the screen centre |
| `offsetFromBottomY` | `-113` | Top edge of the box, GUI pixels from the screen bottom |
| `boxWidth` / `boxHeight` | `12` / `15` | Info box size |
| `contentBaseUrl` | Wynnilla site | Where the `.infobox` files are downloaded from |
| `setupDone` | `false` | Set after the first setup; set back to `false` to see the toast again |
| `matchWynnEditsTheme` | `true` | Switch Wynnilla's theme to dark while WynnEdits Dark Theme is enabled (needs Respackopts) |
| `wynnEditsDarkSeen`, `themeSetByHelper` | `false` | Internal state for the theme switch; leave as is |

The default offsets are based on a hand-placed setup at 2560x1440, GUI scale 2, moved half a GUI
pixel left and down. The position is always rounded to a whole GUI pixel, so the box lands on
whole physical pixels at every GUI scale; fractional offsets in the file are rounded.

The file is read once at launch. Restart the game after editing it.

## Building

```
./gradlew build
```

The jar is written to `build/libs/`. Gradle itself runs on Java 25 (required by Loom); the mod is
compiled for Java 21 on Minecraft 1.21.11. Both JDKs need to be installed or available to Gradle's
toolchain support.

`build` also runs the unit tests. To run only those:

```
./gradlew test
```

## Testing

### Unit tests

`src/test/java/com/wynnillahelper/layout/LayoutTest.java` covers the placement maths. It rebuilds
Wynntils' bottom-middle screen section the same way `OverlayManager.calculateSections` does
(integer division by three) and checks that:

- the reference 1280x720 screen gives horizontal offset `98.0`, vertical `14.5`;
- the box lands at the same distance from the centre and bottom at a range of window sizes;
- fractional offsets are rounded to whole GUI pixels.

If you change the default offsets in `HelperConfig`, update `DX` / `DY` and the expected offsets
in this test.

### Dev client

```
./gradlew runClient
```

This starts Minecraft with the mod and the Wynntils build named by `wynntils_version` in
`gradle.properties`. The game directory is `run/`.

The dev client uses an offline account, so it cannot join Wynncraft. It is only good for checking
that the mod loads alongside Wynntils. In `run/logs/latest.log` look for:

- No errors from `wynnillahelper` or about a missing Wynntils class.
- Five files in `run/config/wynnillahelper/cache/`: the content download worked.

### In-game test

Everything past loading needs a real launcher profile and a Wynncraft character.

1. Use a 1.21.11 Fabric profile with Fabric API, Wynntils and the Wynnilla UI resource pack
   enabled.
2. Copy `build/libs/wynnillahelper-<version>+mc1.21.11.jar` into the profile's `mods` folder.
3. If the profile already has hand-made Wynnilla info boxes, disable them in Wynntils' overlay
   settings.
4. Join Wynncraft and pick a character.

What to check:

| Check | Expected |
| --- | --- |
| First join | Toast "Info box set up: \<Class\>" and a new `Wynnilla (Helper)` info box in Wynntils' overlay settings |
| Position | Wynnilla's HUD lines up with the vanilla hotbar area |
| Resize the window, change GUI scale, toggle fullscreen | The HUD stays lined up |
| Switch to a character of another class | The same box changes content; no second box is added |
| Rejoin | No toast, no new box |
| Disable the Wynnilla resource pack while in game | Toast "Pack off. Info box hidden."; the box disappears |
| Enable it again | The box comes back without rejoining |
| With Respackopts, Wynnilla theme on default, enable WynnEdits Dark Theme | Resources reload, toast "Theme: dark", the `.rpo` next to the Wynnilla zip says `theme: "dark"` |
| Disable WynnEdits Dark Theme again | Theme goes back to default |
| Set the theme by hand afterwards, restart | Your choice is kept |

### Starting over

To repeat the first-run path:

1. Delete the `Wynnilla (Helper)` info box in Wynntils' overlay settings.
2. Set `setupDone` to `false` in `config/wynnillahelper/config.json` (or delete the file).
3. Optionally delete `config/wynnillahelper/cache/` to force the content to be downloaded again
   before it can be used.

### When something goes wrong

All log lines come from the `wynnillahelper` logger in the profile's `logs/latest.log`.

- `Wynnilla Helper stopped: could not update the Wynntils info box` plus a stack trace: a Wynntils
  call failed, most likely because Wynntils changed. The helper stays off until the next launch.
  The fix goes in `wynntils/InfoBoxController.java`.
- Toast "Download failed: \<Class\>": the download failed and there is no cached
  copy. Check `contentBaseUrl` and the network.

## Code layout

| Package | Touches | Purpose |
| --- | --- | --- |
| `layout`, `content`, `HelperConfig` | nothing | Placement maths, content download and cache, settings |
| `wynntils` | Wynntils API | The only place that calls Wynntils |
| `platform` | Minecraft | The only place that calls Minecraft (window size, toast, packs) |
| `respackopts` | Respackopts (reflection) | The only place that touches Respackopts; optional, failures just turn the theme sync off |

`WynnillaHelperClient` wires these together at startup and calls `HelperController.tick()` at the
end of every client tick. `HelperController` decides when the box needs reapplying: first join,
class change, new content, or a change in the scaled window size (which covers both window
resizes and GUI scale changes). There are no mixins: Wynntils recalculates its screen sections at
the end of Minecraft's own resize, so they are always up to date by the next tick.

### How placement works

Wynntils stores an overlay position as an offset inside one of nine screen sections, and it works
out those sections with integer division. A stored offset therefore does not mean the same
on-screen position at every window size. The helper instead keeps a fixed target (distance from
the screen centre and bottom), and each time the screen changes it reads Wynntils' actual
bottom-middle section and writes the offsets that land the box on that target.

### How content works

The info box text is not in this jar or in the resource pack. `ContentStore` downloads the five
`<class>.infobox` files from `contentBaseUrl` on a background thread at launch, checks they look
like Wynnilla content, and caches them in `config/wynnillahelper/cache/`. The cached copy is used
straight away on the next launch and replaced when a newer download succeeds.

## Updating to 26.x

Minecraft 26.1+ is unobfuscated and needs Java 25. The update is:

1. `gradle.properties`: bump `minecraft_version`, `minecraft_version_range`, `fabric_api_version`,
   `loader_version`/`loom_version` if needed, `java_version=25`, and `wynntils_version` to the
   Modrinth id of the matching Wynntils build.
2. `build.gradle`: change the plugin id to `net.fabricmc.fabric-loom`, delete the `mappings` line,
   and rename `modImplementation` / `modCompileOnly` / `modLocalRuntime` to
   `implementation` / `compileOnly` / `localRuntime`.
3. Recompile. Any breakage will be in `platform/McBridge.java` (Minecraft) or
   `wynntils/InfoBoxController.java` (Wynntils). The helper does no rendering, so the
   `GuiGraphics` changes in 26.x do not affect it.

`fabric.mod.json` takes its versions from `gradle.properties`.

## Licence

MIT. Wynnilla and Wynntils belong to their respective authors.
