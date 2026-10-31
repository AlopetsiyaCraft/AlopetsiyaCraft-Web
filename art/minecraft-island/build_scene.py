"""Minecraft-style floating island diorama, built procedurally in Blender 5.x.

Run headless:
  blender --background --factory-startup --python build_scene.py -- \
      [--res 2000] [--samples 128] [--out render.png]

Screen map for the iso camera (verified against test renders):
    screen-right = -X +Y      screen-up = -X -Y +Z

Layout:
    top-right     cottage, garden, pig
    left          nether portal on a stone ruin
    centre        big oak, Steve, creeper
    front         pond at the rim -> waterfall off the edge
    everywhere    oaks, flowers, torches, clouds
"""

import bpy
import math
import os
import random
import sys
from mathutils import Vector

# ----------------------------------------------------------------------------
# CLI
# ----------------------------------------------------------------------------
argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []


def arg(name, default):
    return argv[argv.index(name) + 1] if name in argv else default


HERE = os.path.dirname(os.path.abspath(__file__))
RES = int(arg("--res", "2000"))
SAMPLES = int(arg("--samples", "128"))
OUT = arg("--out", os.path.join(HERE, "render.png"))
BLEND = OUT.replace(".png", ".blend")

random.seed(20261023)

# ----------------------------------------------------------------------------
# Palette (sRGB hex)
# ----------------------------------------------------------------------------
MAT_SPEC = {
    "GRASS_TOP":  (["#6CBB3A", "#5FAC31", "#78C847"], 0.95, 0.0),
    "DIRT":       (["#8A6136", "#7C5530"], 0.95, 0.0),
    "DIRT_GRASS": (["#8A6136", "#7C5530"], 0.95, 0.0),
    "STONE":      (["#8C8C8C", "#7E7E7E", "#969696"], 0.9, 0.0),
    "STONE_BRICK": (["#9A9A9A", "#8E8E8E"], 0.9, 0.0),
    "SAND":       (["#E2D9AC", "#D8CE9A"], 0.95, 0.0),
    "GRAVEL":     (["#9B9389", "#8C847A"], 0.95, 0.0),
    "LOG":        (["#6B5133", "#5F472C"], 0.9, 0.0),
    "LOG_TOP":    (["#A88B57"], 0.9, 0.0),
    "LEAVES":     (["#4C8B2B", "#3F7823", "#57A032", "#498227"], 0.95, 0.0),
    "PLANKS":     (["#B08B5A", "#A47F4F"], 0.9, 0.0),
    "ROOF":       (["#7A4A33", "#6A3F2B"], 0.9, 0.0),
    "COBBLE":     (["#7C7C7C", "#6E6E6E"], 0.9, 0.0),
    "GLASS":      (["#BFE6F2"], 0.1, 0.0),
    "WATER":      (["#3E8FD8"], 0.08, 0.0),
    "OBSIDIAN":   (["#1B1430", "#241A40"], 0.5, 0.0),
    "PORTAL":     (["#A040FF"], 0.4, 9.0),
    "WHEAT":      (["#E0CB55", "#CDB94A"], 0.95, 0.0),
    "FARMLAND":   (["#5A3A22"], 0.95, 0.0),
    "CLOUD":      (["#FFFFFF"], 0.9, 0.25),
    "TORCH":      (["#FFC05A"], 0.4, 3.5),
    "MOSS":       (["#4E7C33"], 0.95, 0.0),
    "FLOWER_R":   (["#D8483F"], 0.9, 0.0),
    "FLOWER_Y":   (["#E8C848"], 0.9, 0.0),
    "FENCE":      (["#8A6A3E"], 0.9, 0.0),
    "SKIN":       (["#C89B6B"], 0.9, 0.0),
    "HAIR":       (["#3A2A1C"], 0.9, 0.0),
    "SHIRT":      (["#2FA8A0"], 0.9, 0.0),
    "PANTS":      (["#3B4A8C"], 0.9, 0.0),
    "BOOTS":      (["#4A4A4A"], 0.9, 0.0),
    "PIG":        (["#E8A0A8"], 0.95, 0.0),
    "PIG_SNOUT":  (["#D98A93"], 0.95, 0.0),
    "CREEPER":    (["#5FBF4A"], 0.95, 0.0),
    "CREEPER_D":  (["#3E8C33"], 0.95, 0.0),
    "CHEST":      (["#A9772F"], 0.9, 0.0),
    "MIST":       (["#EAF7FF"], 0.9, 0.5),
}

