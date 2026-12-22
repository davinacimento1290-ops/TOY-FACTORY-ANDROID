import bpy
import os
from mathutils import Vector

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = os.path.join(ROOT, "app", "src", "main", "assets")
os.makedirs(OUT, exist_ok=True)

def reset():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)

def bevel_cube(name, location, scale, bevel=0.08):
    bpy.ops.mesh.primitive_cube_add(size=1, location=location)
    obj=bpy.context.object
    obj.name=name
    obj.dimensions=scale
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    if bevel:
        mod=obj.modifiers.new("Machined edge bevel","BEVEL")
        mod.width=bevel
        mod.segments=3
        bpy.context.view_layer.objects.active=obj
        bpy.ops.object.modifier_apply(modifier=mod.name)
    return obj

def cylinder(name, location, radius, depth, rotation=None, vertices=32):
    bpy.ops.mesh.primitive_cylinder_add(vertices=vertices, radius=radius,
        depth=depth, location=location, rotation=rotation or (0,0,0))
    obj=bpy.context.object
    obj.name=name
    bevel=obj.modifiers.new("Rounded metal edges","BEVEL")
    bevel.width=0.035
    bevel.segments=2
    bpy.context.view_layer.objects.active=obj
    bpy.ops.object.modifier_apply(modifier=bevel.name)
    return obj

def export_obj(name, objects, path):
    bpy.ops.object.select_all(action="DESELECT")
    for obj in objects:
        obj.select_set(True)
        bpy.context.view_layer.objects.active=obj
        bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    bpy.context.view_layer.objects.active=objects[0]
    bpy.ops.object.join()
    obj=bpy.context.object
    mesh=obj.to_mesh()
    mesh.calc_loop_triangles()
    with open(path,"w",encoding="utf-8") as f:
        f.write("# Blender-generated Toy Factory industrial prop\n")
        for v in mesh.vertices:
            p=obj.matrix_world @ v.co
            f.write("v %.6f %.6f %.6f\n"%(p.x,p.z,-p.y))
        for tri in mesh.loop_triangles:
            a,b,c=[i+1 for i in tri.vertices]
            f.write("f %d %d %d\n"%(a,b,c))
    obj.to_mesh_clear()

def build_press():
    reset()
    parts=[]
    parts.append(bevel_cube("Heavy base",(0,.25,0),(3.4,.5,3.0),.12))
    parts.append(bevel_cube("Left frame",(-1.35,1.65,0),(.42,2.5,2.4),.10))
    parts.append(bevel_cube("Right frame",(1.35,1.65,0),(.42,2.5,2.4),.10))
    parts.append(bevel_cube("Top crossbeam",(0,2.85,0),(3.2,.48,2.5),.12))
    parts.append(bevel_cube("Work platform",(0,.75,-.35),(2.45,.24,1.85),.08))
    parts.append(bevel_cube("Rear guard",(0,1.45,-1.05),(2.65,1.25,.18),.06))
    parts.append(cylinder("Main hydraulic ram",(0,2.0,0),.34,1.55))
    parts.append(cylinder("Ram collar",(0,2.78,0),.48,.18))
    parts.append(cylinder("Left flywheel",(-1.62,1.6,.35),.56,.20,(0,1.5708,0)))
    parts.append(cylinder("Right flywheel",(1.62,1.6,.35),.56,.20,(0,1.5708,0)))
    for x in (-1.35,1.35):
        parts.append(cylinder("Hydraulic side pipe",(x,1.35,-.55),.10,1.65))
    parts.append(bevel_cube("Front control housing",(0,1.05,1.25),(1.25,.68,.38),.10))
    parts.append(bevel_cube("Control display",(0,1.48,1.46),(.88,.34,.08),.035))
    for x in (-.48,0,.48):
        parts.append(cylinder("Control lamp",(x,1.49,1.52),.075,.06,(1.5708,0,0),20))
    export_obj("press",parts,os.path.join(OUT,"factory_machine.obj"))

def build_fan():
    reset()
    parts=[]
    parts.append(bevel_cube("Fan housing",(0,0,0),(2.5,2.5,.35),.18))
    parts.append(cylinder("Fan hub",(0,0,.28),.28,.22))
    for angle in (0,90,180,270):
        blade=bevel_cube("Fan blade",(0,.72,.25),(.24,1.15,.12),.07)
        blade.rotation_euler[2]=angle*3.14159265/180.0
        bpy.context.view_layer.objects.active=blade
        bpy.ops.object.transform_apply(location=False,rotation=True,scale=False)
        parts.append(blade)
    export_obj("fan",parts,os.path.join(OUT,"factory_fan.obj"))

build_press()
build_fan()
print("Generated Blender OBJ assets:", os.listdir(OUT))
