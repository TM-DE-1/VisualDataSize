import json, os, urllib.request, pathlib, sys

ROOT = pathlib.Path("/home/tom/projekts/mcmods/VisualDataSize-1.3.2-updated")
tok = os.environ["GH_PAT"]
API = "https://api.github.com/repos/TM-DE-1/VisualDataSize"
m = json.load(open(ROOT / "ports/meta/matrix.json"))

def gh(url, payload=None, raw=None, ctype=None):
    h = {"Authorization": "Bearer " + tok, "Accept": "application/vnd.github+json",
         "User-Agent": "vds-release-script"}
    data = None
    if raw is not None:
        data = raw
        h["Content-Type"] = ctype
    elif payload is not None:
        data = json.dumps(payload).encode()
        h["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=data, headers=h, method="POST" if (payload is not None or raw is not None) else "GET")
    with urllib.request.urlopen(req) as r:
        return json.loads(r.read().decode())

order = ["26.4.1", "26.4", "1.21.11", "1.21.8", "1.21.5", "1.21.4", "1.21.1", "1.20.6",
         "1.20.4", "1.20.1", "1.19.4", "1.19.2", "1.18.2", "1.17.1", "1.16.5"]
for mc in order:
    e = m[mc]
    tag = f"v{e['mod']}-mc{mc}"
    jar = ROOT / "ports/builds" / f"visualdatasize-{e['mod']}-mc{mc}.jar"
    if not jar.exists():
        jar = ROOT / "builds" / f"visualdatasize-{e['mod']}-mc{mc}.jar"
    assert jar.exists(), f"missing jar {jar}"
    body = (
        f"A client-side Fabric mod for Minecraft **{mc}** (supports `{e['range']}`).\n\n"
        "Adds the size of the current ItemStack's serialized binary data (Data / Tags / Slot) "
        "to advanced tooltips (F3 + H), with a config screen, an `/visualdatasize` chat command and an optional Mod Menu page.\n\n"
        "| Component | Version |\n|---|---|\n"
        f"| Fabric Loader | {e['loader']} or newer |\n"
        f"| Fabric API | {e['fapi']} — required at runtime |\n"
        f"| Mod Menu (optional) | {e.get('modmenu') or 'any recent'} |\n\n"
        f"Built from branch `{e['branch']}` with Fabric Loom {e['loom']}, Gradle {e['gradle']}, Java {e['java']}.\n\n"
        "Full matrix: [docs/VERSIONS.md](https://github.com/TM-DE-1/VisualDataSize/blob/main/docs/VERSIONS.md) · "
        "[all releases](https://github.com/TM-DE-1/VisualDataSize/releases)"
    )
    try:
        rel = gh(API + "/releases", {
            "tag_name": tag,
            "name": f"VisualDataSize {e['mod']} for Minecraft {mc}",
            "body": body,
            "target_commitish": e["branch"],
            "draft": False,
            "prerelease": False,
            "make_latest": "true" if mc == "26.4.1" else "false",
        })
        up = rel["upload_url"].split("{")[0] + "?name=" + jar.name
        asset = gh(up, raw=jar.read_bytes(), ctype="application/java-archive")
        print("OK", mc, rel["html_url"], asset["name"], asset["size"], flush=True)
    except Exception as ex:
        try:
            print("ERR", mc, ex.read().decode()[:200], flush=True)
        except Exception:
            print("ERR", mc, str(ex)[:200], flush=True)
