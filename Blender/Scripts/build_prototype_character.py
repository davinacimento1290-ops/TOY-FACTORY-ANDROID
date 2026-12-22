import bpy, os, json, math
from mathutils import Matrix, Vector
from bpy_extras import anim_utils

ROOT=os.path.abspath(os.path.join(os.path.dirname(__file__),"..",".."))
OUT=os.path.join(ROOT,"app","src","main","assets","prototype")
os.makedirs(OUT,exist_ok=True)

def clear():
    bpy.ops.object.select_all(action="SELECT"); bpy.ops.object.delete(use_global=False)
    for a in list(bpy.data.actions): bpy.data.actions.remove(a)

def material(name,color,metallic=0.0,roughness=.55):
    m=bpy.data.materials.new(name); m.diffuse_color=(*color,1); m.metallic=metallic; m.roughness=roughness; return m

MAT=material("Prototype | oxidized violet alloy",(.105,.055,.16),.62,.34)
DARK=material("Prototype | graphite joints",(.025,.032,.045),.72,.3)
GLOW=material("Prototype | warning core",(.72,.035,.075),.2,.24)
PALE=material("Prototype | worn ceramic",(.34,.28,.39),.28,.48)

def uv(name,loc,scale,mat):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=20,ring_count=12,location=loc)
    o=bpy.context.object;o.name=name;o.scale=scale; bpy.ops.object.transform_apply(location=False,rotation=False,scale=True);o.data.materials.append(mat);return o

def capsule(name,a,b,r,mat):
    mid=(Vector(a)+Vector(b))*.5; vec=Vector(b)-Vector(a)
    bpy.ops.mesh.primitive_cylinder_add(vertices=16,radius=r,depth=vec.length,location=mid)
    o=bpy.context.object;o.name=name;o.rotation_mode="QUATERNION";o.rotation_quaternion=vec.to_track_quat('Z','Y');o.data.materials.append(mat)
    bevel=o.modifiers.new("Rounded machined edges","BEVEL");bevel.width=.035;bevel.segments=3
    o.modifiers.new("Weighted normals","WEIGHTED_NORMAL")
    return o

def cube(name,loc,scale,mat,bevel=.04):
    bpy.ops.mesh.primitive_cube_add(size=1,location=loc);o=bpy.context.object;o.name=name;o.dimensions=scale
    bpy.ops.object.transform_apply(location=False,rotation=False,scale=True);o.data.materials.append(mat)
    if bevel:
        m=o.modifiers.new("Soft industrial edges","BEVEL");m.width=bevel;m.segments=3
        o.modifiers.new("Weighted normals","WEIGHTED_NORMAL")
    return o

# A tall, asymmetric mechanical toy-horror silhouette. Every body component is
# a real Blender mesh parented to an animated bone; no character sprites/images.
parts=[]
arm_data=bpy.data.armatures.new("Prototype_Rig")
arm=bpy.data.objects.new("Prototype_Rig",arm_data);bpy.context.collection.objects.link(arm)
bpy.context.view_layer.objects.active=arm;arm.select_set(True)
bpy.ops.object.mode_set(mode="EDIT")
bones={
 "root":((0,0,0),(0,0,1.0),None),
 "spine":((0,0,1.0),(0,0,2.05),"root"),
 "head":((0,0,2.05),(0,0,2.72),"spine"),
 "arm.L":((-.28,0,1.92),(-.78,0,1.12),"spine"),
 "forearm.L":((-.78,0,1.12),(-1.02,-.02,.42),"arm.L"),
 "arm.R":((.28,0,1.92),(.72,0,1.20),"spine"),
 "forearm.R":((.72,0,1.20),(1.04,-.02,.48),"arm.R"),
 "leg.L":((-.20,0,.98),(-.30,0,.48),"root"),
 "shin.L":((-.30,0,.48),(-.34,-.08,.08),"leg.L"),
 "leg.R":((.20,0,.98),(.30,0,.48),"root"),
 "shin.R":((.30,0,.48),(.34,-.08,.08),"leg.R"),
 "jaw":((0,-.10,2.35),(0,-.24,2.05),"head")
}
for name,(h,t,parent) in bones.items():
    b=arm_data.edit_bones.new(name);b.head=h;b.tail=t
    if parent:b.parent=arm_data.edit_bones[parent]
