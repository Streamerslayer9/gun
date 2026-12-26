"""Regenerates every model, texture, translation and data file. Run from the project root."""
import json, os, random
from PIL import Image, ImageDraw

A = "src/main/resources/assets/gunsmith"
D = "src/main/resources/data"

def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=1)

def save(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)

# ---------- flat material textures ----------
MATERIALS = {"metal": (78, 82, 90), "dark": (34, 36, 40), "steel": (140, 146, 156), "wood": (122, 80, 44),
             "tan": (170, 144, 100), "olive": (92, 104, 62), "red": (160, 48, 42), "brass": (200, 164, 72),
             "lens": (70, 200, 220)}
random.seed(7)
for name, (r, g, b) in MATERIALS.items():
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            n = random.randint(-8, 8) + (10 if y % 16 in (0, 1) else 0)
            img.putpixel((x, y), (max(0, min(255, r + n)), max(0, min(255, g + n)), max(0, min(255, b + n)), 255))
    save(img, f"{A}/textures/item/mat_{name}.png")

# ---------- 3D models ----------
def box(x1, y1, z1, x2, y2, z2, mat):
    def uv(w, h):
        return [0, 0, max(1, min(16, abs(w))), max(1, min(16, abs(h)))]
    dx, dy, dz = x2 - x1, y2 - y1, z2 - z1
    sizes = {"north": (dx, dy), "south": (dx, dy), "east": (dz, dy), "west": (dz, dy), "up": (dx, dz), "down": (dx, dz)}
    return {"from": [x1, y1, z1], "to": [x2, y2, z2],
            "faces": {k: {"uv": uv(*v), "texture": "#" + mat} for k, v in sizes.items()}}

def element_model(path, elements):
    textures = {m: f"gunsmith:item/mat_{m}" for m in MATERIALS}
    textures["particle"] = textures["metal"]
    write(path, {"textures": textures, "elements": elements})

# id: (class, receiver front z, rear z, barrel length, furniture, magazine length)
GUNS = {
    "p9_pistol": ("pistol", 3, 12, 1, "dark", 0),
    "magnum": ("pistol", 4, 12, 5, "wood", 0),
    "wasp_smg": ("smg", 3, 12, 3, "olive", 5),
    "viper_smg": ("smg", 4, 12, 2, "red", 6),
    "ranger_ar": ("ar", 0, 13, 6, "tan", 5),
    "bulwark_ar": ("ar", -1, 13, 7, "wood", 4),
    "breacher_shotgun": ("shotgun", 1, 12, 9, "wood", 0),
    "riot_shotgun": ("shotgun", 1, 13, 6, "dark", 4),
    "hammer_lmg": ("lmg", -1, 14, 8, "olive", 4),
    "reaper_lmg": ("lmg", -2, 14, 9, "dark", 5),
}

