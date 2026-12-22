import bpy, os
from mathutils import Vector
bpy.ops.object.select_all(action="SELECT");bpy.ops.object.delete(use_global=False)
def mat(n,c,m=0,r=.55):
 x=bpy.data.materials.new(n);x.diffuse_color=(*c,1);x.use_nodes=True;p=x.node_tree.nodes.get("Principled BSDF");p.inputs["Base Color"].default_value=(*c,1);p.inputs["Metallic"].default_value=m;p.inputs["Roughness"].default_value=r;return x
teal=mat("Midnight teal fabric",(.025,.23,.25),.12,.78);dark=mat("Graphite",(.012,.025,.034),.55,.34);amber=mat("Amber glass",(.98,.48,.08),.28,.2);ivory=mat("Ivory ceramic",(.83,.78,.63),.08,.5);coral=mat("Signal coral",(.78,.13,.09),.12,.4);steel=mat("Brushed steel",(.24,.34,.39),.82,.26);back=mat("Backdrop",(.012,.023,.033),.18,.85)
def sphere(n,loc,sc,ma):
 bpy.ops.mesh.primitive_uv_sphere_add(segments=40,ring_count=24,location=loc);o=bpy.context.object;o.name=n;o.scale=sc;o.data.materials.append(ma);bpy.ops.object.shade_smooth();return o
def box(n,loc,sc,ma,bevel=.12):
 bpy.ops.mesh.primitive_cube_add(size=1,location=loc);o=bpy.context.object;o.name=n;o.dimensions=sc;bpy.ops.object.transform_apply(location=False,rotation=False,scale=True);o.data.materials.append(ma);b=o.modifiers.new("Soft toy edges","BEVEL");b.width=bevel;b.segments=4;o.modifiers.new("Weighted normals","WEIGHTED_NORMAL");return o
def cylinder(n,loc,r,d,ma):
 bpy.ops.mesh.primitive_cylinder_add(vertices=40,radius=r,depth=d,location=loc);o=bpy.context.object;o.name=n;o.data.materials.append(ma);b=o.modifiers.new("Rounded rim","BEVEL");b.width=.06;b.segments=3;return o
# Morrow: original owl-like factory night attendant, not based on an existing franchise character.
sphere("Morrow torso",(0,0,1.55),(1.18,.68,1.48),teal);sphere("Morrow head",(0,-.05,3.05),(1.12,.72,1),teal)
sphere("Left ear fin",(-.76,0,3.82),(.27,.28,.78),teal);sphere("Right ear fin",(.76,0,3.78),(.27,.28,.62),teal)
sphere("Face plate",(0,-.69,3),(.78,.16,.57),ivory)
for x in (-.38,.38):
 sphere("Eye socket",(x,-.82,3.18),(.25,.12,.27),dark);sphere("Amber eye",(x,-.925,3.18),(.145,.07,.16),amber);sphere("Eye glint",(x-.04,-.984,3.24),(.045,.025,.05),ivory)
sphere("Beak",(0,-.88,2.82),(.19,.18,.22),amber);sphere("Chest patch",(0,-.64,1.72),(.62,.12,.7),ivory)
box("Utility harness",(0,-.72,1.28),(1.65,.16,.24),coral,.09);box("Harness buckle",(0,-.83,1.28),(.28,.08,.22),steel,.04)
for x in (-.83,.83):
 sphere("Wing joint",(x,-.02,1.8),(.25,.3,.32),dark);sphere("Wing",(x*1.25,-.02,1.32),(.34,.42,.75),teal);sphere("Glove",(x*1.25,-.08,.65),(.27,.28,.25),steel)
for x in (-.42,.42):
 cylinder("Leg",(x,0,.28),.13,.55,dark);sphere("Foot",(x,-.18,.08),(.32,.45,.16),coral)
box("Dark industrial backdrop",(0,2.2,2.1),(8,.25,6),back,.1)
for x in (-3.1,3.1):box("Frame pillar",(x,1.95,2.4),(.16,.18,5),steel,.04)
for z in (0,4.8):box("Frame beam",(0,1.95,z),(6.4,.18,.16),steel,.04)
for x in (-2.5,2.5):
 for z in (1,2,3,4):sphere("Amber indicator",(x,1.78,z),(.055,.05,.055),amber)
bpy.ops.object.camera_add(location=(0,-10,2.25));cam=bpy.context.object;cam.rotation_euler=(Vector((0,0,2.05))-cam.location).to_track_quat("-Z","Y").to_euler();cam.data.type="ORTHO";cam.data.ortho_scale=7.6;bpy.context.scene.camera=cam
def light(n,loc,power,col,size,target):
 bpy.ops.object.light_add(type="AREA",location=loc);o=bpy.context.object;o.name=n;o.data.energy=power;o.data.color=col;o.data.shape="DISK";o.data.size=size;o.rotation_euler=(Vector(target)-o.location).to_track_quat("-Z","Y").to_euler()
light("Cold key",(-4,-5,6),950,(.35,.75,1),5,(0,0,2));light("Warm rim",(4,1,4),1250,(1,.31,.12),3,(0,0,2));light("Front fill",(0,-6,1),450,(.55,.85,1),4,(0,0,2))
s=bpy.context.scene
try:s.render.engine="BLENDER_EEVEE_NEXT"
except:s.render.engine="BLENDER_EEVEE"
s.render.resolution_x=1200;s.render.resolution_y=1200;s.render.resolution_percentage=100;s.render.image_settings.file_format="PNG";s.render.image_settings.color_mode="RGBA";s.render.film_transparent=False;s.world.color=(.006,.012,.02)
try:s.view_settings.view_transform="AgX"
except:pass
out=os.path.abspath("app/src/main/res/drawable-nodpi/menu_mascot.png");os.makedirs(os.path.dirname(out),exist_ok=True);s.render.filepath=out;bpy.ops.render.render(write_still=True);print("MENU_MASCOT_EXPORTED",out,os.path.getsize(out))
