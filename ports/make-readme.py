#!/usr/bin/env python3
"""Generate per-branch README.md and repo docs/VERSIONS.md from ports/meta/matrix.json."""
import json, pathlib, sys

ROOT = pathlib.Path("/home/tom/projekts/mcmods/VisualDataSize-1.3.2-updated")
MATRIX = json.load(open(ROOT / "ports/meta/matrix.json"))

ERA_NOTES = {
    "A": """- `Data` is the byte count of the ItemStack's persistent NBT tag (`tag` compound) written with Minecraft's binary NBT writer. An item without NBT data shows `Size: 0 B`.
- `Tags` counts the NBT nodes in that tag, including the root.
- `Slot` is the byte count of a serialized inventory entry: the full saved ItemStack (`id`, `Count`, `tag`) plus a `Slot` byte, as stored in container/inventory NBT. It is not the size of an entire inventory or chunk.""",
    "B": """- `Data` is the byte count of the ItemStack serialized to NBT through its full codec (id, count and all data components), written with Minecraft's binary NBT writer.
- `Tags` counts the NBT nodes in that tag, including the root.
- `Slot` is the byte count of a serialized inventory entry: the serialized item plus a `Slot` byte, as stored in container/inventory NBT. It is not the size of an entire inventory or chunk.""",
}

def readme(mc):
    m = MATRIX[mc]
    era = m["era"][0]
    mm = m.get("modmenu")
    mm_line = (f"Mod Menu {mm} or newer is optional; if installed, it provides a simple settings screen."
               if mm else "Mod Menu is optional. If Mod Menu is installed, it provides a simple settings screen.")
    return f"""# VisualDataSize {m['mod']} for Minecraft {mc}

A client-side Fabric mod for Minecraft {mc} (supports `{m['range']}`).

VisualDataSize adds the size of the current ItemStack's serialized binary data to advanced tooltips (F3 + H).

This branch is the Minecraft {mc} port. It is part of the VisualDataSize multi-version port series
(see `docs/VERSIONS.md` on the `main` branch for the full version matrix).

## What is measured

{ERA_NOTES[era]}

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

{mm_line}

## Build

Java {m['java']} bytecode target.

```text
./gradlew build
```

The project targets Minecraft {mc} with Fabric Loader {m['loader']}, Fabric API {m['fapi']} (compile-time version), Fabric Loom {m['loom']}, and the Gradle {m['gradle']} wrapper. At runtime, the mod does not pin a Fabric API version.

## Code and assets

The VisualDataSize source files were written for this project. No Minecraft source files are redistributed here.

The tooltip integration uses Fabric API directly, so it does not replace or cancel Minecraft tooltip methods.

The mod icon is an original project asset generated for VisualDataSize.

## License

Original VisualDataSize source code and original project assets are dedicated to the public domain under CC0 1.0 to the extent permitted by law. See `LICENSE`.

Third-party tools and libraries keep their own licenses. See `THIRD-PARTY-NOTICES.md`.

## Minecraft notice

VisualDataSize is an independent third-party mod. It is not official, approved, sponsored, or endorsed by Mojang Studios or Microsoft. Minecraft and related marks remain the property of their respective owners.
"""

def versions_doc():
    rows = []
    order = ["26.4.1", "26.4", "1.21.11", "1.21.8", "1.21.5", "1.21.4", "1.21.1", "1.20.6",
             "1.20.4", "1.20.1", "1.19.4", "1.19.2", "1.18.2", "1.17.1", "1.16.5"]
    for mc in order:
        m = MATRIX[mc]
        rows.append(f"| {mc} | `{m['range']}` | {m['mod']} | `{m['branch']}` | {m['loader']} | {m['fapi']} | {m['loom']} | {m['gradle']} | {m['java']} |")
    return """# VisualDataSize — Version matrix

Every supported Minecraft version lives on its own branch and has its own GitHub Release with the matching
download. The `main` branch is always the newest Minecraft version.

Research data for the Fabric/Loader/API versions: Mojang `version_manifest_v2`, Fabric maven/meta and
Modrinth (Fabric API, Mod Menu). Last update: 2026-12-30.

| Minecraft | Supported range | Mod ver. | Branch | Fabric Loader | Fabric API (compile) | Loom | Gradle | Java |
|-----------|----------------|----------|--------|---------------|----------------------|------|--------|------|
""" + "\n".join(rows) + """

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
"""

if __name__ == "__main__":
    if len(sys.argv) > 1 and sys.argv[1] == "--doc":
        out = ROOT / sys.argv[2]
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(versions_doc())
        print("wrote", out)
    else:
        mc = sys.argv[1]
        wt = pathlib.Path(sys.argv[2])
        (wt / "README.md").write_text(readme(mc))
        print("wrote README for", mc)
