import bpy, os, json, math
from mathutils import Vector

# 599 production-ready static prop meshes for TOY-FACTORY-ANDROID.
# Each catalog entry is a distinct Blender mesh object with stable metadata.
ROOT = os.path.abspath(os.environ.get("TOY_FACTORY_EXPORT_DIR", "Exports"))
os.makedirs(ROOT, exist_ok=True)
SECTORS = [
    "01_MEDICAL", "02_MAINTENANCE", "03_TOOL_DEPOT", "04_POWER",
    "05_ASSEMBLY", "06_TESTING", "07_RECREATION", "08_TEXTILE",
    "09_LOGISTICS", "10_UNDERGROUND_RESEARCH", "11_INDUSTRIAL_CORE",
    "12_PROTOTYPE_FACILITY"
]
FAMILIES = [
    "storage_crate", "industrial_rack", "control_console", "pressure_tank",
    "ventilation_fan", "pipe_valve", "generator", "conveyor_module",
    "hydraulic_press", "medical_pod", "lab_instrument", "rail_component",
    "toy_mold", "ceiling_luminaire", "security_door", "cable_tray",
    "cooling_unit", "workbench", "warning_beacon", "lift_component"
]
PALETTES = [
    ((.48,.53,.52,1),(.10,.22,.25,1),(.18,.68,.72,1)),
    ((.36,.43,.45,1),(.08,.15,.18,1),(.85,.48,.12,1)),
    ((.52,.48,.38,1),(.12,.19,.20,1),(.90,.62,.18,1)),
    ((.38,.47,.48,1),(.08,.16,.18,1),(.18,.82,.48,1)),
    ((.44,.48,.43,1),(.12,.19,.18,1),(.92,.55,.12,1)),
    ((.40,.47,.52,1),(.08,.16,.22,1),(.18,.58,.90,1)),
    ((.48,.42,.46,1),(.18,.10,.18,1),(.82,.25,.52,1)),
    ((.45,.46,.42,1),(.12,.15,.14,1),(.92,.62,.18,1)),
    ((.43,.47,.49,1),(.09,.15,.19,1),(.22,.68,.76,1)),
    ((.32,.39,.42,1),(.05,.09,.13,1),(.28,.48,.86,1)),
    ((.40,.45,.46,1),(.06,.11,.14,1),(.90,.30,.12,1)),
    ((.30,.34,.40,1),(.035,.055,.08,1),(.68,.18,.32,1))
]

def material(name, rgba, metallic, roughness, emission=0.0):
    m=bpy.data.materials.get(name) or bpy.data.materials.new(name)
    m.diffuse_color=rgba
    m.use_nodes=True
    p=m.node_tree.nodes.get("Principled BSDF")
    p.inputs["Base Color"].default_value=rgba
    p.inputs["Metallic"].default_value=metallic
    p.inputs["Roughness"].default_value=roughness
    if emission:
        p.inputs["Emission Color"].default_value=rgba
        p.inputs["Emission Strength"].default_value=emission
    return m

def add_box(name, loc, dims, mat, bevel=.035):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc)
    o=bpy.context.object; o.name=name; o.dimensions=dims
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(mat)
    if bevel:
        b=o.modifiers.new("Manufactured edge radius","BEVEL")
        b.width=bevel; b.segments=2
        o.modifiers.new("Weighted corner normals","WEIGHTED_NORMAL")
    return o

def add_cylinder(name, loc, radius, depth, mat, axis="Z", vertices=20):
    rot=(0,0,0) if axis=="Z" else ((math.pi/2,0,0) if axis=="Y" else (0,math.pi/2,0))
    bpy.ops.mesh.primitive_cylinder_add(vertices=vertices, radius=radius, depth=depth, location=loc, rotation=rot)
    o=bpy.context.object; o.name=name; o.data.materials.append(mat)
    b=o.modifiers.new("Machined rim","BEVEL"); b.width=.018; b.segments=2
    return o

def add_sphere(name, loc, scale, mat):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=12, ring_count=8, location=loc)
    o=bpy.context.object; o.name=name; o.scale=scale
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(mat)
    return o

