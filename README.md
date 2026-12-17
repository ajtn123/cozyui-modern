# CozyUI Modern

A client-side chest theme for Minecraft 26.1.2 on NeoForge. Install [Modern UI](https://modrinth.com/mod/modern-ui) 3.13.0.5 and this mod on the client. No resource pack or server installation is needed.

## Chest prototype

The panel, recessed grids, checkerboard shading and hover outline use untextured geometry submitted through Modern UI’s Minecraft drawing API. Minecraft still renders labels, item stacks and tooltips and handles all inventory actions.

The prototype styles vanilla three-row and six-row chest screens. This includes Ender chests, barrels and any other menu that opens the same vanilla screen with those dimensions. Other row counts, custom subclasses, shulker boxes and dispensers retain their own rendering.

For a standalone comparison, disable CozyUI+ and any companion packs. Installing this mod alone does not unload textures from enabled packs.

## Build

Use JDK 25 and run `./gradlew build` or `.\gradlew.bat build` on Windows. The client JAR is under `build/libs/`. Gradle resolves the pinned Modern UI release from Modrinth. It stays a separate runtime dependency.

## Credits and license

The visual reference is [CozyUI+ by Fogg05](https://github.com/Fogg05/CozyUI-Plus). This independent project contains no CozyUI+ textures or fonts. Its code is licensed under [GPL-3.0-only](LICENSE). The Gradle wrapper retains its upstream license.

Use [Tabler Icons](https://github.com/tabler/tabler-icons) for future controls and include the upstream license with any distributed icons. The chest prototype includes no icons.
