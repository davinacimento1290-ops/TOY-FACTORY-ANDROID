import bpy, os, math
from mathutils import Vector

# Original industrial sentinel silhouette. No cute/toy-like proportions.
bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)

def mat(name, color, metallic=.25, rough=.55):
    m=bpy.data.materials.new(name);m.diffuse_color=(*color,1);m.use_nodes=True
    p=m.node_tree.nodes.get("Principled BSDF")
    p.inputs["Base Color"].default_value=(*color,1)
    p.inputs["Metallic"].default_value=metallic;p.inputs["Roughness"].default_value=rough
    return m

graphite=mat("Graphite ceramic",(.018,.026,.032),.72,.34)
steel=mat("Oxidized steel",(.16,.21,.23),.86,.30)
rubber=mat("Black rubber",(.006,.010,.013),.05,.82)
amber=mat("Dim warning amber",(.62,.23,.035),.35,.28)
darkglass=mat("Black visor",(.002,.009,.012),.55,.12)
concrete=mat("Concrete backdrop",(.012,.018,.023),.25,.9)

def box(name, loc, dims, material, bevel=.035):
    bpy.ops.mesh.primitive_cube_add(size=1,location=loc);o=bpy.context.object;o.name=name;o.dimensions=dims
    bpy.ops.object.transform_apply(location=False,rotation=False,scale=True);o.data.materials.append(material)
    if bevel:
        b=o.modifiers.new("Worn machined edges","BEVEL");b.width=bevel;b.segments=2
        o.modifiers.new("Weighted normals","WEIGHTED_NORMAL")
    return o

def cyl(name, loc, radius, depth, material, rot=(0,0,0)):
    bpy.ops.mesh.primitive_cylinder_add(vertices=20,radius=radius,depth=depth,location=loc,rotation=rot)
    o=bpy.context.object;o.name=name;o.data.materials.append(material)
    b=o.modifiers.new("Machined rim","BEVEL");b.width=.025;b.segments=2
    return o

def limb(name, a, b, radius, material):
    mid=(Vector(a)+Vector(b))*.5;vec=Vector(b)-Vector(a)
    o=cyl(name,mid,radius,vec.length,material)
    o.rotation_euler=vec.to_track_quat("Z","Y").to_euler()
    return o

# Narrow head, heavy torso and asymmetrical industrial frame.
box("Torso armor",(0,0,2.05),(1.18,.58,1.55),graphite,.10)
box("Chest plate",(0,-.32,2.20),(.82,.12,.92),steel,.035)
box("Head housing",(0,-.02,3.20),(.72,.58,.82),graphite,.06)
box("Featureless visor",(0,-.326,3.25),(.56,.045,.20),darkglass,.018)
box("Single warning slit",(0,-.354,3.25),(.34,.018,.025),amber,.008)
box("Jaw plate",(0,-.31,2.96),(.48,.09,.18),steel,.02)
# Exposed neck pistons and shoulder joints.
for x in (-.27,.27):
    cyl("Neck piston",(x,-.01,2.79),.065,.42,steel)
    cyl("Shoulder bearing",(x*2.0,0,2.55),.24,.28,steel,(0,math.pi/2,0))
# Long arms hang below the waist; one forearm is a heavy tool housing.
limb("Left upper arm",(-.58,0,2.50),(-.86,-.02,1.55),.15,graphite)
limb("Left forearm",(-.86,-.02,1.55),(-.98,-.15,.62),.18,steel)
box("Left claw housing",(-.98,-.18,.42),(.34,.32,.48),rubber,.035)
limb("Right upper arm",(.58,0,2.50),(.83,.02,1.65),.16,graphite)
limb("Right forearm",(.83,.02,1.65),(1.05,-.12,.72),.19,steel)
box("Right tool block",(1.05,-.16,.48),(.38,.34,.55),graphite,.025)
# Long segmented legs and heavy boots.
for x in (-.30,.30):
    limb("Thigh",(x,0,1.35),(x*1.08,0,.62),.19,graphite)
    limb("Shin",(x*1.08,0,.62),(x*1.12,-.06,.12),.13,steel)
    box("Boot",(x*1.12,-.18,.08),(.42,.62,.20),rubber,.035)
# Cable harness and industrial spine.
for i in range(4):
    x=-.34+i*.22
    limb("Back cable",(x,.30,2.72),(x+.05,.42,.95),.035,rubber)
box("Back power unit",(0,.38,2.0),(.70,.25,.92),steel,.05)
box("Serial plate",(0,-.394,1.88),(.48,.025,.16),rubber,.008)
# Restrained warning markings.
for z in (1.55,2.65):
    box("Amber warning inset",(-.40,-.395,z),(.10,.018,.045),amber,.006)
# Architectural frame, wet concrete atmosphere.
box("Rear wall",(0,2.6,2.05),(7,.25,5.8),concrete,.02)
for x in (-2.5,2.5):
    box("Structural column",(x,2.25,2.2),(.18,.22,4.8),steel,.025)
for z in (.0,4.6):
    box("Structural beam",(0,2.25,z),(5.2,.22,.18),steel,.025)
for x in (-2.1,2.1):
    box("Warning strip",(x,2.10,1.0),(.035,.03,1.8),amber,.004)

bpy.ops.object.camera_add(location=(4.7,-10.8,3.1));cam=bpy.context.object
cam.rotation_euler=(Vector((0,0,1.95))-cam.location).to_track_quat("-Z","Y").to_euler()
cam.data.type="ORTHO";cam.data.ortho_scale=6.8;bpy.context.scene.camera=cam

def area(name,loc,power,color,size,target):
    bpy.ops.object.light_add(type="AREA",location=loc);o=bpy.context.object;o.name=name;o.data.energy=power
    o.data.color=color;o.data.shape="DISK";o.data.size=size
    o.rotation_euler=(Vector(target)-o.location).to_track_quat("-Z","Y").to_euler()
area("Cold overhead",( -3,-4,7),1150,(.40,.58,.68),4,(0,0,2))
area("Amber edge",(3,1,4),650,(.75,.25,.06),2,(0,0,2))
area("Low fill",(0,-5,1),170,(.26,.34,.39),3,(0,0,2))
scene=bpy.context.scene
try: scene.render.engine="BLENDER_EEVEE_NEXT"
except: scene.render.engine="BLENDER_EEVEE"
scene.render.resolution_x=1200;scene.render.resolution_y=1200;scene.render.resolution_percentage=100
scene.render.image_settings.file_format="PNG";scene.render.image_settings.color_mode="RGBA"
scene.world.color=(.004,.007,.010)
try: scene.view_settings.view_transform="AgX"
except: pass
out=os.path.abspath("app/src/main/res/drawable-nodpi/menu_mascot.png")
os.makedirs(os.path.dirname(out),exist_ok=True);scene.render.filepath=out
bpy.ops.render.render(write_still=True)
print("INDUSTRIAL_SENTINEL_EXPORTED",out,os.path.getsize(out))
