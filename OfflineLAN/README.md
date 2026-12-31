# OfflineLAN Helper (Forge 1.14.4)

A small client-side diagnostics mod for Minecraft Java 1.14.4 and Forge 28.2.23.

## Current features

- Announces when a world connection is established.
- Identifies whether the client is in single-player/integrated-server or multiplayer.
- Displays the remote network endpoint when Minecraft exposes it.
- Writes connection diagnostics to the client log.

The diagnostic message appears once each time you join a world.

## Build requirements

- JDK 8
- Gradle 4.x compatible with ForgeGradle 3.0.197
- Internet access so Gradle can download Forge and build dependencies

From this directory, run:

```sh
gradle build
```

The JAR should be generated in `build/libs/`.

## Install

Copy the generated `offlinelan-1.0.0.jar` into the `mods` folder of a Minecraft 1.14.4 instance running Forge 28.2.23.

## Important limitations

This mod is a connection-diagnostics helper. It does **not** disable, bypass, or modify Microsoft/Minecraft account authentication, server online-mode, or account checks. It cannot make unsupported/offline authentication sessions join authenticated multiplayer servers.

For ordinary LAN play, use Minecraft's built-in **Open to LAN** feature and connect through the host's LAN address and displayed port, provided both clients and the network support the same game/mod versions.

## Project layout

```
OfflineLAN/
├── build.gradle
├── gradle.properties
├── settings.gradle
├── README.md
└── src/main/
    ├── java/com/example/offlinelan/OfflineLanMod.java
    └── resources/META-INF/mods.toml
```

## Build status

The source has been committed, but no Gradle build has been run in this environment. Treat compilation and in-game behavior as unverified until tested with the stated toolchain.
