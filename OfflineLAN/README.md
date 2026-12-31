# OfflineLAN Helper (Forge 1.14.4)

A starter Forge mod project for Minecraft Java 1.14.4.

## Included

- ForgeGradle build configuration for Forge 1.14.4-28.2.23
- Java 8 source compatibility
- Mod metadata and a minimal mod entry point
- A clean project layout ready for LAN diagnostics and quality-of-life features

## Build requirements

- JDK 8
- Gradle 4.9 or a compatible Gradle 4.x installation
- Internet access for Gradle to download Forge and build dependencies

From this directory, run:

```sh
gradle build
```

The built mod JAR will be in `build/libs/`.

## Install

Copy the built `offlinelan-1.0.0.jar` into the Minecraft instance's `mods` folder, using Forge 1.14.4-28.2.23.

## Important scope

This project does **not** disable, bypass, or alter Microsoft/Minecraft account authentication or the server's online-mode setting. It is a safe starter project for LAN discovery, connection-status display, and troubleshooting features.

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