def parts(gid):
    cls, front, rear, length, furn, maglen = GUNS[gid]
    wide = {"lmg": 1.4, "shotgun": 1.2}.get(cls, 1.0)
    l, r = 8 - wide, 8 + wide
    muzzle = front - length
    pistol = cls == "pistol"
    p = {}
    body = [box(l, 7.5, front, r, 10, rear, "metal"),                      # receiver
            box(7.6, 10, rear - 1, 8.4, 10.6, rear - 0.4, "dark"),         # rear iron sight
            box(7.8, 10, front + 0.2, 8.2, 10.7, front + 0.8, "dark")]     # front iron sight
    gz = rear - 3
    body += [box(7.1, 2.5, gz, 8.9, 7.5, gz + 2.5, furn),                  # pistol grip
             box(7.6, 5.5, gz - 2.5, 8.4, 6, gz, "dark"),                  # trigger guard
             box(7.6, 6, gz - 2.5, 8.4, 7.5, gz - 2, "dark"),
             box(7.8, 6.2, gz - 1.2, 8.2, 7.5, gz - 0.7, "steel")]         # trigger
    if cls in ("ar", "lmg", "smg"):
        body.append(box(l + 0.1, 7.2, front, r - 0.1, 9.5, front + 4, furn))  # handguard
    if cls == "lmg":
        body += [box(9.4, 8.5, front + 2, 10.2, 9.1, front + 2.6, "dark"),    # side carry handle
                 box(9.4, 8.5, front + 6, 10.2, 9.1, front + 6.6, "dark"),
                 box(10.2, 8.5, front + 2, 10.8, 9.1, front + 6.6, "dark"),
                 box(6.4, 3.5, front - 1, 6.9, 7.5, front - 0.4, "steel"),  # bipod
                 box(9.1, 3.5, front - 1, 9.6, 7.5, front - 0.4, "steel")]
    if cls == "shotgun":
        body += [box(7.3, 6.4, muzzle + 1.5, 8.7, 7.8, front, "dark"),     # tube
                 box(7.0, 6.1, front - 5, 9.0, 7.9, front - 1, furn)]      # pump
    p["body"] = body

    barrel = box(7.3, 8.2, muzzle, 8.7, 9.6, front, "dark")
    p["barrel"] = [barrel]
    p["long_barrel"] = [box(7.3, 8.2, muzzle - 4, 8.7, 9.6, front, "dark"), box(7.1, 8, muzzle - 4, 8.9, 9.8, muzzle - 3.2, "steel")]
    p["suppressor"] = [barrel, box(6.7, 7.6, muzzle - 5, 9.3, 10.2, muzzle, "dark")]
    p["compensator"] = [barrel, box(6.9, 7.8, muzzle - 2, 9.1, 10, muzzle, "steel"), box(7.6, 10, muzzle - 1.6, 8.4, 10.2, muzzle - 0.6, "dark")]

    mz = gz if pistol else front + {"lmg": 6, "smg": 2}.get(cls, 4)
    def mag(n, mat="dark"):
        if pistol:
            return [box(7.3, 2.5 - n, gz + 0.3, 8.7, 2.5, gz + 2.2, mat)]
        if cls == "lmg":
            return [box(5.6, 7.5 - n, mz - 0.5, 10.4, 7.5, mz + 3, "olive")]
        if maglen == 0:  # pump shotgun: shell holder on the side
            return [box(9.2, 8, rear - 6, 9.7, 9.2, rear - 6 + n, "brass")]
        return [box(7.2, 7.5 - n, mz, 8.8, 7.5, mz + 2.2, mat)]
    base = 0.4 if pistol else (maglen or 3)
    p["mag"] = mag(base)
    p["extended_mag"] = mag(base + 2.5)
    p["quick_mag"] = mag(base) + [box(6.9, (2.5 if pistol else 7.5) - base - 0.8, mz - 0.2, 9.1, (2.5 if pistol else 7.5) - base, mz + 2.4, "red")]
    p["drum_mag"] = [box(5.8, 1.5, mz - 1, 10.2, 7, mz + 4, "dark"), box(5.5, 3, mz + 0.5, 10.5, 5.5, mz + 2.5, "steel")]

    fz = front + 1
    p["grip"] = []
    p["vertical_grip"] = [box(7.4, 3, fz, 8.6, 7.2, fz + 1.4, "dark")]
    p["angled_grip"] = [box(7.3, 6.2, fz, 8.7, 7.2, fz + 3.5, "tan"), box(7.3, 5, fz + 0.5, 8.7, 6.2, fz + 2, "tan")]

    p["stock"] = [] if pistol else [box(7.2, 7.6, rear, 8.8, 9.4, rear + 4, furn), box(7.1, 5.5, rear + 4, 8.9, 9.8, rear + 6, furn)]
    p["light_stock"] = [box(7.7, 8.6, rear, 8.3, 9.4, rear + 6, "steel"), box(7.7, 5.8, rear, 8.3, 6.4, rear + 6, "steel"),
                        box(7.3, 5.5, rear + 5.4, 8.7, 9.6, rear + 6.4, "dark")]
    p["heavy_stock"] = [box(6.9, 6.8, rear, 9.1, 9.8, rear + 4, furn), box(6.8, 4.5, rear + 3, 9.2, 10, rear + 7, furn),
                        box(6.8, 4.5, rear + 7, 9.2, 10, rear + 7.6, "dark")]

    s = rear - 5
    def frame(half, top, mat):
        return [box(8 - half, 10, s, 8 + half, 10.5, s + 2.4, "dark"),
                box(8 - half, 10.5, s + 1, 8 - half + 0.3, top, s + 1.5, mat),
                box(8 + half - 0.3, 10.5, s + 1, 8 + half, top, s + 1.5, mat),
                box(8 - half, top, s + 1, 8 + half, top + 0.3, s + 1.5, mat)]
    p["red_dot"] = frame(1.0, 12.3, "dark")
    p["holo_sight"] = frame(1.4, 12.7, "olive") + [box(6.6, 10, s + 2.4, 9.4, 10.9, s + 3.4, "olive")]
    p["scope"] = [box(7.4, 10, s, 8.6, 10.8, s + 0.8, "dark"), box(7.4, 10, s + 2.4, 8.6, 10.8, s + 3.2, "dark"),
                  box(7, 10.8, s - 2, 9, 12.8, s + 5, "dark"), box(6.7, 10.5, s - 3, 9.3, 13.1, s - 2, "metal"),
                  box(7.2, 11, s - 3.1, 8.8, 12.6, s - 3, "lens")]
    return p