bpy.ops.object.mode_set(mode="OBJECT");arm.select_set(False)

def bind(obj,bone):
    bpy.context.view_layer.objects.active=obj;obj.select_set(True)
    obj.parent=arm;obj.parent_type="BONE";obj.parent_bone=bone
    obj.matrix_parent_inverse=(arm.matrix_world @ arm.data.bones[bone].matrix_local).inverted()
    obj.select_set(False);parts.append(obj)

# torso and head
bind(cube("Thorax | segmented shell",(0,0,1.62),(.62,.38,.92),MAT,.11),"spine")
bind(uv("Chest core",(0,-.205,1.68),(.20,.075,.25),GLOW),"spine")
bind(cube("Abdominal plate",(0,-.02,1.12),(.48,.34,.28),DARK,.07),"root")
bind(uv("Skull | elongated",(0,0,2.38),(.38,.32,.48),MAT),"head")
bind(cube("Face mask",(0,-.275,2.34),(.48,.09,.20),DARK,.035),"head")
for x in (-.13,.13):
    bind(uv("Optic lens",(x,-.333,2.40),(.055,.025,.07),GLOW),"head")
bind(cube("Lower jaw",(0,-.20,2.16),(.35,.16,.09),PALE,.025),"jaw")
# spine cables and shoulder armor
for side in (-1,1):
    bind(uv("Shoulder bearing",(side*.36,0,1.94),(.23,.24,.23),DARK),"spine")
    bind(uv("Shoulder armor",(side*.42,-.03,2.02),(.24,.27,.18),MAT),"spine")
    bind(capsule("Upper arm actuator",(side*.42,0,1.94),(side*.76,0,1.20),.115,MAT),"arm.L" if side<0 else "arm.R")
    bind(uv("Elbow joint",(side*.76,0,1.20),(.15,.15,.15),GLOW),"arm.L" if side<0 else "arm.R")
    bind(capsule("Forearm piston",(side*.76,0,1.20),(side*1.02,-.03,.48),.085,PALE),"forearm.L" if side<0 else "forearm.R")
    bind(uv("Wrist joint",(side*1.02,-.03,.48),(.12,.13,.12),DARK),"forearm.L" if side<0 else "forearm.R")
    bind(cube("Claw palm",(side*1.04,-.07,.32),(.23,.18,.20),MAT,.035),"forearm.L" if side<0 else "forearm.R")
    for finger in range(3):
        xx=side*(.96+finger*.08)
        bind(capsule("Metal finger",(xx,-.10,.28),(xx+side*.035,-.13,.12),.027,PALE),"forearm.L" if side<0 else "forearm.R")
    bind(uv("Hip bearing",(side*.20,0,.96),(.17,.18,.16),DARK),"root")
    bind(capsule("Thigh piston",(side*.20,0,.95),(side*.30,0,.48),.13,MAT),"leg.L" if side<0 else "leg.R")
    bind(uv("Knee joint",(side*.30,0,.48),(.14,.15,.14),GLOW),"leg.L" if side<0 else "leg.R")
    bind(capsule("Shin piston",(side*.30,0,.48),(side*.34,-.08,.10),.095,PALE),"shin.L" if side<0 else "shin.R")
    bind(cube("Foot housing",(side*.34,-.13,.08),(.32,.48,.16),DARK,.05),"shin.L" if side<0 else "shin.R")
# back-mounted spine and hanging cable-like armor
bind(cube("Dorsal reactor",(0,.25,1.66),(.38,.30,.78),DARK,.06),"spine")
for i in range(4):
    bind(cube("Dorsal rib",(0,.42,1.36+i*.18),(.48,.08,.055),PALE,.02),"spine")