FACE_RULES = {
    "GRASS": ("GRASS_TOP", "DIRT_GRASS", "DIRT"),
    "LOG": ("LOG_TOP", "LOG", "LOG_TOP"),
}

VOX = {}        # (x,y,z) -> (type, variant)
DETAIL = []     # (center, size, material_key, variant)


def key(x, y, z):
    return (int(round(x)), int(round(y)), int(round(z)))


def put(x, y, z, t, force=True):
    k = key(x, y, z)
    if not force and k in VOX:
        return
    VOX[k] = (t, random.randrange(0, 3))


def has(x, y, z):
    return key(x, y, z) in VOX


def erase(x, y, z):
    VOX.pop(key(x, y, z), None)


def box(cx, cy, cz, sx, sy, sz, mat, shade=0):
    """Small non-voxel prop (fence rail, torch, wheat, character part)."""
    DETAIL.append(((cx, cy, cz), (sx, sy, sz), mat, shade))


# ----------------------------------------------------------------------------
# Terrain height field
# ----------------------------------------------------------------------------
R = 15
H = {}


def noise2(x, y):
    return (math.sin(x * 0.62 + 1.3) + math.cos(y * 0.55 - 0.4)
            + math.sin((x + y) * 0.29 + 2.0) * 0.8
            + math.cos((x - y) * 0.41) * 0.6)


for x in range(-R, R + 1):
    for y in range(-R, R + 1):
        d = math.hypot(x, y)
        if d > R + 0.3:
            continue
        edge = max(0.0, 1.0 - (d / (R + 0.3)) ** 2)
        H[(x, y)] = 2.0 + 6.2 * edge ** 0.85 + noise2(x, y) * 0.8

# soften into terraces
for _ in range(2):
    newH = {}
    for (x, y), h in H.items():
        vals = [H.get((x + dx, y + dy), h) for dx in (-1, 0, 1) for dy in (-1, 0, 1)]
        newH[(x, y)] = (sum(vals) / len(vals)) * 0.6 + h * 0.4
    H = {k: int(round(v)) for k, v in newH.items()}


