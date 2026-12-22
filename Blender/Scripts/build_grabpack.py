import bpy
import math
import os
from mathutils import Vector

# Original mechanical dual-hand GrabPack-inspired tool, created from primitives.
# Run: blender --background --python Blender/Scripts/build_grabpack.py

def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for datablocks in (bpy.data.meshes, bpy.data.curves, bpy.data.materials):
        pass

def material(name, color, metallic=0.0, roughness=0.45):
    mat = bpy.data.materials.new(name)
    mat.diffuse_color = (*color, 1.0)
    mat.use_nodes = True
    bsdf = mat.node_tree.nodes.get("Principled BSDF")
    bsdf.inputs["Base Color"].default_value = (*color, 1.0)
    bsdf.inputs["Metallic"].default_value = metallic
    bsdf.inputs["Roughness"].default_value = roughness
    return mat

def apply_mat(obj, mat):
    obj.data.materials.append(mat)
    return obj

def bevel(obj, amount=0.08, segments=3):
    mod = obj.modifiers.new("Manufactured edge bevel", "BEVEL")
    mod.width = amount
    mod.segments = segments
    obj.modifiers.new("Weighted corner normals", "WEIGHTED_NORMAL")
    return obj

def cube(name, loc, scale, mat, bevel_size=0.06):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc)
    obj = bpy.context.object
    obj.name = name
    obj.dimensions = scale
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    apply_mat(obj, mat)
    if bevel_size:
        bevel(obj, bevel_size)
    return obj

def cylinder(name, loc, radius, depth, mat, rotation=None, vertices=32):
    bpy.ops.mesh.primitive_cylinder_add(vertices=vertices, radius=radius, depth=depth, location=loc, rotation=rotation or (0,0,0))
    obj = bpy.context.object
    obj.name = name
    apply_mat(obj, mat)
    bevel(obj, 0.025, 2)
    return obj

def sphere(name, loc, scale, mat):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=24, ring_count=12, location=loc)
    obj = bpy.context.object
    obj.name = name
    obj.scale = scale
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    apply_mat(obj, mat)
    for p in obj.data.polygons:
        p.use_smooth = True
    return obj

def cable(name, points, mat, radius=0.045):
    curve = bpy.data.curves.new(name, "CURVE")
    curve.dimensions = "3D"
    curve.bevel_depth = radius
    curve.bevel_resolution = 4
    spline = curve.splines.new("BEZIER")
    spline.bezier_points.add(len(points)-1)
    for bp, point in zip(spline.bezier_points, points):
        bp.co = point
        bp.handle_left_type = "AUTO"
        bp.handle_right_type = "AUTO"
    obj = bpy.data.objects.new(name, curve)
    bpy.context.collection.objects.link(obj)
    apply_mat(obj, mat)
    return obj

def make_hand(prefix, x, side, shell, dark, accent, rubber):
    # Wrist cuff and forearm housing
    cylinder(prefix+"_Wrist_Cuff", (x, 0.0, 0.0), 0.36, 0.34, dark, (math.pi/2,0,0))
    cube(prefix+"_Forearm_Housing", (x, -0.35, -0.02), (0.66, 0.92, 0.48), shell, 0.12)
    cube(prefix+"_Accent_Rail", (x, -0.34, 0.235), (0.48, 0.66, 0.035), accent, 0.015)
    # Palm and fingers extend forward (-Y)
    sphere(prefix+"_Palm", (x, -0.98, -0.03), (0.36, 0.30, 0.25), shell)
    finger_offsets = [-0.235, -0.078, 0.078, 0.235]
    lengths = [0.34, 0.43, 0.40, 0.31]
    for i, (dx, length) in enumerate(zip(finger_offsets, lengths)):
        z = 0.02 if i in (1,2) else -0.015
        seg = cube(prefix+f"_Finger_{i+1}", (x+dx, -1.25-length/2, z), (0.115, length, 0.12), shell, 0.045)
        sphere(prefix+f"_FingerTip_{i+1}", (x+dx, -1.25-length, z), (0.062,0.07,0.065), accent)
        cube(prefix+f"_Knuckle_{i+1}", (x+dx, -1.39, z+0.065), (0.12,0.075,0.035), dark, 0.015)
    thumb_x = x + (0.37 if side == "L" else -0.37)
    thumb = cube(prefix+"_Thumb", (thumb_x, -1.02, -0.13), (0.16,0.32,0.15), shell, 0.055)
    thumb.rotation_euler[2] = math.radians(-25 if side == "L" else 25)
    sphere(prefix+"_Palm_Emitter", (x, -1.04, 0.205), (0.13,0.10,0.045), accent)
    # Cable connector at rear of housing
    cylinder(prefix+"_Cable_Port", (x, 0.17, 0.0), 0.16, 0.22, dark, (math.pi/2,0,0))
    cable(prefix+"_Retractable_Cable", [(x,0.27,0.0),(x*0.72,0.65,0.10),(x*0.5,1.15,0.16)], rubber, 0.055)

