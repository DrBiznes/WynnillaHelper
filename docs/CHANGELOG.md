# Changelog

## 0.1.4 - 2026-11-30

### Added

- The `Wynnilla (Helper)` info box is hidden while the Wynnilla UI resource pack is off, so it no
  longer draws missing glyphs. It comes back as soon as the pack is enabled again, without
  rejoining. The pack is recognised by its `wynnilla` namespace, so any version of it works.
- With [Respackopts](https://modrinth.com/mod/respackopts) installed, Wynnilla's `theme` option is
  switched to `dark` when the WynnEdits Dark Theme resource pack is enabled, and back to the
  default when it is disabled (only if the helper switched it). Any version of WynnEdits Dark Theme
  counts: the pack name or description just needs to mention "WynnEdits" and "Dark". It only acts
  when WynnEdits is turned on or off, so a theme picked by hand is kept. Turn it off with
  `matchWynnEditsTheme` in the config.
- Mod icon, shown in Mod Menu and launchers.

### Changed

- Shorter toasts, e.g. "Info box set up: Warrior", "Pack off. Info box hidden.", "Theme: dark".
  The log keeps the full messages.

## 0.1.3 - 2026-11-30

### Changed

- The Wynntils config is only written to disk when the info box actually changed, and only once it
  has stayed unchanged for a second. Before, it was rewritten on every update, which was up to 20
  times a second while the window was being resized.

## 0.1.2 - 2026-11-30

### Changed

- The default position is half a GUI pixel lower (`offsetFromBottomY` is now `-113`), and the
  position is always rounded to a whole GUI pixel. This replaces the `snapToPixelGrid` setting and
  the GUI scale maths behind it. Existing config files with `-113.5` end up in the same place.

### Removed

- The optional mixin into Wynntils' `OverlayManager.calculateSections`. The per-tick check of the
  scaled window size already catches every resize and GUI scale change.

## 0.1.1 - 2026-11-30

### Fixed

- The box no longer stays on screen during older cutscenes. Wynntils only detects the newer ones,
  so the box is now also hidden while the player is in spectator mode or the camera is attached to
  another entity.

## 0.1.0 - 2026-11-30

First version. For Minecraft 1.21.11 on Fabric, with Wynntils 4.2.x.

### Added

- Automatic Wynnilla setup on first join: adds one Wynntils info box named `Wynnilla (Helper)`,
  with no prompt, and shows a toast once to say it worked.
- One box for all five classes. The content and enabled template follow the class of the current
  character.
- Text shadow set to none and the box moved to the Action Bar render group, as the Wynnilla setup
  guide asks.
- Alignment correction: the box is kept at a fixed distance from the centre and bottom of the
  screen, and its Wynntils offsets are recalculated when the window size or GUI scale changes.
- Optional mixin into Wynntils' `OverlayManager.calculateSections` so the recalculation happens as
  soon as Wynntils updates its screen sections.
- Info box content downloaded from the Wynnilla site at launch and cached in
  `config/wynnillahelper/cache/`. Nothing of Wynnilla's is bundled.
- Toast when the Wynnilla UI resource pack is not enabled, or when the content cannot be
  downloaded.
- Settings file `config/wynnillahelper/config.json` for the offsets, box size, pixel snapping and
  content URL.
- Unit tests for the placement maths.

### Notes

- Info boxes set up by hand are not touched. Disable or delete them yourself.
- The default placement comes from a hand-placed setup at 2560x1440, GUI scale 2, moved half a GUI
  pixel left.
