"""Fail the build when the installable JAR lacks bundled libraries, core content or carries excluded code."""
import json
import sys
import zipfile

jar = zipfile.ZipFile(sys.argv[1])
names = jar.namelist()
base = "com/github/tartaricacid/touhoulittlemaid/"
problems = []


def count(prefix, suffix=""):
    return sum(1 for n in names if n.startswith(prefix) and n.endswith(suffix) and not n.endswith("/"))


required = {
    base + "libs/": 1,
    base + "entity/passive/EntityMaid.class": 1,
    "data/touhou_little_maid/recipe/altar_recipe/": 40,
    "data/touhou_little_maid/loot_table/": 25,
    "assets/touhou_little_maid/lang/es_es.json": 1,
    "assets/touhou_little_maid/tlm_custom_pack/": 100,
}
for prefix, minimum in required.items():
    found = count(prefix)
    print(f"{found:5d}  {prefix}")
    if found < minimum:
        problems.append(f"missing content: {prefix} ({found} < {minimum})")

excluded = [base + "compat/" + n + "/" for n in (
    "gun/tacz", "patchouli", "rei", "kaleidoscope", "kaleidoscopetavern", "tbackpack", "slashblade",
    "patpat", "ponder", "simplehats", "immersivemelodies")]
excluded += [base + "gametest/", "cn/sh1rocu/touhoulittlemaid/mixin/compat/"]
problems += [f"excluded code shipped: {p}" for p in excluded if count(p)]

meta = json.loads(jar.read("fabric.mod.json"))
classes = [c for group in meta["entrypoints"].values() for c in group]
for config in meta["mixins"]:
    data = json.loads(jar.read(config))
    classes += [data["package"] + "." + c for c in data.get("mixins", []) + data.get("client", [])]
problems += [f"declared class missing: {c}" for c in classes if c.replace(".", "/") + ".class" not in names]
print(f"{len(classes)} entrypoint/mixin classes checked, version {meta['version']}")

if problems:
    sys.exit("\n".join(problems))
