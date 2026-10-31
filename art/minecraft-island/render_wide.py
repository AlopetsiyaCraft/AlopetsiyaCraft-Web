"""Render a 16:9 banner variant from the saved scene (.blend)."""

import bpy
import os

HERE = os.path.dirname(os.path.abspath(__file__))
bpy.ops.wm.open_mainfile(filepath=os.path.join(HERE, "minecraft-island.blend"))

scene = bpy.context.scene
scene.render.resolution_x = 2560
scene.render.resolution_y = 1440
scene.render.resolution_percentage = 100
scene.camera.data.ortho_scale = 66.0
# nudge the frame down so the waterfall is not cut by the bottom edge
up = scene.camera.matrix_world.col[1].xyz.normalized()
scene.camera.location = scene.camera.location + up * 1.2
scene.cycles.samples = 128
scene.render.filepath = os.path.join(HERE, "minecraft-island-wide.png")
bpy.ops.render.render(write_still=True)
print("[island] wide banner rendered")
