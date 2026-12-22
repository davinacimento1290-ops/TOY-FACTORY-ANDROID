import bpy
import os
import math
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
        bpy.ops.object.select_all(action="DESELECT")
        obj.select_set(True)
        bpy.context.view_layer.objects.active=obj
        bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    bpy.ops.object.select_all(action="DESELECT")
    for obj in objects:
        obj.select_set(True)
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
    export_obj("fan",parts,os.path.join(OUT,"factory_fan.obj"))

build_press()
build_fan()
print("Generated Blender OBJ assets:", os.listdir(OUT))


# Twelve original sector architecture kits. Each kit is a real Blender mesh:
# stair treads, rails, landings, crates, wall panels, ducts and sector landmarks.
def sector_box(name, location, dimensions, bevel=0.045):
    obj=bevel_cube(name, location, dimensions, bevel)
    for mod in list(obj.modifiers):
        bpy.context.view_layer.objects.active=obj
        bpy.ops.object.modifier_apply(modifier=mod.name)
    return obj

def sector_beam(name, a, b, radius=0.075):
    av=Vector(a); bv=Vector(b); delta=bv-av
    bpy.ops.mesh.primitive_cylinder_add(vertices=12, radius=radius,
        depth=delta.length, location=(av+bv)*0.5)
    obj=bpy.context.object
    obj.name=name
    obj.rotation_mode="QUATERNION"
    obj.rotation_quaternion=delta.to_track_quat("Z","Y")
    bevel=obj.modifiers.new("Rounded beam edges","BEVEL")
    bevel.width=min(radius*.35,.025)
    bevel.segments=2
    bpy.context.view_layer.objects.active=obj
    bpy.ops.object.modifier_apply(modifier=bevel.name)
    return obj

def sector_cylinder(name, location, radius, depth, rotation=None):
    return cylinder(name, location, radius, depth, rotation, 24)

