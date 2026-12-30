# VisualDataSize 1.3.3

A small client-side Fabric mod for Minecraft 26.4.1.

VisualDataSize adds the size of the current ItemStack's persistent binary NBT data to advanced tooltips (F3 + H).

## What is measured

- `Data` is the exact byte count produced by writing the ItemStack's current persistent NBT tag with Minecraft's binary NBT writer.
- Container data stored inside the ItemStack is included. A full shulker box is therefore larger than an empty one.
- Persistent custom data components from other mods are included when their codecs serialize them into the ItemStack.
- `Nodes` counts the NBT nodes in that tag, including the root.
- `Slot` is the NBT payload size of an `ItemStackWithSlot` entry using slot index 0. It is not the size of an entire inventory or chunk.

The mod does not keep a measurement cache. Every displayed result is calculated from the current ItemStack.

## What is not measured

This is not a disk-size measurement for a complete chunk or region file. It is also not a network-packet size or Java heap measurement.

A server can also have data that the client does not know about. A client-only mod cannot measure data that was never sent to the client.

## Commands

- `/visualdatasize toggle`
- `/visualdatasize slot`
- `/visualdatasize tags`
- `/visualdatasize format bytes`
- `/visualdatasize format kib`
- `/visualdatasize format mib`
- `/visualdatasize format bits`
- `/visualdatasize format smart`

## Configuration

The config file is `config/visualdatasize.properties`.

Mod Menu is optional. If Mod Menu is installed, it provides a simple settings screen.

## Build

Java 25 is required.

```text
./gradlew build
```

The project targets Minecraft 26.4.1 with Fabric Loader 0.20.1, Fabric API 0.170.0+26.4.1 (compile-time version), Fabric Loom 1.20.2, and the Gradle 9.9.4 wrapper. At runtime, the mod does not pin a Fabric API version: Fabric Loader accepts any installed Fabric API version, while Fabric API's own metadata still determines whether that release supports Minecraft 26.4.1. Minecraft 26.4.1 uses Java 25.

## Code and assets

The VisualDataSize source files were written for this project. No Minecraft source files are redistributed here.

The tooltip integration uses Fabric API directly, so it does not replace or cancel Minecraft tooltip methods.

The mod icon is an original project asset generated for VisualDataSize. It is not taken from Minecraft's files or the Minecraft logo.

## License

Original VisualDataSize source code and original project assets are dedicated to the public domain under CC0 1.0 to the extent permitted by law. See `LICENSE`.

Third-party tools and libraries keep their own licenses. See `THIRD-PARTY-NOTICES.md`.

## Minecraft notice

VisualDataSize is an independent third-party mod. It is not official, approved, sponsored, or endorsed by Mojang Studios or Microsoft. Minecraft and related marks remain the property of their respective owners.

## Version & Port series

VisualDataSize ships one build per Minecraft release. The newest version is on `main`;
every other supported Minecraft version has its own branch and its own GitHub Release
with the matching JAR attached. See [docs/VERSIONS.md](docs/VERSIONS.md) for the full
component matrix (Fabric Loader / API / Loom / Gradle / Java per version).

| Minecraft | Mod ver. | Branch | Download |
|-----------|----------|--------|----------|
| 26.4.1 | 1.3.3 | `main` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.3.3-mc26.4.1) |
| 26.4 | 1.3.3 | `mc/26.4` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.3.3-mc26.4) |
| 1.21.11 | 1.4.0 | `mc/1.21.11` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.21.11) |
| 1.21.8 | 1.4.0 | `mc/1.21.8` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.21.8) |
| 1.21.5 | 1.4.0 | `mc/1.21.5` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.21.5) |
| 1.21.4 | 1.4.0 | `mc/1.21.4` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.21.4) |
| 1.21.1 | 1.4.0 | `mc/1.21.1` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.21.1) |
| 1.20.6 | 1.4.0 | `mc/1.20.6` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.20.6) |
| 1.20.4 | 1.4.0 | `mc/1.20.4` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.20.4) |
| 1.20.1 | 1.4.0 | `mc/1.20.1` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.20.1) |
| 1.19.4 | 1.4.0 | `mc/1.19.4` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.19.4) |
| 1.19.2 | 1.4.0 | `mc/1.19.2` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.19.2) |
| 1.18.2 | 1.4.0 | `mc/1.18.2` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.18.2) |
| 1.17.1 | 1.4.0 | `mc/1.17.1` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.17.1) |
| 1.16.5 | 1.4.0 | `mc/1.16.5` | [download](https://github.com/TM-DE-1/VisualDataSize/releases/tag/v1.4.0-mc1.16.5) |

Requires Fabric Loader and Fabric API for the respective Minecraft version.
