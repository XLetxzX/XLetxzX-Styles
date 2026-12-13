# XLetxzX Visual´s 1.5 (Fabric)

For Minecraft 26.3, 26.2, 1.21.11, 1.21.8 and 1.21.4. Needs Fabric API.
Download: take ONE file `XLetxzX-Visuals-1.5-(your Minecraft version).jar` from the [newest release](https://github.com/XLetxzX/XLetxzX-Visuals/releases/latest) and put it into your mods folder.
Menu key: Right Shift, zoom: C (change both under Options > Controls > Key Binds > XLetxzX Visual´s).

## Source code
One source code for every Minecraft version:
- `src/java` - all Java code (menu, HUD, Extras, mixins), Mojang names
- `src/res` - textures, fonts, shaders, fabric.mod.json (`src/res14`: effect files only for 1.21.4)
- `versions/(version)/swaps.txt` - names that are different in this Minecraft version
- `stubs` - Mod Menu API stubs, only for compiling

Code that is only for some versions is marked with `//#if MC >= 1.21.9` ... `//#endif` (explained in `build.gradle`).

## Build
Needs Java 25. All versions: `gradlew buildAll`, one version: `gradlew :1.21.11:modJar`.
Result: `build/libs/XLetxzX-Visuals-1.5-(version).jar`.

## License
All Rights Reserved. You may not copy, redistribute, sell or give away this mod or its source code. See LICENSE.txt.