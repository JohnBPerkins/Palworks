"""Writes the worker beds' models and blockstates (assets/palworks): a nest, a soft rim of the
bed's own stuff round a lower cushion, on a thin wooden base.

A bed is 1, 2 by 2 or 3 by 3 blocks. Each block of it is drawn by one of a few part models, by
where it is in the bed: the whole of a 1-block bed; a corner (both bigger sizes); an edge and the
middle (3 by 3). Parts are drawn for the north-west corner, or the north edge, and turned to fit
in the blockstate (uvlock, so the wool lines up). The rim is wider and taller on bigger beds.

The shapes are in templates; each bed's own models only name its textures:
    side    the rim's sides           (wool beds: the colour's wool; straw: hay bale side)
    top     the rim's top             (wool: the colour's wool; straw: hay bale top)
    inner   the cushion in the middle (wool: white wool; straw: hay bale top)
    base    the wooden base           (spruce planks)

Its item is the whole bed shrunk into one block, drawn bigger in the inventory the bigger the bed.

Run from the repo root:
    uv run common/src/main/make_bed_models.py
"""

import json
import os

HERE = os.path.dirname(__file__)
ASSETS = os.path.join(HERE, "resources", "assets", "palworks")

COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
           "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"]
PREFIX = {1: "", 2: "large_", 3: "huge_"}
MAX_SIZE = 3  # WorkerBedBlock.MAX_SIZE: part_x and part_z go to this, less one

# Rim width and height (pixels), by bed size
RIM = {1: (3, 7), 2: (4, 8), 3: (5, 9)}
CUSHION_TOP = 4  # WorkerBedBlock.HEIGHT: where a sleeper lies
BASE_TOP = 1

# How big the item is drawn in a slot (a full block is 0.625), and how far it's raised to sit in
# the middle of it
GUI_SCALE = {1: 0.45, 2: 0.58, 3: 0.7}

SIDES = ("north", "south", "west", "east")


def box(frm, to, faces):
    """faces: {direction: texture variable}."""
    return {"from": [round(v, 4) for v in frm], "to": [round(v, 4) for v in to],
            "faces": {d: ({"texture": "#" + t, "cullface": "down"} if d == "down" else {"texture": "#" + t})
                      for d, t in faces.items()}}


def nest(size, outer, block=16):
    """A piece of bed `block` pixels square whose `outer` sides are the bed's edges."""
    w, h = RIM[size]
    edge = {s: s in outer for s in SIDES}
    x_lo, x_hi = (w if edge["west"] else 0), (block - w if edge["east"] else block)
    z_lo, z_hi = (w if edge["north"] else 0), (block - w if edge["south"] else block)

    def outer_faces(*sides):
        return {s: "base" for s in sides if edge[s]}

    els = [box((0, 0, 0), (block, BASE_TOP, block),
               {"down": "base", **outer_faces(*SIDES)})]
    # The rim: the north and south runs take the corners, the west and east ones fit between
    if edge["north"]:
        els.append(box((0, BASE_TOP, 0), (block, h, w),
                       {"up": "top", "north": "side", "south": "side",
                        **{s: "side" for s in ("west", "east") if edge[s]}}))
    if edge["south"]:
        els.append(box((0, BASE_TOP, block - w), (block, h, block),
                       {"up": "top", "south": "side", "north": "side",
                        **{s: "side" for s in ("west", "east") if edge[s]}}))
    if edge["west"]:
        els.append(box((0, BASE_TOP, z_lo), (w, h, z_hi), {"up": "top", "west": "side", "east": "side"}))
    if edge["east"]:
        els.append(box((block - w, BASE_TOP, z_lo), (block, h, z_hi), {"up": "top", "east": "side", "west": "side"}))
    # A step a pixel lower inside the rim, to round it off
    lz_lo = z_lo + 1 if edge["north"] else 0
    lz_hi = z_hi - 1 if edge["south"] else block
    if edge["north"]:
        els.append(box((x_lo, BASE_TOP, w), (x_hi, h - 1, w + 1), {"up": "top", "south": "side"}))
    if edge["south"]:
        els.append(box((x_lo, BASE_TOP, block - w - 1), (x_hi, h - 1, block - w), {"up": "top", "north": "side"}))
    if edge["west"]:
        els.append(box((w, BASE_TOP, lz_lo), (w + 1, h - 1, lz_hi), {"up": "top", "east": "side"}))
    if edge["east"]:
        els.append(box((block - w - 1, BASE_TOP, lz_lo), (block - w, h - 1, lz_hi), {"up": "top", "west": "side"}))
    # The cushion, inside the step
    cx_lo = x_lo + 1 if edge["west"] else 0
    cx_hi = x_hi - 1 if edge["east"] else block
    els.append(box((cx_lo, BASE_TOP, lz_lo), (cx_hi, CUSHION_TOP, lz_hi), {"up": "inner"}))
    return els


