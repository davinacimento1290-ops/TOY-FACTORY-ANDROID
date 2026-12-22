import bpy, os, json, math
from mathutils import Vector

ROOT=os.path.abspath(os.path.join(os.path.dirname(__file__),"..",".."))
OUT=os.path.join(ROOT,"app","src","main","assets")
os.makedirs(OUT,exist_ok=True)
FAMILIES=("crate","console","pressure_tank","generator","vent_fan","pipe_valve","storage_rack","medical_pod")

def clear():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)

def material(name,color,metal=.25):
    m=bpy.data.materials.new(name);m.diffuse_color=(*color,1);m.use_nodes=True
    p=m.node_tree.nodes.get("Principled BSDF")
    p.inputs["Base Color"].default_value=(*color,1)
    p.inputs["Metallic"].default_value=metal
    p.inputs["Roughness"].default_value=.42
    return m

def cube(name,loc,scale,mat,bevel=.04):
    bpy.ops.mesh.primitive_cube_add(size=1,location=loc)
    o=bpy.context.object;o.name=name;o.dimensions=scale
    bpy.ops.object.transform_apply(location=False,rotation=False,scale=True)
    o.data.materials.append(mat)
    if bevel:
        b=o.modifiers.new("Small machined bevel","BEVEL");b.width=bevel;b.segments=2
        o.modifiers.new("Weighted normals","WEIGHTED_NORMAL")
    return o

def cyl(name,loc,radius,depth,mat,rot=(0,0,0),verts=20):
    bpy.ops.mesh.primitive_cylinder_add(vertices=verts,radius=radius,depth=depth,location=loc,rotation=rot)
    o=bpy.context.object;o.name=name;o.data.materials.append(mat)
    b=o.modifiers.new("Rounded rim","BEVEL");b.width=.025;b.segments=2
    return o

def sphere(name,loc,radius,mat):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=12,ring_count=8,radius=radius,location=loc)
    o=bpy.context.object;o.name=name;o.data.materials.append(mat);return o

