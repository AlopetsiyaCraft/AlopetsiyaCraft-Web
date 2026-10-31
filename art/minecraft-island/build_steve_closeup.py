"""Close-up portrait of a bald Steve, with the floating island as the backdrop.

    blender --background --factory-startup --python build_steve_closeup.py -- \
        [--res 2000] [--samples 160] [--out steve-closeup.png]

Opens minecraft-island.blend (island, lights, sky, compositor), then builds a
large Steve in front of the camera and swaps the ortho camera for a 85 mm
portrait lens with shallow depth of field.
"""

import bpy
import math
import os
import sys
from mathutils import Vector

argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []


def arg(name, default):
    return argv[argv.index(name) + 1] if name in argv else default


HERE = os.path.dirname(os.path.abspath(__file__))
RES_X = int(arg("--res", "2000"))
SAMPLES = int(arg("--samples", "160"))
OUT = arg("--out", os.path.join(HERE, "steve-closeup.png"))
BLEND = os.path.join(HERE, "minecraft-island.blend")

bpy.ops.wm.open_mainfile(filepath=BLEND)
scene = bpy.context.scene

# ----------------------------------------------------------------------------
# Palette
# ----------------------------------------------------------------------------
def srgb_to_linear(c):
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def hex_rgba(h, alpha=1.0):
    h = h.lstrip("#")
    r, g, b = (int(h[i:i + 2], 16) / 255.0 for i in (0, 2, 4))
    return (srgb_to_linear(r), srgb_to_linear(g), srgb_to_linear(b), alpha)


SKIN = "#C89B6B"
SKIN_DARK = "#B0855A"
SHIRT = "#2FA8A0"
SHIRT_DARK = "#258C85"
EYE_WHITE = "#F2F2F0"
EYE_BLUE = "#3A5FA8"
BROW = "#7A5638"
MOUTH = "#8A5F45"

MATS = {}


def mat(name, hexcol, rough=0.55, spec=0.35):
    if name in MATS:
        return MATS[name]
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    b = m.node_tree.nodes.get("Principled BSDF")
    b.inputs["Base Color"].default_value = hex_rgba(hexcol)
    b.inputs["Roughness"].default_value = rough
    if "Specular IOR Level" in b.inputs:
        b.inputs["Specular IOR Level"].default_value = spec
    if "Subsurface Weight" in b.inputs:
        b.inputs["Subsurface Weight"].default_value = 0.12 if name.startswith("skin") else 0.0
        b.inputs["Subsurface Radius"].default_value = (0.3, 0.12, 0.08)
    m.diffuse_color = hex_rgba(hexcol)
    MATS[name] = m
    return m


# ----------------------------------------------------------------------------
# Steve, built from sub-block boxes so the face reads at portrait scale
# ----------------------------------------------------------------------------
verts, faces, face_mats, mats = [], [], [], []
slot_of = {}


def slot(m):
    if m.name not in slot_of:
        slot_of[m.name] = len(mats)
        mats.append(m)
    return slot_of[m.name]


CUBE = [(1, 0, 0, [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)]),
        (-1, 0, 0, [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]),
        (0, 1, 0, [(0, 1, 0), (0, 1, 1), (1, 1, 1), (1, 1, 0)]),
        (0, -1, 0, [(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)]),
        (0, 0, 1, [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]),
        (0, 0, -1, [(0, 0, 0), (0, 1, 0), (1, 1, 0), (1, 0, 0)])]


def box(center, size, m, smooth=False):
    idx = slot(m)
    hx, hy, hz = size[0] / 2, size[1] / 2, size[2] / 2
    for _, _, _, corners in CUBE:
        b = len(verts)
        for cx, cy, cz in corners:
            verts.append((center[0] - hx + cx * size[0],
                          center[1] - hy + cy * size[1],
                          center[2] - hz + cz * size[2]))
        faces.append((b, b + 1, b + 2, b + 3))
        face_mats.append(idx)


skin = mat("skin", SKIN, 0.62, 0.32)
skin_d = mat("skin_dark", SKIN_DARK, 0.62, 0.3)
shirt = mat("shirt", SHIRT, 0.75, 0.2)
shirt_d = mat("shirt_dark", SHIRT_DARK, 0.75, 0.2)
eye_w = mat("eye_white", EYE_WHITE, 0.35, 0.5)
eye_b = mat("eye_blue", EYE_BLUE, 0.3, 0.5)
brow = mat("brow", BROW, 0.7, 0.15)
mouth = mat("mouth", MOUTH, 0.6, 0.2)

# head: bald cap, no hair geometry at all
HEAD = 0.50
FY = -0.26          # front face plane (character faces -Y)
box((0, 0, 0), (HEAD, HEAD, HEAD), skin)

# ears
for ex in (-0.255, 0.255):
    box((ex, 0.01, -0.02), (0.035, 0.12, 0.16), skin_d)

# eyes + pupils (thin quads just proud of the face)
for ex in (-0.115, 0.115):
    box((ex, FY - 0.004, 0.03), (0.115, 0.012, 0.055), eye_w)
    box((ex + (0.02 if ex > 0 else -0.02), FY - 0.012, 0.03),
        (0.05, 0.012, 0.055), eye_b)
    # eyebrow
    box((ex, FY - 0.006, 0.095), (0.13, 0.014, 0.022), brow)