def flatten(x0, x1, y0, y1, pad=1):
    vals = sorted(H[(x, y)] for x in range(x0 - pad, x1 + pad + 1)
                  for y in range(y0 - pad, y1 + pad + 1) if (x, y) in H)
    level = vals[len(vals) // 2]
    for x in range(x0 - pad, x1 + pad + 1):
        for y in range(y0 - pad, y1 + pad + 1):
            if (x, y) in H:
                H[(x, y)] = level
    return level


# --- cottage terrace --------------------------------------------------------
HOUSE = dict(x0=-8, y0=5, x1=-1, y1=10)
PLATEAU = flatten(HOUSE["x0"], HOUSE["x1"], HOUSE["y0"], HOUSE["y1"], pad=1)

# --- pond at the rim + waterfall -------------------------------------------
POND_C = (7, 8)
POND_R = 3.6
POND_LEVEL = 4
for (x, y) in list(H.keys()):
    if math.hypot(x - POND_C[0], y - POND_C[1]) < POND_R + 1.4:
        H[(x, y)] = POND_LEVEL - 1

# channel from the pond to the rim, then water falls free off the edge
FLOW = (0.55, 0.83)
n = math.hypot(*FLOW)
FLOW = (FLOW[0] / n, FLOW[1] / n)
CHANNEL = []
cx, cy = POND_C
step = 0
while True:
    step += 1
    px, py = cx + FLOW[0] * step, cy + FLOW[1] * step
    if math.hypot(px, py) > R - 0.4:
        break
    CHANNEL.append((int(round(px)), int(round(py))))
PERP = (-FLOW[1], FLOW[0])
for (x, y) in CHANNEL:
    for t in (-0.5, 0.5):
        px2, py2 = int(round(x + PERP[0] * t)), int(round(y + PERP[1] * t))
        if (px2, py2) in H:
            H[(px2, py2)] = POND_LEVEL - 1

# --- portal ruin (left) -----------------------------------------------------
PORTAL_C = (6, -7)
PORTAL_LEVEL = flatten(PORTAL_C[0] - 2, PORTAL_C[0] + 2,
                       PORTAL_C[1] - 2, PORTAL_C[1] + 2, pad=1)

# --- fill columns -----------------------------------------------------------
for (x, y), top in H.items():
    d = math.hypot(x, y)
    edge = max(0.0, 1.0 - (d / (R + 0.3)) ** 2)
    bottom = -1 - int(round(7.5 * edge + 2.0 * random.random()))
    for z in range(bottom, top + 1):
        if z == top:
            t = "GRASS"
        elif z >= top - 3:
            t = "DIRT"
        else:
            t = "STONE"
        put(x, y, z, t)

# pond water + sandy shore
for (x, y) in list(H.keys()):
    dist = math.hypot(x - POND_C[0], y - POND_C[1])
    if dist < POND_R - 0.2:
        for z in range(H[(x, y)] + 1, POND_LEVEL + 1):
            put(x, y, z, "WATER")
        put(x, y, H[(x, y)], "SAND")
    elif dist < POND_R + 0.8:
        put(x, y, H[(x, y)], "SAND", force=True)

# lily pads
for (lx, ly) in [(6, 8), (8, 9), (7, 6)]:
    if (lx, ly) in H:
        box(lx + 0.5, ly + 0.5, POND_LEVEL + 0.55, 0.8, 0.8, 0.06, "LEAVES", 2)
        if (lx, ly) == (8, 9):
            box(lx + 0.5, ly + 0.5, POND_LEVEL + 0.7, 0.16, 0.16, 0.2, "FLOWER_R")

# channel water (two blocks wide)
for (x, y) in CHANNEL:
    for t in (-0.5, 0.5):
        k = (int(round(x + PERP[0] * t)), int(round(y + PERP[1] * t)))
        if k not in H:
            continue
        put(k[0], k[1], POND_LEVEL, "WATER")
        put(k[0], k[1], POND_LEVEL - 1, "WATER")

# the fall itself: a 3-wide curtain pouring over the rim
if CHANNEL:
    lx, ly = CHANNEL[-1]
    fall_cols = set()
    for t in (-1.0, 0.0, 1.0):
        fall_cols.add((int(round(lx + PERP[0] * t)), int(round(ly + PERP[1] * t))))
        for ahead in (1, 2):
            fall_cols.add((int(round(lx + PERP[0] * t + FLOW[0] * ahead)),
                           int(round(ly + PERP[1] * t + FLOW[1] * ahead))))
    for (fx, fy) in fall_cols:
        for z in range(POND_LEVEL - 12, POND_LEVEL + 1):
            erase(fx, fy, z)
            put(fx, fy, z, "WATER")
    # mist puffs where the water fades into the void
    mz = POND_LEVEL - 13
    for (mx, my, ms) in [(-0.4, 0.3, 2.6), (1.1, -0.2, 2.0), (-1.0, -0.4, 1.7),
                         (0.4, 0.9, 1.4), (0.2, -0.6, 1.2)]:
        box(lx + FLOW[0] * 3 + mx, ly + FLOW[1] * 3 + my, mz + random.uniform(-0.6, 0.6),
            ms, ms, ms * 0.7, "MIST")

# ----------------------------------------------------------------------------
# Cottage
# ----------------------------------------------------------------------------
hx0, hy0, hx1, hy1 = HOUSE["x0"], HOUSE["y0"], HOUSE["x1"], HOUSE["y1"]
base = PLATEAU + 1
WALL_H = 6

for x in range(hx0, hx1 + 1):
    for y in range(hy0, hy1 + 1):
        for z in range(base - 2, base):
            put(x, y, z, "COBBLE")

for x in range(hx0, hx1 + 1):
    for y in range(hy0, hy1 + 1):
        for z in range(base, base + WALL_H):
            on_edge = x in (hx0, hx1) or y in (hy0, hy1)
            if on_edge:
                corner = x in (hx0, hx1) and y in (hy0, hy1)
                put(x, y, z, "LOG" if corner else "PLANKS")
            else:
                erase(x, y, z)

for x in range(hx0, hx1 + 1):
    for y in range(hy0, hy1 + 1):
        put(x, y, base - 1, "PLANKS")

# door on the +X wall (faces the camera), windows on +X and +Y
door_y = (hy0 + hy1) // 2
for z in range(base, base + 3):
    put(hx1, door_y, z, "ROOF")
put(hx1, door_y, base + 3, "PLANKS")

for wy in (hy0 + 2, hy1 - 2):
    for z in (base + 2, base + 3):
        put(hx1, wy, z, "GLASS")
for wx in (hx0 + 2, hx1 - 2):
    for z in (base + 2, base + 3):
        put(wx, hy1, z, "GLASS")

# gable roof: two slopes + plank gable ends
roof_z = base + WALL_H
for step in range(5):
    lo, hi = hy0 - 1 + step, hy1 + 1 - step
    if lo > hi:
        break
    for x in range(hx0 - 1, hx1 + 2):
        put(x, lo, roof_z + step, "ROOF")
        put(x, hi, roof_z + step, "ROOF")
    for gx in (hx0, hx1):
        for y in range(lo + 1, hi):
            put(gx, y, roof_z + step, "PLANKS")

# chimney through the roof
for z in range(roof_z - 1, roof_z + 4):
    put(hx1 - 1, hy1 - 1, z, "COBBLE")

# step, torch posts, lantern
put(hx1 + 1, door_y, base, "COBBLE")
for ty in (door_y - 2, door_y + 2):
    put(hx1 + 1, ty, base, "LOG")
    box(hx1 + 1, ty, base + 1.15, 0.16, 0.16, 0.5, "TORCH")
box(hx1 + 0.55, door_y + 0.75, base + 2.6, 0.3, 0.3, 0.34, "TORCH")

# gravel path
px, py = hx1 + 2, door_y
for i in range(9):
    if (px, py) in H:
        put(px, py, H[(px, py)], "GRAVEL", force=True)
    px += 1
    if i >= 4:
        py -= 1

# ----------------------------------------------------------------------------
# Trees
# ----------------------------------------------------------------------------
def tree(cx, cy, trunk_h, r):
    if (cx, cy) not in H:
        return
    z0 = H[(cx, cy)] + 1
    for i in range(trunk_h):
        put(cx, cy, z0 + i, "LOG")
    cz = z0 + trunk_h - 1
    for dx in range(-3, 4):
        for dy in range(-3, 4):
            for dz in range(-2, 3):
                d = math.sqrt(dx * dx + dy * dy + (dz * 1.4) ** 2)
                if d <= r + random.uniform(-0.5, 0.3):
                    if (dx, dy, dz) == (0, 0, 0):
                        continue
                    put(cx + dx, cy + dy, cz + dz, "LEAVES", force=False)


for spec in [(-13, 2, 7, 2.8), (-12, 12, 5, 2.4), (1, 13, 5, 2.3),
             (13, -2, 5, 2.4), (11, -11, 5, 2.3), (-5, -11, 6, 2.6),
             (-2, 0, 7, 2.9), (-8, -8, 5, 2.4)]:
    tree(*spec)

# ----------------------------------------------------------------------------
# Nether portal ruin
# ----------------------------------------------------------------------------
cx, cy = PORTAL_C
pz = PORTAL_LEVEL + 1
for dx in range(-2, 3):
    for dy in range(-2, 3):
        put(cx + dx, cy + dy, pz - 1, "STONE_BRICK", force=True)
for dx in range(-2, 3):
    for dy in range(-2, 3):
        if abs(dx) == 2 or abs(dy) == 2:
            if random.random() < 0.55:
                put(cx + dx, cy + dy, pz - 2, "COBBLE", force=True)

PW, PH = 4, 5
px0 = cx - PW // 2
for dx in range(PW):
    put(px0 + dx, cy, pz, "OBSIDIAN")
    put(px0 + dx, cy, pz + PH + 1, "OBSIDIAN")
for dz in range(1, PH + 1):
    put(px0, cy, pz + dz, "OBSIDIAN")
    put(px0 + PW - 1, cy, pz + dz, "OBSIDIAN")
for dx in range(1, PW - 1):
    for dz in range(1, PH + 1):
        put(px0 + dx, cy, pz + dz, "PORTAL")

# ----------------------------------------------------------------------------
# Garden + fence + pig (next to the cottage)
# ----------------------------------------------------------------------------
FX, FY = 2, -4
FARM_W, FARM_D = 4, 2
for row in range(FARM_D):
    for col in range(FARM_W):
        x, y = FX + col, FY + row * 2
        if (x, y) in H:
            h = H[(x, y)]
            put(x, y, h, "FARMLAND", force=True)
            for i in range(3):
                box(x - 0.32 + i * 0.32, y, h + 0.55, 0.24, 0.24, 1.1,
                    "WHEAT", (col + i) % 2)
    for col in range(FARM_W):
        x, y = FX + col, FY + row * 2 + 1
        if (x, y) in H and row < FARM_D - 1:
            put(x, y, H[(x, y)], "WATER", force=True)

fence_cells = []
for x in range(FX - 1, FX + FARM_W + 1):
    fence_cells += [(x, FY - 1), (x, FY + FARM_D * 2 - 1)]
for y in range(FY - 1, FY + FARM_D * 2):
    fence_cells += [(FX - 1, y), (FX + FARM_W, y)]
for (x, y) in fence_cells:
    if (x, y) in H:
        h = H[(x, y)]
        box(x, y, h + 0.5, 0.16, 0.16, 1.0, "FENCE")
        box(x + 0.5, y, h + 0.4, 1.0, 0.1, 0.12, "FENCE")
        box(x + 0.5, y, h + 0.8, 1.0, 0.1, 0.12, "FENCE")
        box(x, y + 0.5, h + 0.4, 0.1, 1.0, 0.12, "FENCE")
        box(x, y + 0.5, h + 0.8, 0.1, 1.0, 0.12, "FENCE")

for gx, gy in ((FX + FARM_W // 2, FY - 1),):
    if (gx, gy) in H:
        box(gx, gy, H[(gx, gy)] + 1.15, 0.34, 0.34, 0.36, "TORCH")


def pig(x, y, z):
    box(x, y, z + 0.42, 0.9, 1.25, 0.55, "PIG")
    box(x, y - 0.78, z + 0.5, 0.7, 0.55, 0.55, "PIG")
    box(x, y - 1.02, z + 0.42, 0.34, 0.14, 0.24, "PIG_SNOUT")
    for lx in (-0.28, 0.28):
        for ly in (-0.42, 0.42):
            box(x + lx, y + ly, z + 0.14, 0.22, 0.22, 0.3, "PIG")


if (0, -7) in H:
    pig(0, -7, H[(0, -7)] + 1)


def sheep(x, y, z):
    box(x, y, z + 0.55, 0.85, 1.05, 0.7, "CLOUD")
    box(x, y - 0.72, z + 0.58, 0.45, 0.42, 0.45, "PIG")
    for lx in (-0.24, 0.24):
        for ly in (-0.34, 0.34):
            box(x + lx, y + ly, z + 0.18, 0.18, 0.18, 0.36, "PIG")


for sxy in ((-10, -6), (-11, -4)):
    if sxy in H:
        sheep(sxy[0], sxy[1], H[sxy] + 1)

# ----------------------------------------------------------------------------
# Steve + creeper
# ----------------------------------------------------------------------------
def steve(x, y, z):
    for lx in (-0.13, 0.13):
        box(x + lx, y, z + 0.42, 0.22, 0.24, 0.84, "PANTS")
        box(x + lx, y, z + 0.03, 0.22, 0.26, 0.08, "BOOTS")
    box(x, y, z + 1.06, 0.52, 0.3, 0.6, "SHIRT")
    for ax in (-0.35, 0.35):
        box(x + ax, y, z + 1.04, 0.19, 0.24, 0.58, "SHIRT")
        box(x + ax, y, z + 0.72, 0.17, 0.22, 0.16, "SKIN")
    box(x, y, z + 1.61, 0.5, 0.5, 0.5, "SKIN")
    box(x, y, z + 1.79, 0.54, 0.54, 0.14, "HAIR")
    box(x, y - 0.26, z + 1.3, 0.54, 0.1, 0.5, "HAIR")


def creeper(x, y, z):
    box(x, y, z + 0.32, 0.24, 0.24, 0.64, "CREEPER_D")
    box(x - 0.24, y, z + 0.32, 0.2, 0.2, 0.64, "CREEPER_D")
    box(x + 0.24, y, z + 0.32, 0.2, 0.2, 0.64, "CREEPER_D")
    box(x, y, z + 1.02, 0.6, 0.34, 0.75, "CREEPER")
    box(x, y, z + 1.68, 0.62, 0.56, 0.58, "CREEPER")
    box(x - 0.16, y - 0.29, z + 1.72, 0.14, 0.04, 0.14, "BOOTS")
    box(x + 0.16, y - 0.29, z + 1.72, 0.14, 0.04, 0.14, "BOOTS")


STEVE_AT = (4, 1)
if STEVE_AT in H:
    steve(STEVE_AT[0], STEVE_AT[1], H[STEVE_AT] + 1)
if (-6, 1) in H:
    creeper(-6, 1, H[(-6, 1)] + 1)

# ----------------------------------------------------------------------------
# Flowers, grass tufts, hanging vines, a chest by the house
# ----------------------------------------------------------------------------
for _ in range(140):
    x = random.randint(-R + 2, R - 2)
    y = random.randint(-R + 2, R - 2)
    if (x, y) not in H:
        continue
    top = H[(x, y)]
    if has(x, y, top + 1):
        continue
    if math.hypot(x - POND_C[0], y - POND_C[1]) < POND_R + 1.2:
        continue
    if HOUSE["x0"] - 1 <= x <= HOUSE["x1"] + 1 and HOUSE["y0"] - 1 <= y <= HOUSE["y1"] + 1:
        continue
    kind = random.random()
    if kind < 0.4:
        box(x, y, top + 0.35, 0.12, 0.12, 0.55, "FLOWER_R" if kind < 0.2 else "FLOWER_Y")
        box(x, y, top + 0.12, 0.1, 0.1, 0.2, "LEAVES")
    else:
        for i in range(3):
            box(x - 0.22 + i * 0.22, y + random.uniform(-0.2, 0.2), top + 0.22,
                0.11, 0.11, 0.45, "LEAVES", i)

for (x, y), top in H.items():
    d = math.hypot(x, y)
    if d > R - 2.0 and random.random() < 0.3:
        for i in range(random.randint(1, 4)):
            put(x, y, -i, "MOSS")

# ----------------------------------------------------------------------------
# Clouds
# ----------------------------------------------------------------------------
for cx, cy, cz in [(-26, -18, -9), (-22, 15, -11), (18, 15, -10),
                   (24, -8, -12), (0, -30, -13), (-4, 24, -13)]:
    for _ in range(random.randint(6, 10)):
        bx = cx + random.randint(-5, 5)
        by = cy + random.randint(-4, 4)
        bz = cz + random.randint(-1, 1)
        for dx in range(random.randint(3, 5)):
            for dy in range(random.randint(2, 4)):
                put(bx + dx, by + dy, bz, "CLOUD")

# ----------------------------------------------------------------------------
# Materials
# ----------------------------------------------------------------------------
def srgb_to_linear(c):
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def hex_rgba(h, alpha=1.0):
    h = h.lstrip("#")
    r, g, b = (int(h[i:i + 2], 16) / 255.0 for i in (0, 2, 4))
    return (srgb_to_linear(r), srgb_to_linear(g), srgb_to_linear(b), alpha)


MATERIALS = {}


def get_material(name, shade=0):
    variants = MAT_SPEC[name][0]
    hexcol = variants[shade % len(variants)]
    mname = f"{name}_{shade % len(variants)}"
    if mname in MATERIALS:
        return MATERIALS[mname]
    mat = bpy.data.materials.new(mname)
    mat.use_nodes = True
    bsdf = mat.node_tree.nodes.get("Principled BSDF")
    rough, emit = MAT_SPEC[name][1], MAT_SPEC[name][2]
    alpha = {"WATER": 0.8, "GLASS": 0.35}.get(name, 1.0)
    bsdf.inputs["Base Color"].default_value = hex_rgba(hexcol)
    bsdf.inputs["Roughness"].default_value = rough
    bsdf.inputs["Alpha"].default_value = alpha
    if "Specular IOR Level" in bsdf.inputs:
        bsdf.inputs["Specular IOR Level"].default_value = 0.2
    if emit > 0:
        bsdf.inputs["Emission Color"].default_value = hex_rgba(hexcol)
        bsdf.inputs["Emission Strength"].default_value = emit
    if name == "WATER":
        bsdf.inputs["Transmission Weight"].default_value = 0.2
    mat.diffuse_color = hex_rgba(hexcol, alpha)
    if alpha < 1.0:
        mat.blend_method = "BLEND"
        mat.use_transparency_overlap = False
    MATERIALS[mname] = mat
    return mat


# ----------------------------------------------------------------------------
# Scene assembly
# ----------------------------------------------------------------------------
bpy.ops.wm.read_factory_settings(use_empty=True)

mesh = bpy.data.meshes.new("VoxelMesh")
obj = bpy.data.objects.new("MinecraftIsland", mesh)
bpy.context.collection.objects.link(obj)

verts, faces, face_mats = [], [], []
slot_of = {}


def slot(mat):
    if mat.name not in slot_of:
        slot_of[mat.name] = len(obj.data.materials)
        obj.data.materials.append(mat)
    return slot_of[mat.name]


CUBE_FACES = [
    ((1, 0, 0),  [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)]),
    ((-1, 0, 0), [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]),
    ((0, 1, 0),  [(0, 1, 0), (0, 1, 1), (1, 1, 1), (1, 1, 0)]),
    ((0, -1, 0), [(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)]),
    ((0, 0, 1),  [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]),
    ((0, 0, -1), [(0, 0, 0), (0, 1, 0), (1, 1, 0), (1, 0, 0)]),
]


def face_material(vtype, variant, direction):
    rule = FACE_RULES.get(vtype)
    if not rule:
        return vtype, variant
    top, side, bottom = rule
    if direction[2] == 1:
        return top, variant
    if direction[2] == -1:
        return bottom, variant
    return side, variant


for (x, y, z), (vtype, variant) in VOX.items():
    for direction, corners in CUBE_FACES:
        if has(x + direction[0], y + direction[1], z + direction[2]):
            continue
        mkey, shade = face_material(vtype, variant, direction)
        idx = slot(get_material(mkey, shade))
        b = len(verts)
        for cx_, cy_, cz_ in corners:
            verts.append((x + cx_, y + cy_, z + cz_))
        faces.append((b, b + 1, b + 2, b + 3))
        face_mats.append(idx)

for (c, s, mkey, shade) in DETAIL:
    idx = slot(get_material(mkey, shade))
    hx, hy, hz = s[0] / 2, s[1] / 2, s[2] / 2
    for direction, corners in CUBE_FACES:
        b = len(verts)
        for cx_, cy_, cz_ in corners:
            verts.append((c[0] - hx + cx_ * 2 * hx,
                          c[1] - hy + cy_ * 2 * hy,
                          c[2] - hz + cz_ * 2 * hz))
        faces.append((b, b + 1, b + 2, b + 3))
        face_mats.append(idx)

mesh.from_pydata(verts, [], faces)
mesh.validate()
for poly, mi in zip(mesh.polygons, face_mats):
    poly.material_index = mi
    poly.use_smooth = False
mesh.update()
print(f"[island] voxels={len(VOX)} details={len(DETAIL)} verts={len(verts)} faces={len(faces)}")

# ----------------------------------------------------------------------------
# Lighting, world, camera
# ----------------------------------------------------------------------------
scene = bpy.context.scene
scene.render.engine = "CYCLES"
scene.cycles.device = "CPU"
scene.cycles.samples = SAMPLES
scene.cycles.use_denoising = True
scene.cycles.max_bounces = 6
scene.cycles.diffuse_bounces = 3
scene.cycles.transmission_bounces = 8
scene.cycles.filter_width = 0.5
scene.cycles.use_fast_gi = True

scene.view_settings.view_transform = "Standard"
scene.view_settings.look = "None"
scene.view_settings.exposure = 0.0

world = bpy.data.worlds.new("Sky")
scene.world = world
world.use_nodes = True
wnt = world.node_tree
for n in list(wnt.nodes):
    wnt.nodes.remove(n)
wout = wnt.nodes.new("ShaderNodeOutputWorld")
wbg = wnt.nodes.new("ShaderNodeBackground")
wbg.inputs["Color"].default_value = hex_rgba("#9CCBF0")
wbg.inputs["Strength"].default_value = 0.42
wnt.links.new(wbg.outputs["Background"], wout.inputs["Surface"])

sun_data = bpy.data.lights.new("Sun", type="SUN")
sun_data.energy = 5.6
sun_data.angle = math.radians(0.8)
sun_data.color = (1.0, 0.97, 0.9)
sun = bpy.data.objects.new("Sun", sun_data)
scene.collection.objects.link(sun)
sun.rotation_euler = (math.radians(50), 0, math.radians(40))

fill_data = bpy.data.lights.new("Fill", type="AREA")
fill_data.energy = 800
fill_data.size = 40
fill_data.color = (0.72, 0.84, 1.0)
fill = bpy.data.objects.new("Fill", fill_data)
scene.collection.objects.link(fill)
fill.location = (34, -30, 24)
fill.rotation_euler = (math.radians(58), 0, math.radians(48))

cam_data = bpy.data.cameras.new("Camera")
cam_data.type = "ORTHO"
cam_data.ortho_scale = 47.0
cam = bpy.data.objects.new("Camera", cam_data)
scene.collection.objects.link(cam)
scene.camera = cam

target = Vector((0.0, 0.0, 2.0))
iso_dir = Vector((1.0, 1.0, 1.18)).normalized()
cam.location = target + iso_dir * 120
cam.rotation_euler = (target - cam.location).to_track_quat("-Z", "Y").to_euler()

# gradient backdrop: an emissive plane behind the island (a world gradient
# does not work with an orthographic camera - every ray has one direction)
bg_mesh = bpy.data.meshes.new("Backdrop")
bg_obj = bpy.data.objects.new("Backdrop", bg_mesh)
bpy.context.collection.objects.link(bg_obj)
bg_verts = [(-45, -45, 0), (45, -45, 0), (45, 45, 0), (-45, 45, 0)]
bg_mesh.from_pydata(bg_verts, [], [(0, 1, 2, 3)])
bg_mesh.update()
bg_obj.location = target - iso_dir * 180
bg_obj.rotation_euler = cam.rotation_euler
bg_obj.scale = (1.0, 1.0, 1.0)

bg_mat = bpy.data.materials.new("SkyGradient")
bg_mat.use_nodes = True
bnt = bg_mat.node_tree
for n in list(bnt.nodes):
    bnt.nodes.remove(n)
bout = bnt.nodes.new("ShaderNodeOutputMaterial")
bemit = bnt.nodes.new("ShaderNodeEmission")
bramp = bnt.nodes.new("ShaderNodeValToRGB")
btex = bnt.nodes.new("ShaderNodeTexCoord")
bsep = bnt.nodes.new("ShaderNodeSeparateXYZ")
bnt.links.new(btex.outputs["Generated"], bsep.inputs[0])
bnt.links.new(bsep.outputs["Y"], bramp.inputs["Fac"])

bramp.color_ramp.elements[0].position = 0.0
bramp.color_ramp.elements[0].color = hex_rgba("#D6F0FF")
bramp.color_ramp.elements[1].position = 1.0
bramp.color_ramp.elements[1].color = hex_rgba("#4C93D6")
bmid = bramp.color_ramp.elements.new(0.45)
bmid.color = hex_rgba("#8FCBF0")
bnt.links.new(bramp.outputs["Color"], bemit.inputs["Color"])
bemit.inputs["Strength"].default_value = 1.0
bnt.links.new(bemit.outputs["Emission"], bout.inputs["Surface"])
bg_obj.data.materials.append(bg_mat)
bg_obj.visible_shadow = False

# ----------------------------------------------------------------------------
# Render
# ----------------------------------------------------------------------------
scene.render.resolution_x = RES
scene.render.resolution_y = RES
scene.render.resolution_percentage = 100
scene.render.film_transparent = False
scene.render.image_settings.file_format = "PNG"
scene.render.filepath = OUT
scene.render.use_persistent_data = True

# bloom for the portal / torches (Blender 5.x: compositor lives in a node group)
scene.use_nodes = True
ctree = bpy.data.node_groups.new("IslandCompositor", "CompositorNodeTree")
ctree.interface.new_socket("Image", in_out="OUTPUT", socket_type="NodeSocketColor")
scene.compositing_node_group = ctree
rl = ctree.nodes.new("CompositorNodeRLayers")
glare = ctree.nodes.new("CompositorNodeGlare")
glare.inputs["Type"].default_value = "Fog Glow"
glare.inputs["Quality"].default_value = "High"
glare.inputs["Threshold"].default_value = 1.1
glare.inputs["Size"].default_value = 0.55
glare.inputs["Strength"].default_value = 0.4
comp = ctree.nodes.new("NodeGroupOutput")
ctree.links.new(rl.outputs["Image"], glare.inputs["Image"])
ctree.links.new(glare.outputs["Image"], comp.inputs[0])

bpy.ops.wm.save_as_mainfile(filepath=BLEND)
bpy.ops.render.render(write_still=True)
print(f"[island] rendered -> {OUT}")
