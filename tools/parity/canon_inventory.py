#!/usr/bin/env python3
"""Lists every feature the canonical Immersive Engineering checkout registers.

Usage: canon_inventory.py <canonical checkout> > docs/parity/canon-inventory.tsv

One `kind<TAB>id` row per feature. The parity ledger must cover every row
(see check_ledger.py), so nothing canonical can be forgotten silently.
"""
import json
import re
import sys
from pathlib import Path

PKG = "blusunrize/immersiveengineering"
NS = "immersiveengineering"


def stems(folder, pattern="*.json"):
    return {p.relative_to(folder).with_suffix("").as_posix() for p in folder.rglob(pattern)}


def main():
    root = Path(sys.argv[1])
    java = root / "src/main/java" / PKG
    gen = root / "src/generated/resources"
    res = root / "src/main/resources"
    assets = [gen / "assets" / NS, res / "assets" / NS]
    rows = set()

    blocks = set()
    for a in assets:
        if (a / "blockstates").is_dir():
            blocks |= stems(a / "blockstates")
    rows |= {("block", b) for b in blocks}

    # Items without a block of the same name. Item models also hold parts such as
    # "drill/..." variants; a registered item always has a model at the top level.
    items = set()
    lang = json.loads((res / "assets" / NS / "lang_base/en_us.json").read_text("utf-8"))
    for a in assets:
        if (a / "models/item").is_dir():
            items |= {s for s in stems(a / "models/item") if "/" not in s}
    # Model-only entries: vanilla armour trims, achievement icons, the shared base model.
    skip = re.compile(r"_trim$|^fake_icon_|^ie_item_base$")
    rows |= {("item", i) for i in items - blocks if not skip.search(i)}

    rows |= {("sound", s) for s in json.loads((res / "assets" / NS / "sounds.json").read_text("utf-8"))}
    rows |= {("entity", k.split(".")[2]) for k in lang if k.startswith(f"entity.{NS}.")}
    rows |= {("effect", k.split(".")[2]) for k in lang if k.startswith(f"effect.{NS}.")}
    rows |= {("key", k.split(".")[2]) for k in lang if k.startswith(f"key.{NS}.")}

    fluids = (java / "common/register/IEFluids.java").read_text("utf-8")
    rows |= {("fluid", m) for m in re.findall(r'FluidEntry\.make\(\s*"(\w+)"', fluids)}
    menus = (java / "common/register/IEMenuTypes.java").read_text("utf-8")
    rows |= {("menu", m) for m in re.findall(r"Lib\.GUIID_(\w+)", menus)}
    for f in (java / "common/blocks/multiblocks").glob("*Multiblock.java"):
        if not re.search(r"abstract class", f.read_text("utf-8")):
            rows.add(("multiblock", f.stem.removesuffix("Multiblock")))
    for f in (java / "client/render/tile").glob("*.java"):
        rows.add(("renderer", f.stem))
    for f in (root / "src/api/java" / PKG / "api/shader").rglob("ShaderCase*.java"):
        rows.add(("shadercase", f.stem))
    for f in (java / "common/items/bullets").glob("*.java"):
        rows.add(("bullet", f.stem))
    for f in (java / "common/blocks/metal/conveyors").glob("*.java"):
        rows.add(("conveyor", f.stem))
    for f in (java / "common/util/compat").iterdir():
        rows.add(("compat", f.stem))
    for f in (java / "mixin").rglob("*.java"):
        rows.add(("mixin", f.stem))

    data = gen / "data" / NS
    rows |= {("recipe", r) for r in stems(data / "recipe")}
    rows |= {("advancement", a) for a in stems(data / "advancement") if not a.startswith("recipes/")}
    rows |= {("worldgen", w) for w in stems(data / "worldgen")}
    rows |= {("banner", b) for b in stems(data / "banner_pattern")}
    rows |= {("damage", d) for d in stems(data / "damage_type")}
    rows |= {("loot", l) for l in stems(data / "loot_table") if not l.startswith("blocks/")}
    rows |= {("manual", m.name.removesuffix(".txt")) for m in (res / "assets" / NS / "manual/en_us").glob("*.txt")}
    for name in ("IEServerConfig", "IEClientConfig", "IECommonConfig"):
        f = java / "common/config" / f"{name}.java"
        if f.exists():
            path = []
            call = re.compile(r'\b(push|pop|define\w*|add\w*|build\w*)\(\s*(?:"(\w+)")?')
            for op, key in call.findall(f.read_text("utf-8")):
                if op == "push":
                    path.append(key or "?")
                elif op == "pop":
                    path[-1:] = []
                elif key:
                    rows.add(("config", ".".join([name, *path, key])))

    for kind, name in sorted(rows):
        print(f"{kind}\t{name}")


if __name__ == "__main__":
    main()