def add_torus(name, loc, major, minor, mat, axis="Z"):
    rot=(0,0,0) if axis=="Z" else ((math.pi/2,0,0) if axis=="Y" else (0,math.pi/2,0))
    bpy.ops.mesh.primitive_torus_add(major_radius=major, minor_radius=minor, major_segments=24, minor_segments=8, location=loc, rotation=rot)
    o=bpy.context.object; o.name=name; o.data.materials.append(mat)
    return o

def build_prop(index, sector, family, variant, mats):
    steel, shell, accent = mats
    v=variant
    w=0.8+(v%5)*.16
    h=0.9+((v*3)%6)*.13
    d=0.75+((v*7)%4)*.18
    parts=[]
    def box(n,p,s,m=steel,b=.035): parts.append(add_box(n,p,s,m,b))
    def cyl(n,p,r,dep,m=steel,axis="Z"): parts.append(add_cylinder(n,p,r,dep,m,axis))
    def sphere(n,p,s,m=accent): parts.append(add_sphere(n,p,s,m))
    def torus(n,p,r,mi,m=accent,axis="Z"): parts.append(add_torus(n,p,r,mi,m,axis))
    f=family
    if f=="storage_crate":
        box("Reinforced cargo shell",(0,0,0),(w,h,d),shell,.07)
        for x in (-w*.38,w*.38): box("Corner armor",(x,0,d*.51),(.10,h*.92,.07),steel)
        for y in (-h*.30,h*.30): box("Cross brace",(0,y,d*.53),(w*.92,.075,.06),accent)
        box("Lid plate",(0,h*.52,0),(w*.94,.08,d*.94),steel)
    elif f=="industrial_rack":
        for x in (-w*.48,w*.48): box("Rack upright",(x,0,0),(.10,h*2,.13),steel)
        for y in (-h*.65,0,h*.65): box("Load shelf",(0,y,0),(w,.09,d),shell)
        for n in range(2+v%3): box("Stored case",(-w*.30+n*w*.30,.15,d*.08),(.22,.28,.30),accent,.025)
    elif f=="control_console":
        box("Console plinth",(0,-.12,0),(1.25,.75,.88),steel,.08)
        box("Angled control fascia",(0,.34,-.16),(1.15,.13,.72),shell,.04)
        box("Display glass",(0,.30,-.54),(.68,.36,.045),accent,.015)
        for n in range(3+v%4): cyl("Control dial",(-.42+n*.21,.47,.06),.065,.09,accent)
        for x in (-.54,.54): box("Side armor",(x,.04,0),(.10,.58,.72),shell)
    elif f=="pressure_tank":
        r=.42+(v%4)*.055; depth=1.3+(v%5)*.12
        cyl("Pressure vessel",(0,0,0),r,depth,steel)
        for z in (-depth*.38,depth*.38): torus("Tank collar",(0,0,z),r*1.03,.065,shell)
        cyl("Valve stem",(0,0,depth*.60),.10,.30,steel)
        torus("Hand wheel",(0,0,depth*.78),.25,.035,accent)
        sphere("Pressure gauge",(r,.10,.25),(.14,.06,.14),accent)
    elif f=="ventilation_fan":
        box("Fan housing",(0,0,0),(1.35,1.35,.22),steel,.10)
        torus("Rotor ring",(0,0,.15),.48,.055,shell)
        cyl("Rotor hub",(0,0,.20),.16,.22,accent)
        for n in range(4):
            a=n*math.pi/2+v*.08
            blade=add_box("Fan blade",(math.cos(a)*.27,math.sin(a)*.27,.20),(.18,.58,.07),shell,.025)
            blade.rotation_euler[2]=a; parts.append(blade)
    elif f=="pipe_valve":
        for x in (-.36,.36):
            cyl("Pipe riser",(x,0,0),.12,1.15,steel)
            torus("Flange",(x,0,.38),.17,.045,shell)
        cyl("Cross pipe",(0,0,0),.13,.95,steel,"X")
        cyl("Valve stem",(0,0,.30),.075,.48,shell)
        torus("Valve wheel",(0,0,.57),.27,.04,accent)
    elif f=="generator":
        box("Generator chassis",(0,0,0),(1.5,1.0,1.15),steel,.10)
        for x in (-.55,-.18,.18,.55): box("Cooling fin",(x,.04,.60),(.09,.72,.10),shell)
        cyl("Rotor housing",(0,-.55,.02),.34,.16,shell,"Y")
        cyl("Rotor cap",(0,-.66,.02),.15,.08,accent,"Y")
        box("Status screen",(0,.52,.36),(.46,.035,.20),accent,.012)
        for x in (-.58,.58): box("Mounting foot",(x,-.52,-.48),(.28,.16,.82),shell)
    elif f=="conveyor_module":
        box("Conveyor frame",(0,0,0),(1.55,.28,.92),steel,.05)
        box("Belt surface",(0,.17,0),(1.48,.06,.82),shell,.02)
        for x in (-.60,-.30,0,.30,.60): cyl("Roller",(x,.02,0),.095,.88,accent,"Y")
        for x in (-.68,.68): cyl("Drive drum",(x,.02,0),.16,.92,steel,"Y")
    elif f=="hydraulic_press":
        for x in (-.52,.52): box("Press column",(x,0,0),(.13,1.8,.16),steel)
        box("Press crown",(0,.82,0),(1.25,.20,.48),shell)
        box("Press bed",(0,-.75,0),(1.35,.18,.70),steel)
        box("Hydraulic ram",(0,.10,0),(.34,.85,.34),accent,.06)
        cyl("Ram piston",(0,-.38,0),.11,.62,shell)
    elif f=="medical_pod":
        cyl("Pod body",(0,0,0),.52,1.75,steel)
        torus("Upper rim",(0,0,.87),.54,.07,shell)
        torus("Lower rim",(0,0,-.87),.54,.07,shell)
        box("Observation window",(0,-.47,.05),(.54,.07,.92),accent,.09)
        for x in (-.62,.62): box("Pod brace",(x,0,0),(.10,.12,1.55),shell)
    elif f=="lab_instrument":
        box("Instrument base",(0,0,0),(1.05,.32,.80),steel,.06)
        box("Instrument housing",(0,.35,0),(.72,.55,.62),shell,.08)
        box("Optical display",(0,.38,-.34),(.48,.28,.04),accent,.015)
        for x in (-.28,.28): cyl("Sample socket",(x,.55,.18),.09,.18,accent)
        for x in (-.40,.40): cyl("Calibration knob",(x,.18,.42),.08,.12,steel)
    elif f=="rail_component":
        box("Rail sleeper",(0,-.35,0),(1.5,.16,.48),shell)
        for x in (-.42,.42): box("Rail section",(x,.02,0),(.16,.14,.78),steel)
        for x in (-.42,.42): torus("Fastener",(x,-.22,.24),.07,.025,accent)
    elif f=="toy_mold":
        box("Mold base",(0,-.12,0),(1.15,.20,.85),steel,.05)
        box("Mold upper",(0,.20,0),(1.08,.40,.78),shell,.07)
        for x in (-.28,.28): cyl("Mold socket",(x,.43,.18),.13,.08,accent)
        box("Mold cavity",(0,.43,-.40),(.55,.04,.22),accent,.03)
    elif f=="ceiling_luminaire":
        box("Fixture housing",(0,0,0),(1.30,.18,.48),steel,.06)
        box("Diffuser",(0,-.11,0),(1.16,.045,.34),accent,.025)
        for x in (-.48,.48): box("Mounting clip",(x,.13,0),(.10,.18,.18),shell)
    elif f=="security_door":
        box("Door leaf",(0,0,0),(1.25,2.15,.16),shell,.04)
        box("Reinforced panel",(0,0,.10),(.92,1.70,.08),steel,.03)
        for y in (-.72,.72): box("Hinge",( -.68,y,0),(.10,.24,.20),accent)
        cyl("Lock cylinder",(.50,-.20,.15),.08,.09,accent,"Y")
    elif f=="cable_tray":
        box("Tray base",(0,0,0),(1.55,.10,.42),steel)
        for z in (-.18,.18): box("Tray lip",(0,.13,z),(1.55,.24,.07),shell)
        for x in (-.55,-.18,.18,.55): box("Cable bundle",(x,.17,0),(.08,.07,.22),accent,.025)
    elif f=="cooling_unit":
        box("Cooling shell",(0,0,0),(1.30,1.20,.95),steel,.09)
        for x in (-.38,-.12,.12,.38): box("Cooling grille",(x,.12,.50),(.08,.72,.06),shell)
        cyl("Fan center",(0,.20,-.51),.28,.14,accent,"Y")
        torus("Fan guard",(0,.20,-.59),.43,.035,shell,"Y")
    elif f=="workbench":
        box("Workbench top",(0,.55,0),(1.65,.14,.86),shell,.04)
        for x in (-.68,.68):
            for z in (-.32,.32): box("Workbench leg",(x,-.05,z),(.10,1.05,.10),steel)
        box("Tool drawer",(0,.20,-.34),(1.35,.28,.10),steel)
        for x in (-.42,0,.42): cyl("Drawer pull",(x,.20,-.42),.045,.08,accent,"Y")
    elif f=="warning_beacon":
        cyl("Beacon base",(0,-.30,0),.34,.18,steel)
        cyl("Beacon stem",(0,0,0),.09,.55,shell)
        sphere("Beacon lens",(0,.30,0),(.25,.30,.25),accent)
        torus("Lens guard",(0,.30,0),.29,.025,steel)
    elif f=="lift_component":
        box("Lift platform",(0,-.78,0),(1.55,.16,1.20),steel,.06)
        for x in (-.62,.62):
            box("Guide rail",(x,0,-.48),(.10,1.65,.10),shell)
            cyl("Guide roller",(x,.38,-.48),.12,.18,accent,"X")
        box("Hydraulic ram",(0,-.02,0),(.25,1.35,.25),accent)
    else:
        raise ValueError("Unknown family "+f)
    bpy.ops.object.select_all(action="DESELECT")
    for o in parts: o.select_set(True)
    bpy.context.view_layer.objects.active=parts[0]
    bpy.ops.object.join()
    obj=bpy.context.object
    obj.name=f"TF599_{index+1:03d}_{sector}_{family}_V{variant:02d}"
    bpy.ops.object.origin_set(type="ORIGIN_GEOMETRY",center="BOUNDS")
    bpy.ops.object.transform_apply(location=True,rotation=True,scale=True)
    obj["catalog_id"]=index+1
    obj["sector"]=sector
    obj["family"]=family
    obj["variant"]=variant
    obj["android_static_mesh"]=True
    return obj