def display(gid, aim):
    cls, front, rear, length, *_ = GUNS[gid]
    zmin = front - length
    zmax = rear + (0 if cls == "pistol" else 6)
    gui = round(min(1.1, 17.0 / (zmax - zmin)), 3)
    cz, cy = (zmin + zmax) / 2, 7.0
    fp = 0.75
    if aim:
        first = {"rotation": [0, 0, 0], "translation": [-8.96, round(8.32 - 3.5 * fp, 2), -3], "scale": [fp] * 3}
        return {"firstperson_righthand": first}
    return {
        "gui": {"rotation": [0, 90, 0], "translation": [round(-(cz - 8) * gui, 2), round(-(cy - 8) * gui, 2), 0], "scale": [gui] * 3},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5] * 3},
        "fixed": {"rotation": [0, 90, 0], "translation": [round(-(cz - 8) * gui, 2), 0, 0], "scale": [gui] * 3},
        "thirdperson_righthand": {"rotation": [90, 0, 0], "translation": [0, -1, 2], "scale": [0.7] * 3},
        "thirdperson_lefthand": {"rotation": [90, 0, 0], "translation": [0, -1, 2], "scale": [0.7] * 3},
        "firstperson_righthand": {"rotation": [0, 0, 0], "translation": [1, 2.5, 0], "scale": [fp] * 3},
        "firstperson_lefthand": {"rotation": [0, 0, 0], "translation": [1, 2.5, 0], "scale": [fp] * 3},
    }

for gid in GUNS:
    for name, elements in parts(gid).items():
        element_model(f"{A}/models/gun/{gid}/{name}.json", elements)
    write(f"{A}/models/item/{gid}.json", {"parent": "builtin/entity", "display": display(gid, False),
          "overrides": [{"predicate": {"gunsmith:aiming": 1}, "model": f"gunsmith:item/{gid}_aim"}]})
    write(f"{A}/models/item/{gid}_aim.json", {"parent": f"gunsmith:item/{gid}", "display": display(gid, True)})

# ---------- 2D icons for ammo and attachments ----------
def icon(name, draw_fn):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw_fn(ImageDraw.Draw(img))
    save(img, f"{A}/textures/item/{name}.png")
    write(f"{A}/models/item/{name}.json", {"parent": "item/generated", "textures": {"layer0": f"gunsmith:item/{name}"}})