# Animation actions use keyed pose transforms. The exporter samples each action
# and stores per-part matrices; Android interpolates them at runtime.
def key_pose(frame,values):
    for name,rot in values.items():
        p=arm.pose.bones[name];p.rotation_mode="XYZ";p.rotation_euler=rot
        p.keyframe_insert(data_path="rotation_euler",frame=frame,group=name)

def action(name,keys):
    bpy.context.view_layer.objects.active=arm;arm.select_set(True)
    for pose_bone in arm.pose.bones:
        pose_bone.rotation_mode="XYZ";pose_bone.rotation_euler=(0.0,0.0,0.0)
    # Blender 5 uses slotted Actions; the animation belongs to the Armature Object.
    act=bpy.data.actions.new(name)
    slot=act.slots.new(id_type="OBJECT",name=arm.name)
    arm.animation_data_create()
    arm.animation_data.action=act
    arm.animation_data.action_slot=slot
    for frame,pose in keys:key_pose(frame,pose)
    channelbag=anim_utils.action_ensure_channelbag_for_slot(act,slot)
    for fc in channelbag.fcurves:
        for kp in fc.keyframe_points:kp.interpolation="BEZIER"
    return act

zero={}
idle=action("Idle",[(1,zero),(16,{"head":(.025,0,.045),"spine":(.015,0,.018)}),(31,zero)])
walk=action("Walk",[(1,{"leg.L":(.55,0,0),"leg.R":(-.55,0,0),"arm.L":(-.48,0,0),"arm.R":(.48,0,0)}),(9,{"leg.L":(-.55,0,0),"leg.R":(.55,0,0),"arm.L":(.48,0,0),"arm.R":(-.48,0,0)}),(17,{"leg.L":(.55,0,0),"leg.R":(-.55,0,0),"arm.L":(-.48,0,0),"arm.R":(.48,0,0)}),(25,{"leg.L":(-.55,0,0),"leg.R":(.55,0,0),"arm.L":(.48,0,0),"arm.R":(-.48,0,0)}),(31,{"leg.L":(.55,0,0),"leg.R":(-.55,0,0),"arm.L":(-.48,0,0),"arm.R":(.48,0,0)})])
run=action("Run",[(1,{"leg.L":(.95,0,0),"leg.R":(-.95,0,0),"arm.L":(-.85,0,0),"arm.R":(.85,0,0),"spine":(.18,0,0)}),(8,{"leg.L":(-.95,0,0),"leg.R":(.95,0,0),"arm.L":(.85,0,0),"arm.R":(-.85,0,0),"spine":(.12,0,0)}),(16,{"leg.L":(.95,0,0),"leg.R":(-.95,0,0),"arm.L":(-.85,0,0),"arm.R":(.85,0,0),"spine":(.18,0,0)}),(24,{"leg.L":(-.95,0,0),"leg.R":(.95,0,0),"arm.L":(.85,0,0),"arm.R":(-.85,0,0),"spine":(.12,0,0)}),(31,{"leg.L":(.95,0,0),"leg.R":(-.95,0,0),"arm.L":(-.85,0,0),"arm.R":(.85,0,0),"spine":(.18,0,0)})])
search=action("Search",[(1,{"head":(.2,0,-.3),"arm.R":(-.8,0,-.35)}),(16,{"head":(-.18,0,.3),"arm.R":(-.5,0,.25)}),(31,{"head":(.2,0,-.3),"arm.R":(-.8,0,-.35)})])
reveal=action("Reveal",[(1,{"spine":(-.25,0,0),"head":(.35,0,0),"arm.L":(-1.05,0,-.4),"arm.R":(-1.05,0,.4)}),(16,{"spine":(.18,0,0),"head":(-.22,0,0),"arm.L":(-.55,0,-.2),"arm.R":(-.55,0,.2)}),(31,{"spine":(0,0,0),"head":(0,0,0)})])
chase=action("Chase",[(1,{"spine":(.22,0,0),"leg.L":(.9,0,0),"leg.R":(-.9,0,0),"arm.L":(-.9,0,-.2),"arm.R":(.9,0,.2)}),(8,{"spine":(.12,0,0),"leg.L":(-.9,0,0),"leg.R":(.9,0,0),"arm.L":(.9,0,.2),"arm.R":(-.9,0,-.2)}),(16,{"spine":(.22,0,0),"leg.L":(.9,0,0),"leg.R":(-.9,0,0),"arm.L":(-.9,0,-.2),"arm.R":(.9,0,.2)}),(24,{"spine":(.12,0,0),"leg.L":(-.9,0,0),"leg.R":(.9,0,0),"arm.L":(.9,0,.2),"arm.R":(-.9,0,-.2)}),(31,{"spine":(.22,0,0),"leg.L":(.9,0,0),"leg.R":(-.9,0,0),"arm.L":(-.9,0,-.2),"arm.R":(.9,0,.2)})])
recover=action("Recover",[(1,{"spine":(.55,0,0),"head":(.25,0,0)}),(16,{"spine":(.18,0,0),"head":(-.1,0,0)}),(31,{"spine":(0,0,0),"head":(0,0,0)})])

