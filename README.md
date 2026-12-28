# Fullbright — Fabric 1.21.11

Client-side Fabric mod for Minecraft Java 1.21.11. Requires Java 21, Fabric Loader and Fabric API.

## Included
- Insert opens/closes the menu.
- Click the Fullbright row to toggle gamma boost.
- Restores the previous gamma value when disabled.

## Build
Run `gradle build` with JDK 21 and Gradle 8.14.3 or newer.
Copy `build/libs/Fullbright-0.1.0.jar` to `%appdata%\.minecraft\mods`.

The GitHub Actions workflow builds the JAR and uploads it as an artifact on pushes to main.

Note: this starter source has not yet been compiled or runtime-tested. Verify the build in a clean Minecraft 1.21.11 Fabric instance.
