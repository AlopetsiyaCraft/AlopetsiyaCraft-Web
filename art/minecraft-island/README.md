# Minecraft floating island — Blender art

Procedurally generated voxel diorama rendered with Blender 5.2 (Cycles, CPU).

| File | What |
|---|---|
| `build_scene.py` | builds the whole scene from scratch and renders it |
| `minecraft-island.png` | final 2048×2048 render |
| `minecraft-island-wide.png` | 2560×1440 banner crop (`render_wide.py`) |
| `build_steve_closeup.py` | bald-Steve portrait against the island |
| `steve-closeup.png` | 2000×1250 portrait, 50 mm f/7.1, shallow DOF |
| `minecraft-island.blend` | saved scene, opens in Blender 4.5+ |

## Re-render

```bash
cd art/minecraft-island

# square art (default 2000², 128 samples)
/Applications/Blender.app/Contents/MacOS/Blender --background --factory-startup \
  --python build_scene.py -- --res 2048 --samples 160

# 16:9 banner from the saved .blend
/Applications/Blender.app/Contents/MacOS/Blender --background --factory-startup \
  --python render_wide.py

# portrait close-up (opens minecraft-island.blend, adds Steve + camera + lights)
/Applications/Blender.app/Contents/MacOS/Blender --background --factory-startup \
  --python build_steve_closeup.py -- --res 2000 --samples 180
```

Everything is one merged mesh with culled faces (~10k voxels → ~9k quads), so
rendering is fast: the 2048² / 160-sample frame takes ~50 s on an M4.

## What is in the scene

* floating island: terraced grass/dirt/stone column field, tapered underside,
  moss and vines on the rim
* oak cottage: cobble footing, log corners, plank walls, 5-step gable roof,
  chimney, door, glass windows, hanging lantern
* nether portal on a stone-brick ruin, emissive purple plane + fog-glow bloom
* pond at the rim, two-block stream and a three-wide waterfall into the void
  with mist puffs
* fenced wheat garden, pig, two sheep, Steve, creeper, flowers, grass tufts
* clouds, gradient sky backdrop, isometric orthographic camera, sun + fill

## Notes for Blender 5.x

* `scene.node_tree` is gone — the compositor lives in
  `scene.compositing_node_group` (a `CompositorNodeTree` node group).
* The Glare node is socket-driven: `glare.inputs["Type"].default_value = "Fog Glow"`.
* A world gradient does nothing with an orthographic camera (all rays share one
  direction), so the sky is an emissive plane placed behind the island.
* `view_transform = "Standard"` is what keeps the block colours saturated —
  AgX (the 4.x/5.x default) washes them out.

## Tweaks worth trying

* time of day: change `sun.rotation_euler` / `sun_data.color`, warm it up
* palette: all colours are the `MAT_SPEC` table at the top
* framing: `cam_data.ortho_scale` and `target`
* more/fewer props: `VOX` holds 1×1×1 blocks, `DETAIL` holds sub-block props