def main():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    mats_by_sector=[]
    for i,colors in enumerate(PALETTES):
        mats_by_sector.append((
            material(f"S{i+1:02d}_Steel",colors[0],.78,.34),
            material(f"S{i+1:02d}_Enamel",colors[1],.42,.46),
            material(f"S{i+1:02d}_Signal",colors[2],.18,.28,1.1)
        ))
    manifest=[]
    for i in range(599):
        sector_index=min(i//50,11)
        sector=SECTORS[sector_index]
        family=FAMILIES[i%len(FAMILIES)]
        variant=(i*7+sector_index*11)%28
        obj=build_prop(i,sector,family,variant,mats_by_sector[sector_index])
        manifest.append({
            "id":i+1,"name":obj.name,"sector":sector,
            "family":family,"variant":variant,
            "vertices":len(obj.data.vertices),
            "triangles":sum(max(0,len(p.vertices)-2) for p in obj.data.polygons)
        })
        if (i+1)%50==0: print("MODEL_LIBRARY_PROGRESS",i+1,"/599")
    scene=bpy.context.scene
    scene["asset_library"]="TOY_FACTORY_599"
    scene["asset_count"]=len(manifest)
    scene["sector_count"]=len(SECTORS)
    blend=os.path.join(ROOT,"ToyFactory_599_Models.blend")
    glb=os.path.join(ROOT,"ToyFactory_599_Models.glb")
    manifest_path=os.path.join(ROOT,"ToyFactory_599_Manifest.json")
    with open(manifest_path,"w",encoding="utf-8") as f:
        json.dump({"asset_count":len(manifest),"sectors":SECTORS,"families":FAMILIES,"models":manifest},f,ensure_ascii=False,indent=2)
    bpy.ops.wm.save_as_mainfile(filepath=blend)
    bpy.ops.object.select_all(action="SELECT")
    bpy.context.view_layer.objects.active=bpy.context.selected_objects[0]
    bpy.ops.export_scene.gltf(filepath=glb,export_format="GLB",use_selection=True,export_apply=True)
    if len(manifest)!=599: raise RuntimeError("Expected exactly 599 models")
    print("TOY_FACTORY_599_MODELS_OK",len(manifest),blend,glb,manifest_path)

if __name__=="__main__": main()