def build(family,variant,metal,paint,glow):
    objs=[]
    k=variant
    if family=="crate":
        w=1.15+(k%3)*.18;h=1.0+(k%4)*.12;d=1.0+(k%2)*.2
        objs.append(cube("Cargo shell",(0,0,0),(w,h,d),paint,.09))
        for x in (-w*.38,w*.38):
            objs.append(cube("Reinforcement",(x,0,d*.505),(.09,h*.92,.07),metal,.015))
        for y in (-h*.32,h*.32):
            objs.append(cube("Cross brace",(0,y,d*.51),(w*.9,.08,.08),glow,.015))
        objs.append(cube("Top plate",(0,h*.51,0),(w*.94,.08,d*.94),metal,.025))
    elif family=="console":
        objs.append(cube("Console base",(0,-.12,0),(1.35,.85,.9),metal,.1))
        objs.append(cube("Sloped control face",(0,.42,-.12),(1.25,.12,.78),paint,.06))
        for n in range(3+k%4):
            x=-.42+n*.22
            objs.append(cyl("Control dial",(x,.52,.08),.075,.10,glow))
        objs.append(cube("Screen",(0,.32,-.47),(.76,.40,.05),glow,.02))
        for x in (-.52,.52):
            objs.append(cube("Side armor",(x,.05,0),(.12,.65,.78),paint,.035))
    elif family=="pressure_tank":
        radius=.48+(k%3)*.07;depth=1.45+(k%4)*.12
        objs.append(cyl("Pressure vessel",(0,0,0),radius,depth,metal,verts=32))
        for y in (-depth*.38,depth*.38):
            objs.append(cyl("Tank collar",(0,y,0),radius*1.12,.13,paint,verts=32))
        objs.append(cyl("Valve stem",(0,depth*.58,0),.12,.35,metal))
        objs.append(cyl("Hand wheel",(0,depth*.78,0),.30,.09,glow,(math.pi/2,0,0)))
        objs.append(cube("Gauge mount",(radius*.9,.28,0),(.22,.30,.22),paint))
        objs.append(sphere("Pressure gauge",(radius*1.02,.35,0),.16,glow))
    elif family=="generator":
        objs.append(cube("Generator chassis",(0,0,0),(1.65,1.2,1.25),metal,.12))
        for x in (-.55,-.18,.18,.55):
            objs.append(cube("Cooling fin",(x,.05,.67),(.10,.85,.12),paint,.02))
        objs.append(cyl("Rotor housing",(0,.08,-.68),.42,.20,paint,(math.pi/2,0,0),32))
        objs.append(cyl("Rotor hub",(0,.08,-.82),.18,.16,glow,(math.pi/2,0,0)))
        objs.append(cube("Status screen",(0,.36,.64),(.52,.22,.04),glow,.015))
        for x in (-.62,.62):objs.append(cube("Foot",(x,-.67,0),(.32,.16,.95),paint))
    elif family=="vent_fan":
        objs.append(cube("Fan frame",(0,0,0),(1.55,1.55,.28),metal,.12))
        objs.append(cyl("Fan hub",(0,0,.22),.22,.22,glow))
        for a in range(3+(k%2)):
            ang=2*math.pi*a/(3+(k%2))
            blade=cube("Fan blade",(math.sin(ang)*.42,math.cos(ang)*.42,.23),(.22,.72,.10),paint,.04)
            blade.rotation_euler[2]=-ang
        for x in (-.62,.62):
            for y in (-.62,.62):objs.append(cyl("Mount",(x,y,.19),.07,.22,glow))
    elif family=="pipe_valve":
        for x in (-.42,.42):
            objs.append(cyl("Pipe riser",(x,0,0),.13,1.25,metal))
            objs.append(cyl("Flange",(x,.54,0),.23,.12,paint))
        objs.append(cyl("Cross pipe",(0,0,0),.14,1.0,metal,(0,0,math.pi/2)))
        objs.append(cyl("Valve stem",(0,.18,0),.08,.48,paint))
        objs.append(cyl("Valve wheel",(0,.47,0),.32,.08,glow,(math.pi/2,0,0)))
    elif family=="storage_rack":
        for x in (-.72,.72):
            objs.append(cube("Rack upright",(x,0,0),(.12,2.0,.18),metal))
        for y in (-.62,0,.62):
            objs.append(cube("Rack shelf",(0,y,0),(1.55,.10,.72),paint))
        for i in range(2+k%3):
            x=-.45+i*.42
            objs.append(cube("Stored box",(x,.24,.02),(.32,.42,.48),glow if i==k%3 else metal,.03))
    elif family=="medical_pod":
        objs.append(cyl("Pod body",(0,0,0),.58,1.85,metal,verts=32))
        objs.append(cyl("Top rim",(0,.94,0),.64,.12,paint,verts=32))
        objs.append(cyl("Bottom rim",(0,-.94,0),.64,.12,paint,verts=32))
        objs.append(cube("Observation window",(0,.08,.57),(.62,.92,.08),glow,.12))
        for x in (-.72,.72):
            objs.append(cube("Pod brace",(x,0,0),(.10,1.65,.10),paint))
    # Make one independent, game-ready mesh with its origin at its own center.
    bpy.ops.object.select_all(action="DESELECT")
    for o in objs:o.select_set(True)
    bpy.context.view_layer.objects.active=objs[0]
    bpy.ops.object.join()
    obj=bpy.context.object;obj.name=f"TF_{family}_{variant:02d}"
    bpy.ops.object.origin_set(type="ORIGIN_GEOMETRY",center="BOUNDS")
    bpy.ops.object.transform_apply(location=False,rotation=True,scale=True)
    return obj

def export_obj(obj,path):
    bpy.ops.object.select_all(action="DESELECT");obj.select_set(True);bpy.context.view_layer.objects.active=obj
    if hasattr(bpy.ops.wm,"obj_export"):
        bpy.ops.wm.obj_export(filepath=path,export_selected_objects=True,export_materials=False)
    else:
        bpy.ops.export_scene.obj(filepath=path,use_selection=True,use_materials=False,axis_forward="-Z",axis_up="Y")

def main():
    clear()
    steel=material("Brushed steel",(.34,.42,.45),.82)
    paint=material("Industrial enamel",(.08,.19,.23),.48)
    glow=material("Signal glass",(.08,.72,.78),.1)
    manifest=[]
    for family_index,family in enumerate(FAMILIES):
        for variant in range(10):
            clear()
            obj=build(family,variant,steel,paint,glow)
            name=f"factory_prop_{family_index*10+variant+1:03d}.obj"
            export_obj(obj,os.path.join(OUT,name))
            manifest.append({"id":family_index*10+variant+1,"family":family,"name":obj.name,"file":name})
    with open(os.path.join(OUT,"factory_prop_manifest.json"),"w",encoding="utf-8") as f:
        json.dump(manifest,f,ensure_ascii=False,indent=2)
    print("FACTORY_80_MODELS_OK",len(manifest))
if __name__=="__main__":main()