def main():
    clear_scene()
    shell = material("Enamel | industrial ivory", (0.72,0.78,0.76), 0.42, 0.28)
    dark = material("Graphite | rubberized metal", (0.045,0.06,0.075), 0.68, 0.32)
    accent = material("Signal orange", (1.0,0.22,0.035), 0.28, 0.3)
    rubber = material("Cable | woven black", (0.012,0.018,0.022), 0.05, 0.78)

    make_hand("Left_Hand", -0.78, "L", shell, dark, accent, rubber)
    make_hand("Right_Hand", 0.78, "R", shell, dark, accent, rubber)
    cube("Backpack_Core", (0.0,0.18,0.0), (1.05,0.48,0.72), dark, 0.14)
    cube("Backpack_Center_Plate", (0.0,-0.075,0.0), (0.68,0.06,0.43), shell, 0.04)
    cylinder("Central_Status_Lens", (0.0,-0.12,0.0), 0.13, 0.08, accent, (math.pi/2,0,0))
    for x in (-0.34,0.34):
        cylinder("Spool_Hub", (x,0.46,0.0), 0.20, 0.18, accent, (math.pi/2,0,0))
        cylinder("Spool_Cap", (x,0.565,0.0), 0.115, 0.045, dark, (math.pi/2,0,0))

    # Ground plane for a clean preview
    ground = material("Preview floor", (0.025,0.035,0.045), 0.15, 0.82)
    cube("Preview_Base", (0.0,0.0,-0.62), (3.2,2.3,0.12), ground, 0.03)

    bpy.ops.object.select_all(action="SELECT")
    bpy.context.view_layer.objects.active = bpy.context.selected_objects[0]
    for obj in bpy.context.selected_objects:
        obj.select_set(True)

    # Camera and lighting for the .blend preview
    bpy.ops.object.camera_add(location=(4.1,-5.2,3.1))
    camera = bpy.context.object
    camera.name = "Preview_Camera"
    direction = Vector((0,-0.35,0)) - camera.location
    camera.rotation_euler = direction.to_track_quat("-Z","Y").to_euler()
    camera.data.lens = 52
    bpy.context.scene.camera = camera
    bpy.ops.object.light_add(type="AREA", location=(1.5,-3.0,4.0))
    key = bpy.context.object
    key.name = "Preview_Key_Light"
    key.data.energy = 850
    key.data.shape = "DISK"
    key.data.size = 4.0
    key.rotation_euler = (math.radians(22),0,math.radians(18))
    bpy.ops.object.light_add(type="AREA", location=(-3.0,1.0,2.0))
    fill = bpy.context.object
    fill.name = "Preview_Fill_Light"
    fill.data.energy = 500
    fill.data.size = 3.0
    fill.rotation_euler = (math.radians(35),0,math.radians(-35))

    scene = bpy.context.scene
    scene.render.engine = "BLENDER_EEVEE_NEXT" if "BLENDER_EEVEE_NEXT" in bpy.types.RenderSettings.bl_rna.properties["engine"].enum_items.keys() else "BLENDER_EEVEE"
    scene.render.resolution_x = 1280
    scene.render.resolution_y = 900
    scene.render.resolution_percentage = 100
    scene.world.color = (0.025,0.025,0.025)

    out_dir = os.environ.get("TOY_FACTORY_EXPORT_DIR", os.path.abspath("Exports"))
    os.makedirs(out_dir, exist_ok=True)
    blend_path = os.path.join(out_dir, "ToyFactory_GrabPack.blend")
    glb_path = os.path.join(out_dir, "ToyFactory_GrabPack.glb")
    fbx_path = os.path.join(out_dir, "ToyFactory_GrabPack.fbx")
    bpy.ops.wm.save_as_mainfile(filepath=blend_path)

    # Export only the gameplay asset; preview camera/lights/base are excluded.
    bpy.ops.object.select_all(action="DESELECT")
    export_objects = [o for o in bpy.context.scene.objects if not o.name.startswith(("Preview_", "Preview_Base"))]
    for obj in export_objects:
        obj.select_set(True)
    bpy.context.view_layer.objects.active = export_objects[0]
    bpy.ops.export_scene.gltf(filepath=glb_path, export_format="GLB", use_selection=True)
    bpy.ops.export_scene.fbx(filepath=fbx_path, use_selection=True, apply_scale_options="FBX_SCALE_ALL")
    print("TOY_FACTORY_EXPORT_OK", blend_path, glb_path, fbx_path)

if __name__ == "__main__":
    main()
