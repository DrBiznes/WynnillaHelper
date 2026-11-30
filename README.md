# Wynnilla Helper

Fabric companion mod for [Wynnilla](https://github.com/wynndex/wynnilla). It hooks into
[Wynntils](https://github.com/Wynntils/Wynntils) and does the Wynnilla info box setup for you.

Status: project skeleton only. No features are implemented yet.

## Building

```
./gradlew build
```

The jar is written to `build/libs/`. Requires JDK 21 for Minecraft 1.21.11.

## Updating to 26.x

Minecraft 26.1+ is unobfuscated and needs Java 25. The update is:

1. `gradle.properties`: bump `minecraft_version`, `minecraft_version_range`, `fabric_api_version`,
   `loader_version`/`loom_version` if needed, `java_version=25`, and `wynntils_version` to the
   Modrinth id of the matching Wynntils build.
2. `build.gradle`: change the plugin id to `net.fabricmc.fabric-loom`, delete the `mappings` line,
   and rename `modImplementation` / `modCompileOnly` / `modLocalRuntime` to
   `implementation` / `compileOnly` / `localRuntime`.

`fabric.mod.json` and the mixin config take their versions from `gradle.properties`.
