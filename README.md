# VisualDataSize 1.4.0 for Minecraft 1.16.5

A client-side Fabric mod for Minecraft 1.16.5 (supports `>=1.16.2 <1.17`).

VisualDataSize adds the size of the current ItemStack's serialized binary data to advanced tooltips (F3 + H).

This branch is the Minecraft 1.16.5 port. It is part of the VisualDataSize multi-version port series
(see `docs/VERSIONS.md` on the `main` branch for the full version matrix).

## What is measured

- `Data` is the byte count of the ItemStack's persistent NBT tag (`tag` compound) written with Minecraft's binary NBT writer. An item without NBT data shows `Size: 0 B`.
- `Tags` counts the NBT nodes in that tag, including the root.
- `Slot` is the byte count of a serialized inventory entry: the full saved ItemStack (`id`, `Count`, `tag`) plus a `Slot` byte, as stored in container/inventory NBT. It is not the size of an entire inventory or chunk.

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

Mod Menu 1.16.23 or newer is optional; if installed, it provides a simple settings screen.

## Build

Java 8 bytecode target.

```text
./gradlew build
```

The project targets Minecraft 1.16.5 with Fabric Loader 0.14.24, Fabric API 0.42.0+1.16 (compile-time version), Fabric Loom 0.11.34, and the Gradle 7.6.4 wrapper. At runtime, the mod does not pin a Fabric API version.

## Code and assets

The VisualDataSize source files were written for this project. No Minecraft source files are redistributed here.

The tooltip integration uses Fabric API directly, so it does not replace or cancel Minecraft tooltip methods.

The mod icon is an original project asset generated for VisualDataSize.

## License

Original VisualDataSize source code and original project assets are dedicated to the public domain under CC0 1.0 to the extent permitted by law. See `LICENSE`.

Third-party tools and libraries keep their own licenses. See `THIRD-PARTY-NOTICES.md`.

## Minecraft notice

VisualDataSize is an independent third-party mod. It is not official, approved, sponsored, or endorsed by Mojang Studios or Microsoft. Minecraft and related marks remain the property of their respective owners.