def build_sector_architectures():
    for sector in range(12):
        reset()
        parts=[]
        side=-1 if sector%2==0 else 1
        stair_x=side*28.0
        # Nine individually modeled treads rise 2.4m into a guarded service landing.
        for step in range(9):
            game_z=8.5+step*.88
            blender_y=-game_z
            height=.16+step*.27
            parts.append(sector_box("Stair tread %02d"%step,
                (stair_x,blender_y,height),(4.5,1.02,.32),.055))
            for rail_side in (-1,1):
                rx=stair_x+rail_side*2.18
                parts.append(sector_box("Stair baluster",
                    (rx,blender_y,height+.43),(.10,.10,.88),.025))
        parts.append(sector_box("Upper stair landing",
            (stair_x,-17.5,2.52),(5.6,3.8,.34),.07))
        # Continuous handrails follow the stair slope and protect the landing.
        for rail_side in (-1,1):
            rx=stair_x+rail_side*2.18
            parts.append(sector_beam("Inclined handrail",
                (rx,-8.0,.88),(rx,-16.2,3.18),.065))
            parts.append(sector_beam("Landing handrail",
                (rx,-16.2,3.18),(rx,-19.0,3.18),.065))
        # Opposite-side storage: grounded, stacked crates with reinforced corners.
        storage_x=-side*28.0
        for row in range(2):
            for col in range(3):
                bx=storage_x+(col-1)*2.0
                by=-(row*4.2-2.0)
                bz=.85+(0.0 if (row+col)%2 else .0)
                parts.append(sector_box("Reinforced cargo crate",
                    (bx,by,bz),(1.72,1.72,1.70),.09))
                parts.append(sector_box("Crate lid",
                    (bx,by,bz+.88),(1.78,1.78,.12),.035))
                for dx in (-.70,.70):
                    parts.append(sector_box("Crate corner strap",
                        (bx+dx,by-.87,bz),(.08,.06,1.55),.018))
        # Repeated structural language gives each complex scale without closing the route.
        for x in (-34.0,-15.0,15.0,34.0):
            parts.append(sector_box("Steel support column",
                (x,0,6.0),(.38,70.0,12.0),.045))
            parts.append(sector_box("Column foot",
                (x,0,.28),(1.25,1.25,.56),.06))
        for y in (-27.0,-9.0,9.0,27.0):
            parts.append(sector_beam("Overhead truss",
                (-35.0,y,12.9),(35.0,y,12.9),.11))
        # Service ducts and pipe runs are suspended above head height.
        for x in (-10.0,-6.0,6.0,10.0):
            parts.append(sector_cylinder("Overhead service pipe",
                (x,0,10.8),.16,70.0,(1.5708,0,0)))
        # Sector-specific hero assembly, deliberately different from the other kits.
        if sector==0:  # GrabPack depot and repair benches
            for x in (-8,0,8):
                parts.append(sector_box("GrabPack workbench",(x,-2,1.1),(5.5,3.0,2.2),.1))
                parts.append(sector_box("Tool board",(x,-3.55,3.4),(4.8,.18,2.2),.05))
            parts.append(sector_beam("Overhead parts hoist",(-12,0,8),(12,0,8),.18))
        elif sector==1:  # Power substation
            for x in (-24,-12,0,12,24):
                parts.append(sector_box("Transformer housing",(x,-2,2.6),(6.0,8.0,5.2),.16))
                for coil in range(3):
                    parts.append(sector_cylinder("Transformer coil",
                        (x-1.7+coil*1.7,-2,5.5),.62,6.5,(1.5708,0,0)))
        elif sector==2:  # Toy manufacturing
            for x in (-12,0,12):
                parts.append(sector_box("Assembly conveyor",(x,0,.72),(5.4,62,.38),.08))
                for n in range(10):
                    parts.append(sector_cylinder("Conveyor roller",
                        (x,-28+n*6,.53),.17,5.0,(0,1.5708,0)))
            parts.append(sector_box("Press gantry",(0,-8,3.7),(9,7,7.4),.15))
        elif sector==3:  # Testing laboratory
            for x in (-24,-8,8,24):
                parts.append(sector_box("Test chamber",(x,-4,3.2),(8,12,6.4),.16))
                parts.append(sector_box("Observation window",(x,-10.1,3.4),(5.4,.12,3.8),.04))
                parts.append(sector_box("Test console",(x,-15,1.0),(4.5,1.5,2.0),.08))
        elif sector==4:  # Recreation hall
            parts.append(sector_box("Stage platform",(0,-16,.6),(28,12,1.2),.12))
            for row in range(4):
                for seat in range(8):
                    parts.append(sector_box("Auditorium seat",
                        (-14+seat*4,-26+row*3,1.0),(2.4,1.5,1.8),.12))
            parts.append(sector_beam("Stage arch",(-14,-8,8),(14,-8,8),.18))
        elif sector==5:  # School wing
            for x in (-24,-18,18,24):
                for n in range(6):
                    parts.append(sector_box("School locker",
                        (x,-18+n*3,1.45),(1.5,1.2,2.9),.055))
            for x in (-12,-4,4,12):
                parts.append(sector_box("Classroom desk",(x,-4,.85),(2.4,1.5,.18),.04))
                parts.append(sector_box("Classroom chair",(x,-1.8,.55),(1.0,1.0,1.1),.05))
        elif sector==6:  # Textile complex
            for x in (-24,-12,0,12,24):
                parts.append(sector_box("Loom frame",(x,-4,3.2),(4.2,5.5,6.4),.12))
                for n in range(4):
                    parts.append(sector_cylinder("Fabric roller",
                        (x,-4+n*1.1,2.0),.48,4.0,(0,1.5708,0)))
        elif sector==7:  # Logistics and freight
            for x in (-8,8):
                parts.append(sector_beam("Freight rail",(x,30,.22),(x,-30,.22),.16))
            for row in range(3):
                for col in range(4):
                    parts.append(sector_box("Freight pallet",
                        (-24+col*16,-18+row*15,.55),(5.2,4.8,1.1),.08))
            parts.append(sector_box("Cargo lift platform",(0,-5,2.0),(12,12,.45),.08))
        elif sector==8:  # Underground research
            for x in (-24,-8,8,24):
                parts.append(sector_cylinder("Research containment pod",
                    (x,-6,3.4),2.5,6.8))
                parts.append(sector_box("Pod observation band",
                    (x,-8.55,3.4),(4.2,.14,3.2),.04))
        elif sector==9:  # Medical archive
            for x in (-22,-8,8,22):
                parts.append(sector_box("Medical archive cabinet",
                    (x,-8,2.0),(5.2,2.2,4.0),.10))
            for x in (-12,0,12):
                parts.append(sector_box("Recovery examination bed",
                    (x,-2,1.0),(3.2,7.0,1.0),.10))
                parts.append(sector_box("Bed headboard",
                    (x,-5.2,1.8),(3.2,.22,1.5),.06))
        elif sector==10:  # Industrial core
            parts.append(sector_cylinder("Main turbine housing",(0,-4,4.0),5.0,8.0))
            for n in range(8):
                angle=n*math.tau/8
                x=math.cos(angle)*6.0
                y=-4+math.sin(angle)*6.0
                parts.append(sector_beam("Turbine support",(x,y,.5),(x,y,8.0),.18))
            parts.append(sector_box("Control dais",(0,-18,.8),(22,8,1.6),.12))
        else:  # Prototype facility
            for x in (-24,-12,0,12,24):
                parts.append(sector_box("Containment cell",(x,-8,4.0),(9,16,8),.14))
                parts.append(sector_box("Cell viewing panel",(x,-16.1,4.0),(6,.12,4.8),.035))
            parts.append(sector_box("Central containment monolith",(0,12,6.0),(8,5,12),.16))
            for x in (-5,5):
                parts.append(sector_beam("Containment brace",(x,12,0),(x,12,12),.16))
        export_obj("sector_arch_%02d"%sector,parts,
            os.path.join(OUT,"sector_arch_%02d.obj"%sector))
    print("Generated 12 Blender sector architecture kits with stairs, rails and cargo props.")

build_sector_architectures()