# Part models, drawn for the north-west corner / north edge: (name, sides that are the bed's edge)
PARTS = {
    1: {"": SIDES},
    2: {"_corner": ("north", "west")},
    3: {"_corner": ("north", "west"), "_edge": ("north",), "_middle": ()},
}


def part_for(size, x, z):
    """The part model suffix, and how far it's turned, for the block at (x, z) in its bed."""
    last = size - 1
    if size == 1:
        return "", 0
    corners = {(0, 0): 0, (last, 0): 90, (last, last): 180, (0, last): 270}
    if (x, z) in corners:
        return "_corner", corners[(x, z)]
    edges = {(1, 0): 0, (last, 1): 90, (1, last): 180, (0, 1): 270}
    if (x, z) in edges:
        return "_edge", edges[(x, z)]
    return "_middle", 0


def item_template(size, shape):
    """The whole bed, shrunk into one block."""
    s = 1.0 / size
    els = shape(size, SIDES, block=16 * size)
    for e in els:
        e["from"] = [round(v * s, 4) for v in e["from"]]
        e["to"] = [round(v * s, 4) for v in e["to"]]
    height = RIM[size][1] * s
    scale = GUI_SCALE[size]
    # Raise it by how far below the block's middle its own middle is, as the slot sees it
    lift = round((8 - height / 2) * scale * 0.866, 2)
    return {"parent": "minecraft:block/block",
            "textures": {"particle": "#side"},
            "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, lift, 0],
                                "scale": [scale] * 3}},
            "elements": els}


def write(path, data):
    full = os.path.join(ASSETS, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w") as f:
        json.dump(data, f, indent=2)
        f.write("\n")


def write_templates(shape, write=write):
    """The shapes: every bed's models are these with its own textures."""
    for size, parts in PARTS.items():
        for suffix, outer in parts.items():
            write(f"models/block/template_{PREFIX[size]}bed{suffix}.json",
                  {"parent": "minecraft:block/block", "textures": {"particle": "#side"},
                   "elements": shape(size, outer)})
        write(f"models/item/template_{PREFIX[size]}bed.json", item_template(size, shape))


def beds():
    """Every bed's name (without its size) and textures."""
    yield "straw", {"side": "minecraft:block/hay_block_side", "top": "minecraft:block/hay_block_top",
                    "inner": "minecraft:block/hay_block_top", "base": "minecraft:block/spruce_planks"}
    for c in COLOURS:
        wool = f"minecraft:block/{c}_wool"
        yield f"{c}_wool", {"side": wool, "top": wool, "inner": "minecraft:block/white_wool",
                            "base": "minecraft:block/spruce_planks"}


def main():
    write_templates(nest)
    for name, textures in beds():
        for size, parts in PARTS.items():
            bed = f"{PREFIX[size]}{name}_bed"
            for suffix in parts:
                write(f"models/block/{bed}{suffix}.json",
                      {"parent": f"palworks:block/template_{PREFIX[size]}bed{suffix}", "textures": textures})
            variants = {}
            # Every state has a model, those no bed of this size has too (as its nearest part)
            for x in range(MAX_SIZE):
                for z in range(MAX_SIZE):
                    suffix, turn = part_for(size, min(x, size - 1), min(z, size - 1))
                    model = {"model": f"palworks:block/{bed}{suffix}"}
                    if turn:
                        model.update({"y": turn, "uvlock": True})
                    variants[f"part_x={x},part_z={z}"] = model
            write(f"blockstates/{bed}.json", {"variants": variants})
            write(f"models/item/{bed}.json",
                  {"parent": f"palworks:item/template_{PREFIX[size]}bed", "textures": textures})


if __name__ == "__main__":
    main()
