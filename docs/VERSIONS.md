# VisualDataSize — Version matrix

Every supported Minecraft version lives on its own branch and has its own GitHub Release with the matching
download. The `main` branch is always the newest Minecraft version.

Research data for the Fabric/Loader/API versions: Mojang `version_manifest_v2`, Fabric maven/meta and
Modrinth (Fabric API, Mod Menu). Last update: 2026-12-30.

| Minecraft | Supported range | Mod ver. | Branch | Fabric Loader | Fabric API (compile) | Loom | Gradle | Java |
|-----------|----------------|----------|--------|---------------|----------------------|------|--------|------|
| 26.4.1 | `26.4.1` | 1.3.3 | `main` | 0.20.1 | 0.170.0+26.4.1 | 1.20.2 | 9.9.4 | 25 |
| 26.4 | `26.4` | 1.3.3 | `mc/26.4` | 0.20.1 | 0.169.4+26.4 | 1.20.2 | 9.9.4 | 25 |
| 1.21.11 | `>=1.21.9 <26` | 1.4.0 | `mc/1.21.11` | 0.20.1 | 0.141.7+1.21.11 | 1.12.7 | 8.14.3 | 21 |
| 1.21.8 | `>=1.21.6 <1.21.9` | 1.4.0 | `mc/1.21.8` | 0.20.1 | 0.136.1+1.21.8 | 1.11.6 | 8.14.2 | 21 |
| 1.21.5 | `>=1.21.5 <1.21.6` | 1.4.0 | `mc/1.21.5` | 0.20.1 | 0.128.2+1.21.5 | 1.10.2 | 8.12 | 21 |
| 1.21.4 | `>=1.21.2 <1.21.5` | 1.4.0 | `mc/1.21.4` | 0.20.1 | 0.119.4+1.21.4 | 1.9.2 | 8.11.1 | 21 |
| 1.21.1 | `>=1.21 <1.21.2` | 1.4.0 | `mc/1.21.1` | 0.20.1 | 0.116.19+1.21.1 | 1.7.1 | 8.8 | 21 |
| 1.20.6 | `>=1.20.5 <1.21` | 1.4.0 | `mc/1.20.6` | 0.20.1 | 0.100.8+1.20.6 | 1.6.9 | 8.7 | 21 |
| 1.20.4 | `>=1.20.2 <1.20.5` | 1.4.0 | `mc/1.20.4` | 0.20.1 | 0.97.3+1.20.4 | 1.4.6 | 8.5 | 17 |
| 1.20.1 | `>=1.20 <1.20.2` | 1.4.0 | `mc/1.20.1` | 0.20.1 | 0.92.13+1.20.1 | 1.2.5 | 8.5 | 17 |
| 1.19.4 | `>=1.19.3 <1.20` | 1.4.0 | `mc/1.19.4` | 0.20.1 | 0.87.2+1.19.4 | 1.2.5 | 8.5 | 17 |
| 1.19.2 | `>=1.19 <1.19.3` | 1.4.0 | `mc/1.19.2` | 0.20.1 | 0.77.0+1.19.2 | 0.12.36 | 7.6.4 | 17 |
| 1.18.2 | `>=1.18 <1.19` | 1.4.0 | `mc/1.18.2` | 0.20.1 | 0.77.0+1.18.2 | 0.12.36 | 7.6.4 | 17 |
| 1.17.1 | `>=1.17 <1.18` | 1.4.0 | `mc/1.17.1` | 0.20.1 | 0.46.1+1.17 | 0.11.34 | 7.6.4 | 16 |
| 1.16.5 | `>=1.16.2 <1.17` | 1.4.0 | `mc/1.16.5` | 0.14.24 | 0.42.0+1.16 | 0.11.34 | 7.6.4 | 8 |

## Code eras

- **Era A — Minecraft 1.16.5 … 1.20.4** (`ItemStack` NBT era): the ItemStack stores its data in a single
  `tag` compound. `Data` measures that compound, `Slot` measures `ItemStack.save()` plus a `Slot` byte.
  Source is Java-8 compatible so the oldest branches run on Java 8.
- **Era B — Minecraft 1.20.5 … 1.21.x** (Data Components era): item data moved into data components.
  `Data` measures the NBT produced by the ItemStack's full codec (id, count, components); `Slot` wraps that
  entry with a `Slot` byte.
- **Era C — Minecraft 26.x** (`main`): the 26.x serialization pipeline (`ItemStack.MAP_CODEC` via
  `TagValueOutput` + `ProblemReporter`) and `ItemStackWithSlot` exist; the original mod code runs unchanged.

## Not covered

- **Minecraft 1.16 and 1.16.1**: the Fabric ecosystem for these two releases predates the 1.16.2 network
  rewrite; they would need a separate, older port. The oldest supported version is **1.16.2**.
- Fabric requires Fabric API at runtime for every port (the tooltip hook is a Fabric API callback).

## Branch policy

- `main` — newest Minecraft version (currently 26.4.1, mod 1.3.3).
- `mc/<version>` — one branch per Minecraft version port, self-contained and buildable.
- Tags: `v<mod>-mc<version>` per release.