# nose + mouth
box((0, FY - 0.018, -0.02), (0.06, 0.035, 0.075), skin_d)
box((0, FY - 0.006, -0.115), (0.14, 0.014, 0.022), mouth)

# neck + shoulders + torso
box((0, 0.01, -0.31), (0.22, 0.22, 0.14), skin_d)
box((0, 0, -0.62), (0.52, 0.30, 0.48), shirt)
box((0, 0, -0.40), (0.44, 0.27, 0.10), shirt_d)      # collar

# arms (shoulders only, cropped by the frame)
for ax in (-0.36, 0.36):
    box((ax, 0, -0.62), (0.20, 0.26, 0.55), shirt)
    box((ax, 0, -0.94), (0.18, 0.24, 0.16), skin)     # forearm peeking out

mesh = bpy.data.meshes.new("SteveMesh")
obj = bpy.data.objects.new("BaldSteve", mesh)
scene.collection.objects.link(obj)
mesh.from_pydata(verts, [], faces)
mesh.validate()
for m in mats:
    mesh.materials.append(m)
for poly, mi in zip(mesh.polygons, face_mats):
    poly.material_index = mi
    poly.use_smooth = False
mesh.update()

# ----------------------------------------------------------------------------
# Placement: head near the old camera, island far behind
# ----------------------------------------------------------------------------
old_cam = scene.camera
iso_dir = Vector((1.0, 1.0, 1.18)).normalized()   # direction island -> old camera

# camera basis: keep the island's framing direction, only move in close
target = Vector((0.0, 0.0, 2.0))
cam_dir = -iso_dir                                  # where the camera looks

DIST = 2.7
VIEW_DIST = 76.0                     # keep the island at its original scale

flat = Vector((iso_dir.x, iso_dir.y, 0.0)).normalized()
view_dir = -flat                       # camera looks horizontally at the island
right = Vector((0, 0, 1)).cross(view_dir).normalized()
up = Vector((0, 0, 1))

# camera sits far out at island height, so the island keeps its 14 deg size
cam_loc = flat * VIEW_DIST + Vector((0.0, 0.0, 4.2))
head_world = cam_loc + view_dir * DIST + right * 0.16 + up * (-0.02)

obj.location = head_world
obj.rotation_euler = (0.0, 0.0, math.radians(125))

cam_data = bpy.data.cameras.new("PortraitCam")
cam_data.type = "PERSP"
cam_data.lens = 50.0
cam_data.sensor_width = 36.0
cam_data.dof.use_dof = True
cam_data.dof.aperture_fstop = 7.1
cam_data.dof.aperture_blades = 7
cam_data.dof.focus_distance = DIST

cam = bpy.data.objects.new("PortraitCam", cam_data)
scene.collection.objects.link(cam)
cam.location = cam_loc
cam.rotation_euler = view_dir.to_track_quat("-Z", "Y").to_euler()
scene.camera = cam

# put the gradient backdrop behind THIS camera, not the old one
bg_obj = bpy.data.objects.get("Backdrop")
if bg_obj:
    bg_obj.location = cam_loc + view_dir * 220.0
    bg_obj.rotation_euler = view_dir.to_track_quat("-Z", "Y").to_euler()
    bg_obj.scale = (1.9, 1.9, 1.9)

# a slightly deeper sky behind the portrait
sky_mat = bpy.data.materials.get("SkyGradient")
if sky_mat:
    for node in sky_mat.node_tree.nodes:
        if node.type == "VALTORGB":
            els = node.color_ramp.elements
            els[0].color = hex_rgba("#CDEBFF")
            els[1].color = hex_rgba("#3E86CE")
            if len(els) > 2:
                els[1].color = hex_rgba("#6FB2E8")
                els[2].color = hex_rgba("#3E86CE")

# ----------------------------------------------------------------------------
# Portrait lighting
# ----------------------------------------------------------------------------
def area(name, loc, aim, size, energy, color, shape="SQUARE"):
    data = bpy.data.lights.new(name, type="AREA")
    data.shape = shape
    data.size = size
    data.energy = energy
    data.color = color
    o = bpy.data.objects.new(name, data)
    scene.collection.objects.link(o)
    o.location = loc
    o.rotation_euler = (aim - loc).to_track_quat("-Z", "Y").to_euler()
    return o


# key: warm, high camera-left
area("Key", cam_loc + right * -1.5 + up * 0.8 - flat * 0.3, head_world, 1.4, 70, (1.0, 0.9, 0.78))
# fill: cool, camera-right, soft
area("Fill", cam_loc + right * 1.7 + up * 0.0, head_world, 2.0, 22, (0.78, 0.86, 1.0))
# rim: behind Steve, separates him from the island
area("Rim", head_world - flat * 1.5 + up * 0.7 + right * -0.9, head_world, 1.0, 160, (0.95, 0.85, 0.75))

# ----------------------------------------------------------------------------
# Render
# ----------------------------------------------------------------------------
scene.render.resolution_x = RES_X
scene.render.resolution_y = int(round(RES_X * 0.625))
scene.render.resolution_percentage = 100
scene.cycles.samples = SAMPLES
scene.cycles.use_denoising = True
scene.view_settings.exposure = 0.0
scene.render.filepath = OUT
scene.render.use_persistent_data = True

bpy.ops.wm.save_as_mainfile(filepath=OUT.replace(".png", ".blend"))
bpy.ops.render.render(write_still=True)
print(f"[steve] rendered -> {OUT}")
