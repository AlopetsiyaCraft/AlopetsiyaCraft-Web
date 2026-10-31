"""
Bald Minecraft Steve - procedural Blender scene builder.

Builds a blocky Minecraft Steve with:
  - Head (bald, no hair) + eyes
  - Torso (blue shirt) + arms + legs (skin)
  - Ground plane, 3-point lighting, camera
Verifies world-space bounding boxes and reports overlaps.

Run:  blender -b --python scripts/blender/steve.py
"""

import bpy
from mathutils import Vector

# ----------------------------------------------------------------------------
# Scene reset
# ----------------------------------------------------------------------------
bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
for datablocks in (bpy.data.meshes, bpy.data.materials, bpy.data.cameras, bpy.data.lights):
    pass  # keep file small but don't nuke everything blindly

scene = bpy.context.scene

# ----------------------------------------------------------------------------
# Helpers
# ----------------------------------------------------------------------------
def make_material(name, color, roughness=0.6, metallic=0.0):
    mat = bpy.data.materials.new(name=name)
    mat.use_nodes = True
    bsdf = mat.node_tree.nodes.get("Principled BSDF")
    bsdf.inputs["Base Color"].default_value = (*color, 1.0)
    bsdf.inputs["Roughness"].default_value = roughness
    bsdf.inputs["Metallic"].default_value = metallic
    return mat


def add_cube(name, location, dimensions, material):
    # Minecraft blocks are built from cubes; base cube size is 2 (spans -1..1)
    bpy.ops.mesh.primitive_cube_add(size=2.0, location=location)
    obj = bpy.context.active_object
    obj.name = name
    obj.dimensions = dimensions
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    if material is not None:
        obj.data.materials.append(material)
    return obj


def point_at(obj, target):
    direction = Vector(target) - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def world_bounds(obj):
    pts = [obj.matrix_world @ Vector(c) for c in obj.bound_box]
    mn = Vector((min(p[i] for p in pts) for i in range(3)))
    mx = Vector((max(p[i] for p in pts) for i in range(3)))
    return mn, mx


def bbox_overlap(a_mn, a_mx, b_mn, b_mx, tol=1e-4):
    return all(a_mn[i] <= b_mx[i] + tol and b_mn[i] <= a_mx[i] - tol for i in range(3))

# ----------------------------------------------------------------------------
# Materials
# ----------------------------------------------------------------------------
skin_mat = make_material("Steve_Skin", (0.72, 0.50, 0.33), roughness=0.55)
shirt_mat = make_material("Steve_Shirt", (0.12, 0.28, 0.62), roughness=0.7)
eye_mat = make_material("Steve_Eyes", (0.02, 0.012, 0.008), roughness=0.25)
ground_mat = make_material("Ground", (0.55, 0.55, 0.58), roughness=0.95)

# ----------------------------------------------------------------------------
# Character parts (1 Blender unit ~ 0.3 m; head cube = size 2 = 1 block)
# Front of the character faces -Y (toward the camera).
# ----------------------------------------------------------------------------

parts = []

head = add_cube("Steve_Head", (0.0, 0.0, 4.95), (2.0, 2.0, 2.0), skin_mat)
parts.append(head)

torso = add_cube("Steve_Torso", (0.0, 0.0, 3.1), (1.6, 1.6, 1.8), shirt_mat)
parts.append(torso)

for side, x in (("L", -1.15), ("R", 1.15)):
    arm = add_cube(f"Steve_Arm_{side}", (x, 0.0, 3.05), (0.7, 0.7, 1.9), skin_mat)
    parts.append(arm)

for side, x in (("L", -0.45), ("R", 0.45)):
    leg = add_cube(f"Steve_Leg_{side}", (x, 0.0, 1.1), (0.8, 0.8, 2.2), skin_mat)
    parts.append(leg)

for side, x in (("L", -0.38), ("R", 0.38)):
    eye = add_cube(f"Steve_Eye_{side}", (x, -1.05, 5.25), (0.45, 0.25, 0.5), eye_mat)
    parts.append(eye)

# ----------------------------------------------------------------------------
# Ground
# ----------------------------------------------------------------------------
bpy.ops.mesh.primitive_plane_add(size=60.0, location=(0.0, 0.0, 0.0))
ground = bpy.context.active_object
ground.name = "Ground"
ground.data.materials.append(ground_mat)

