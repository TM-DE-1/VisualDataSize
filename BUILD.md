# Building VisualDataSize

VisualDataSize 1.3.3 targets Minecraft 26.4.1 and Java 25. It is compiled against Fabric API 0.170.0+26.4.1; the published mod metadata does not pin a Fabric API version. Fabric Loader still checks Fabric API's own Minecraft compatibility metadata.

Use a JDK 25 installation and run:

    ./gradlew build

The release jar is written to `build/libs/`.

Mod Menu 22.0.0-rc.3 is a development dependency for the optional config screen. It is not bundled and is not required to run the mod.