# Coordinate conversion Blender XYZ -> game X,Y,Z (X,Z,-Y).
C=Matrix(((1,0,0,0),(0,0,1,0),(0,-1,0,0),(0,0,0,1)))
Ci=C.inverted()
def col_major(m): return [float(m[r][c]) for c in range(4) for r in range(4)]
def write_obj(obj,path,rest_world):
    deps=bpy.context.evaluated_depsgraph_get();ev=obj.evaluated_get(deps);mesh=ev.to_mesh()
    with open(path,"w",encoding="utf-8") as f:
        f.write("# Blender-generated articulated Prototype component\n")
        for v in mesh.vertices:
            p=rest_world @ v.co
            q=C @ Vector((p.x,p.y,p.z,1))
            f.write("v %.7f %.7f %.7f\n"%(q.x,q.y,q.z))
        mesh.calc_loop_triangles()
        for tri in mesh.loop_triangles:
            a,b,c=[i+1 for i in tri.vertices];f.write("f %d %d %d\n"%(a,b,c))
    ev.to_mesh_clear()

# Capture the true neutral pose as the reference for every exported clip.
arm.animation_data.action=None
for pose_bone in arm.pose.bones:
    pose_bone.rotation_mode="XYZ";pose_bone.rotation_euler=(0.0,0.0,0.0)
bpy.context.scene.frame_set(1);bpy.context.view_layer.update()
rest={o.name:o.matrix_world.copy() for o in parts}
records=[]
for i,o in enumerate(parts):
    filename="part_%02d.obj"%i
    write_obj(o,os.path.join(OUT,filename),rest[o.name])
    records.append({"name":o.name,"file":filename})

actions={"idle":idle,"walk":walk,"run":run,"search":search,"reveal":reveal,"chase":chase,"recover":recover}
clips={}
scene=bpy.context.scene
for key,act in actions.items():
    arm.animation_data.action=act
    arm.animation_data.action_slot=act.slots[0]
    scene.frame_set(1);bpy.context.view_layer.update()
    frames=[]
    for frame in range(1,32,2):
        scene.frame_set(frame);bpy.context.view_layer.update();transforms=[]
        for o in parts:
            delta=o.matrix_world @ rest[o.name].inverted()
            transforms.append(col_major(C @ delta @ Ci))
        frames.append({"frame":frame-1,"matrices":transforms})
    clips[key]={"fps":24,"frames":frames,"duration":30,"loop":key in ("idle","walk","run","search","chase")}
with open(os.path.join(OUT,"prototype_character.json"),"w",encoding="utf-8") as f:
    json.dump({"name":"Prototype_Original_Articulated","parts":records,"animations":clips},f,separators=(",",":"))
print("PROTOTYPE_RIG_EXPORT_OK",len(records),"parts",len(clips),"clips")