DK, ST, BR = (40, 42, 48, 255), (150, 156, 166, 255), (210, 170, 70, 255)

def bullets(tip):
    def f(d):
        for x in (2, 7, 12):
            d.rectangle([x, 6, x + 2, 14], fill=BR, outline=(120, 90, 30, 255))
            d.polygon([(x, 5), (x + 1, 2), (x + 2, 5)], fill=tip)
    return f

for name, tip in {"standard_ammo": (200, 120, 70, 255), "incendiary_ammo": (255, 110, 20, 255),
                  "ap_ammo": (90, 190, 255, 255), "explosive_ammo": (230, 40, 40, 255)}.items():
    icon(name, bullets(tip))

def rects(*shapes):
    def f(d):
        for xy, color in shapes:
            d.rectangle(xy, fill=color)
    return f

RED, TAN, OL = (220, 50, 50, 255), (175, 148, 100, 255), (96, 110, 64, 255)
ICONS = {
    "extended_mag": rects(([5, 1, 10, 14], DK), ([6, 2, 7, 13], ST)),
    "drum_mag": lambda d: (d.ellipse([2, 4, 13, 15], fill=DK, outline=ST), d.rectangle([6, 1, 9, 5], fill=DK), d.ellipse([6, 8, 9, 11], fill=ST)),
    "quick_mag": rects(([5, 3, 10, 12], DK), ([4, 12, 11, 14], RED)),
    "red_dot": rects(([3, 11, 12, 13], DK), ([3, 3, 4, 11], DK), ([11, 3, 12, 11], DK), ([3, 3, 12, 4], DK), ([7, 7, 8, 8], RED)),
    "holo_sight": rects(([2, 11, 13, 14], OL), ([2, 2, 3, 11], OL), ([12, 2, 13, 11], OL), ([2, 2, 13, 3], OL), ([6, 6, 9, 7], RED)),
    "scope": rects(([2, 6, 13, 9], DK), ([1, 5, 3, 10], ST), ([13, 5, 14, 10], DK), ([5, 10, 6, 12], DK), ([9, 10, 10, 12], DK)),
    "suppressor": rects(([1, 5, 14, 10], DK), ([3, 6, 12, 6], ST)),
    "long_barrel": rects(([1, 7, 14, 8], ST), ([1, 6, 3, 9], DK), ([12, 5, 14, 10], DK)),
    "compensator": rects(([3, 5, 12, 10], ST), ([5, 5, 5, 7], DK), ([8, 5, 8, 7], DK), ([12, 7, 14, 8], DK)),
    "vertical_grip": rects(([3, 2, 12, 4], ST), ([6, 4, 9, 14], DK)),
    "angled_grip": lambda d: d.polygon([(1, 4), (14, 4), (6, 12), (3, 12)], fill=TAN, outline=DK),
    "light_stock": rects(([1, 5, 12, 6], ST), ([1, 10, 12, 11], ST), ([12, 3, 14, 13], DK)),
    "heavy_stock": lambda d: d.polygon([(1, 5), (14, 3), (14, 13), (9, 13), (1, 9)], fill=TAN, outline=DK),
}
for name, fn in ICONS.items():
    icon(name, fn)

# ---------- Gunsmith Table ----------
def block_tex(name, base, extra):
    img = Image.new("RGBA", (16, 16), base)
    extra(ImageDraw.Draw(img))
    save(img, f"{A}/textures/block/{name}.png")

block_tex("table_top", (86, 90, 98, 255), lambda d: (d.rectangle([0, 0, 15, 15], outline=(50, 52, 58, 255)),
          d.rectangle([3, 4, 12, 6], fill=DK), d.rectangle([9, 6, 11, 9], fill=(122, 80, 44, 255)), d.rectangle([3, 11, 6, 12], fill=BR)))