# ----------------------------------------------------------------------------
# Camera
# ----------------------------------------------------------------------------
bpy.ops.object.camera_add(location=(6.2, -11.0, 5.0))
camera = bpy.context.active_object
camera.name = "Camera"
camera.data.lens = 55
point_at(camera, (0.0, 0.0, 2.9))
scene.camera = camera

# ----------------------------------------------------------------------------
# Lighting (3-point setup)
# ----------------------------------------------------------------------------
def add_area(name, location, energy, size, color, target):
    bpy.ops.object.light_add(type="AREA", location=location)
    lamp = bpy.context.active_object
    lamp.name = name
    lamp.data.energy = energy
    lamp.data.shape = "DISK"
    lamp.data.size = size
    lamp.data.color = color
    point_at(lamp, target)
    return lamp

add_area("Key_Light", (6.0, -8.0, 11.0), 900, 5.0, (1.0, 0.96, 0.9), (0.0, 0.0, 3.0))
add_area("Fill_Light", (-7.0, -5.0, 5.0), 450, 4.0, (0.85, 0.9, 1.0), (0.0, 0.0, 3.0))
add_area("Rim_Light", (3.0, 6.0, 9.0), 1100, 3.0, (1.0, 1.0, 1.0), (0.0, 0.0, 4.0))

world = bpy.data.worlds.new("World")
world.use_nodes = True
bg = world.node_tree.nodes.get("Background")
bg.inputs["Color"].default_value = (0.35, 0.38, 0.45, 1.0)
bg.inputs["Strength"].default_value = 0.35
scene.world = world

# ----------------------------------------------------------------------------
# Render settings
# ----------------------------------------------------------------------------
scene.render.engine = "CYCLES"
scene.cycles.samples = 64
scene.cycles.use_denoising = True
scene.render.resolution_x = 640
scene.render.resolution_y = 640
scene.render.resolution_percentage = 100
scene.render.image_settings.file_format = "PNG"
scene.render.filepath = "/Users/dellrain/AlopetsiyaCraft-Web/public/steve.png"

# ----------------------------------------------------------------------------
# Verification: world-space bounds of every part
# ----------------------------------------------------------------------------
print("\n===== BOUNDS VERIFICATION =====")
bounds = {}
for p in parts:
    mn, mx = world_bounds(p)
    bounds[p.name] = (mn, mx)
    print(
        f"{p.name}: dims=({mx.x - mn.x:.3f}, {mx.y - mn.y:.3f}, {mx.z - mn.z:.3f}) "
        f"min=({mn.x:.3f},{mn.y:.3f},{mn.z:.3f}) max=({mx.x:.3f},{mx.y:.3f},{mx.z:.3f})"
    )

# Overlap check between character parts (allow tiny contact overlap)
print("\n===== OVERLAP CHECK =====")
overlaps = []
names = [p.name for p in parts]
for i in range(len(names)):
    for j in range(i + 1, len(names)):
        a_mn, a_mx = bounds[names[i]]
        b_mn, b_mx = bounds[names[j]]
        if bbox_overlap(a_mn, a_mx, b_mn, b_mx):
            overlaps.append((names[i], names[j]))
for pair in overlaps:
    print(f"OVERLAP (intentional joint ok): {pair[0]} <-> {pair[1]}")

# Sanity checks
head_top = max(bounds["Steve_Head"][1])
min_z = min(bounds[f"Steve_Leg_{s}"][0].z for s in ("L", "R"))
print(f"\nHead top: {head_top:.3f} | lowest leg bottom: {min_z:.3f}")
assert abs(head_top - 5.95) < 1e-3, "Head dimensions drifted from design"
print("Bounds verification finished.")

# ----------------------------------------------------------------------------
# Finalization: apply all transforms so meshes are clean
# ----------------------------------------------------------------------------
bpy.ops.object.select_all(action="DESELECT")
for p in parts:
    bpy.context.view_layer.objects.active = p
    p.select_set(True)
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)

# ----------------------------------------------------------------------------
# Save + render
# ----------------------------------------------------------------------------
bpy.ops.wm.save_as_mainfile(filepath="/Users/dellrain/AlopetsiyaCraft-Web/scripts/blender/steve.blend")
bpy.ops.render.render(write_still=True)
print("RENDER DONE -> /Users/dellrain/AlopetsiyaCraft-Web/public/steve.png")