block_tex("table_side", (112, 74, 42, 255), lambda d: [d.line([0, y, 15, y], fill=(86, 55, 30, 255)) for y in (3, 7, 11, 15)])

def cube(x1, y1, z1, x2, y2, z2, side, top):
    faces = {}
    for f in ("north", "south", "east", "west", "up", "down"):
        faces[f] = {"texture": "#" + (top if f == "up" else side)}
    return {"from": [x1, y1, z1], "to": [x2, y2, z2], "faces": faces}

elements = [cube(0, 12, 0, 16, 15, 16, "side", "top"), cube(2, 4, 2, 14, 6, 14, "side", "side")]
elements += [cube(x, 0, z, x + 2, 12, z + 2, "side", "side") for x in (1, 13) for z in (1, 13)]
elements += [cube(3, 15, 11, 6, 16, 14, "top", "top"), cube(10, 15, 3, 13, 16, 5, "side", "side")]
write(f"{A}/models/block/gunsmith_table.json", {"parent": "block/block", "textures": {
    "top": "gunsmith:block/table_top", "side": "gunsmith:block/table_side", "particle": "gunsmith:block/table_side"},
    "elements": elements})
write(f"{A}/blockstates/gunsmith_table.json", {"variants": {"": {"model": "gunsmith:block/gunsmith_table"}}})
write(f"{A}/models/item/gunsmith_table.json", {"parent": "gunsmith:block/gunsmith_table"})

logo = Image.open(f"{A}/textures/item/scope.png").resize((128, 128), Image.NEAREST)
save(logo, f"{A}/icon.png")

# ---------- language ----------
lang = {"itemGroup.gunsmith": "Gunsmith", "block.gunsmith.gunsmith_table": "Gunsmith Table",
        "category.gunsmith": "Gunsmith", "key.gunsmith.reload": "Reload", "key.gunsmith.switch_ammo": "Switch Ammo Type",
        "key.gunsmith.cycle_reticle": "Cycle Reticle",
        "death.attack.gunsmith.bullet": "%1$s was shot by %2$s", "death.attack.gunsmith.bullet.item": "%1$s was shot by %2$s using %3$s"}
src = "".join(open(f"src/main/java/com/gunsmith/{n}.java").read() for n in ("GunType", "AmmoType", "Attachment"))
import re
for item_id, name in re.findall(r'\w+\("([a-z0-9_]+)", "([^"]+)"', src):
    lang[f"item.gunsmith.{item_id}"] = name
write(f"{A}/lang/en_us.json", lang)

# ---------- data ----------
for name in ("bullet", "piercing_bullet"):
    write(f"{D}/gunsmith/damage_type/{name}.json", {"message_id": "gunsmith.bullet", "exhaustion": 0.1, "scaling": "when_caused_by_living_non_player"})
write(f"{D}/minecraft/tags/damage_type/bypasses_armor.json", {"values": ["gunsmith:piercing_bullet"]})
write(f"{D}/minecraft/tags/damage_type/is_projectile.json", {"values": ["gunsmith:bullet", "gunsmith:piercing_bullet"]})
write(f"{D}/minecraft/tags/block/mineable/pickaxe.json", {"values": ["gunsmith:gunsmith_table"]})
write(f"{D}/gunsmith/loot_table/blocks/gunsmith_table.json", {"type": "minecraft:block", "pools": [{"rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "gunsmith:gunsmith_table"}],
      "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
write(f"{D}/gunsmith/recipe/gunsmith_table.json", {"type": "minecraft:crafting_shaped", "pattern": ["III", "PCP", "P P"],
      "key": {"I": {"item": "minecraft:iron_ingot"}, "P": {"tag": "minecraft:planks"}, "C": {"item": "minecraft:crafting_table"}},
      "result": {"id": "gunsmith:gunsmith_table", "count": 1}})
