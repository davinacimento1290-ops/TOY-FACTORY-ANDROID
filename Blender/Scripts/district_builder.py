import bpy, math, os
from collections import defaultdict
MATS, BUCKETS = {}, defaultdict(list)

def mat(name, color, metal=0.0, rough=0.7, glow=0.0):
    m=bpy.data.materials.new(name); m.diffuse_color=(*color,1); m.use_nodes=True
    n=m.node_tree.nodes.get("Principled BSDF"); n.inputs["Base Color"].default_value=(*color,1)
    n.inputs["Metallic"].default_value=metal; n.inputs["Roughness"].default_value=rough
    if glow:
        key="Emission Color" if "Emission Color" in n.inputs else "Emission"
        if key in n.inputs: n.inputs[key].default_value=(*color,1)
        if "Emission Strength" in n.inputs: n.inputs["Emission Strength"].default_value=glow
    MATS[name]=m; return m

def cube(name, loc, size, material, bevel=0):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc); o=bpy.context.object
    o.name=name; o.dimensions=size; bpy.ops.object.transform_apply(location=False,rotation=False,scale=True)
    o.data.materials.append(material)
    if bevel:
        b=o.modifiers.new("Manufactured edge","BEVEL"); b.width=bevel; b.segments=2
        o.modifiers.new("Weighted normals","WEIGHTED_NORMAL")
    BUCKETS[material.name].append(o); return o

def cyl(name, loc, radius, depth, material, verts=24):
    bpy.ops.mesh.primitive_cylinder_add(vertices=verts,radius=radius,depth=depth,location=loc)
    o=bpy.context.object; o.name=name; o.data.materials.append(material); BUCKETS[material.name].append(o); return o

def beam(name,a,b,width,material):
    from mathutils import Vector
    va,vb=Vector(a),Vector(b); delta=vb-va
    o=cube(name,(va+vb)*.5,(width,width,delta.length),material,width*.04)
    o.rotation_euler=delta.to_track_quat("Z","Y").to_euler(); return o

def build_district(cfg):
    bpy.ops.object.select_all(action="SELECT"); bpy.ops.object.delete(use_global=False)
    for d in (bpy.data.meshes,bpy.data.curves,bpy.data.cameras,bpy.data.lights):
        for item in list(d):
            if item.users==0: d.remove(item)
    MATS.clear(); BUCKETS.clear()
    p=cfg["prefix"]; w=cfg.get("width",116); dep=cfg.get("depth",96); h=cfg.get("height",20)
    root=os.path.abspath(os.environ.get("TOY_FACTORY_EXPORT_DIR","Exports")); os.makedirs(root,exist_ok=True)
    concrete=mat(p+"_Concrete",(.18,.21,.22),.08,.92); floor=mat(p+"_Floor",(.07,.10,.11),.15,.88)
    wall=mat(p+"_Enamel",(.035,.085,.098),.42,.5); steel=mat(p+"_Steel",(.28,.35,.37),.82,.3)
    dark=mat(p+"_Graphite",(.018,.026,.03),.68,.42); amber=mat(p+"_Safety",(.86,.38,.055),.22,.5)
    glass=mat(p+"_Glass",(.025,.16,.19),.25,.2,.12); cyan=mat(p+"_Indicator",(.24,.75,.8),.05,.22,2)
    red=mat(p+"_Warning",(.55,.045,.035),.1,.5,.25); green=mat(p+"_Signal",(.08,.5,.19),.05,.3,.5)
    cube(p+"_Ground",(0,0,-.65),(w+28,dep+28,1.2),concrete,.12)
    cube(p+"_Floor",(0,0,0),(w,dep,.55),floor,.08)
    # Four walls have broad central openings to keep district-to-district circulation readable.
    gap=16
    for sy in (-1,1):
        for sx in (-1,1):
            x=sx*(gap/2+(w-gap)/4)
            cube(p+f"_NorthSouthWall_{sy}_{sx}",(x,sy*dep/2,h/2),((w-gap)/2,.7,h),wall,.05)
    for sx in (-1,1):
        for sy in (-1,1):
            y=sy*(gap/2+(dep-gap)/4)
            cube(p+f"_EastWestWall_{sx}_{sy}",(sx*w/2,y,h/2),(.7,(dep-gap)/2,h),wall,.05)
    for x in (-w/2+5,w/2-5):
        for y in (-dep/2+5,dep/2-5):
            cube(p+f"_Column_{x}_{y}",(x,y,h/2),(1.5,1.5,h),steel,.06)
    for y in (-dep/2+8,0,dep/2-8):
        beam(p+"_RoofTruss_"+str(y),(-w/2+3,y,h-.5),(w/2-3,y,h-.5),.42,steel)
    for y in (-dep/2+12,dep/2-12):
        cube(p+"_Catwalk_"+str(y),(0,y,h*.56),(w-18,3.2,.35),steel,.05)
        for x in range(-int(w/2-8),int(w/2-8),12):
            beam(p+"_CatwalkSupport_"+str(x)+"_"+str(y),(x,y,.5),(x,y,h*.54),.22,amber)
    for x in range(-int(w/2-8),int(w/2-8),16):
        cube(p+"_CeilingLight_"+str(x),(x,0,h-1),(4,1,.18),cyan,.04)
    for x in (-w/2+1,w/2-1):
        for y in range(-int(dep/2-12),int(dep/2-12),12):
            cube(p+"_Window_"+str(x)+"_"+str(y),(x,y,h*.67),(.12,6,3.2),glass)
    for x in (-w/2+12,w/2-12):
        cube(p+"_EntryFrame_"+str(x),(x,-dep/2+.4,5.2),(8,.8,10.4),amber,.08)
    # Main aisle stays empty; machinery is placed on both sides.
    for side in (-1,1):
        for i in range(3):
            x=side*(w*.24+i*8)
            cube(p+"_Machine_"+str(side)+"_"+str(i),(x,0,2.2),(6.2,10,4.4),dark,.12)
            cube(p+"_MachinePanel_"+str(side)+"_"+str(i),(x,-5.08,2.4),(4.8,.14,1.5),steel,.03)
            cube(p+"_StatusLamp_"+str(side)+"_"+str(i),(x,-5.18,3.25),(1.5,.08,.16),green,.02)
    kind=cfg["kind"]
    if kind=="medical":
        for i,x in enumerate((-34,-17,0,17,34)):
            cube(p+"_TreatmentBed_"+str(i),(x,-20,1),(9,16,1.2),steel,.16)
            cube(p+"_Mattress_"+str(i),(x,-20,1.72),(8.4,14.5,.35),glass,.12)
            cube(p+"_PatientMonitor_"+str(i),(x+4.8,-13,4),(1,1,4.8),dark,.08)
            cube(p+"_MonitorScreen_"+str(i),(x+4.25,-13.55,4.2),(.08,.08,2.4),cyan)
        for i,x in enumerate((-28,0,28)):
            cyl(p+"_TreatmentPod_"+str(i),(x,22,5.5),4.2,11,glass,32)
            cyl(p+"_PodRing_"+str(i),(x,22,11.2),4.45,.42,amber,32)
            cube(p+"_PodConsole_"+str(i),(x+5.2,22,2),(2,1.2,4),dark,.08)
        cube(p+"_ObservationGlass",(0,35,7),(34,.25,5),glass)
        for i,c in enumerate((red,green,cyan,amber)):
            cube(p+"_SequenceControl_"+str(i),(-6+i*4,4,1.1),(2.2,2.2,.45),c,.16)
    elif kind=="power":
        for i,x in enumerate((-36,-18,0,18,36)):
            cube(p+"_Transformer_"+str(i),(x,20,5),(9,12,10),dark,.18)
            for z in (2.2,4,5.8,7.6): cyl(p+"_Coil_"+str(i)+"_"+str(z),(x,13.5,z),2.2,.5,amber)
            cube(p+"_BreakerBank_"+str(i),(x,-14,4.5),(7,1,8),steel,.08)
            for j,c in enumerate((red,green,cyan,amber)):
                cube(p+"_BreakerLamp_"+str(i)+"_"+str(j),(x-2.2+j*1.45,-14.62,5.5),(.55,.12,.55),c,.05)
        for i in range(7): beam(p+"_CableBridge_"+str(i),(-w/2+8,-30+i*9,h-3),(w/2-8,-30+i*9,h-3),.3,amber)
        cyl(p+"_MainGenerator",(0,30,4),9,8,steel,40); cyl(p+"_GeneratorRing",(0,30,8.2),9.5,.5,cyan,40)
    elif kind=="production":
        for lane in range(3):
            y=-25+lane*25
            cube(p+"_Conveyor_"+str(lane),(0,y,1.4),(w-24,5,.6),dark,.08)
            for x in range(-int(w/2-14),int(w/2-14),5):
                cube(p+"_Roller_"+str(lane)+"_"+str(x),(x,y,1.05),(.32,5.2,.32),steel,.04)
            for x in (-w/2+18,w/2-18):
                cube(p+"_AssemblyPress_"+str(lane)+"_"+str(x),(x,y,5.2),(6,7,8),amber,.12)
        for i in range(6): cube(p+"_MoldRack_"+str(i),(-40+i*16,34,3),(8,5,6),steel,.1)
    elif kind=="research":
        for i,x in enumerate((-36,-18,0,18,36)):
            cyl(p+"_ContainmentVat_"+str(i),(x,22,6),4,12,glass,32)
            cyl(p+"_VatCollar_"+str(i),(x,22,12.2),4.3,.5,red,32)
            cube(p+"_ResearchConsole_"+str(i),(x,-12,2.5),(7,3,5),dark,.1)
            for j,c in enumerate((cyan,red,green)):
                cube(p+"_ConsoleDisplay_"+str(i)+"_"+str(j),(x-2+j*2,-13.58,3), (1.2,.1,1),c,.03)
        cube(p+"_ObservationBridge",(0,0,9),(w-22,3,.35),steel,.04)
    elif kind=="transport":
        for lane in (-1,1):
            y=lane*13
            for x in range(-int(w/2),int(w/2),4):
                cube(p+"_Sleeper_"+str(lane)+"_"+str(x),(x,y,.55),(2.2,5,.35),concrete,.03)
            for off in (-1.4,1.4): cube(p+"_Rail_"+str(lane)+"_"+str(off),(0,y+off,.85),(w,.28,.35),steel,.04)
        cube(p+"_TrainCarriage",(0,13,4.5),(36,9,7),dark,.35)
        for x in (-13,-5,3,11): cube(p+"_TrainWindow_"+str(x),(x,8.42,5.3),(5,.12,2.4),glass,.06)
        cube(p+"_Platform",(0,-13,.65),(w-12,9,.7),concrete,.08)
        for i,c in enumerate((red,green,cyan,amber,red)):
            cube(p+"_RouteSignal_"+str(i),(-36+i*18,-18,4.2),(2,.6,5),steel,.08)
            cube(p+"_RouteLamp_"+str(i),(-36+i*18,-18.4,5.4),(.9,.12,.5),c,.04)
    elif kind=="archive":
        for row,y in enumerate((-30,-15,0,15,30)):
            for i,x in enumerate((-38,-24,-10,10,24,38)):
                cube(p+"_Shelf_"+str(row)+"_"+str(i),(x,y,4.2),(7,3.2,8.4),steel,.06)
                for z in (1.5,3,4.5,6,7.5):
                    cube(p+"_ArchiveBox_"+str(row)+"_"+str(i)+"_"+str(z),(x,y-1.8,z),(5.6,.6,.9),amber,.04)
        cube(p+"_RecordsTable",(0,0,1.2),(16,8,1.2),dark,.12)
    for i in range(6):
        x=-w/2+12+i*(w-24)/5
        cube(p+"_ServicePipe_"+str(i),(x,dep/2-5,h*.72),(.5,.5,w*.55),steel,.04)
    for x in (-w/2+7,w/2-7):
        for y in (-dep/2+7,dep/2-7): cyl(p+"_Bollard_"+str(x)+"_"+str(y),(x,y,.85),.32,1.7,amber,12)
    merged=[]
    for mn,objs in list(BUCKETS.items()):
        valid=[o for o in objs if o and o.name in bpy.data.objects]
        if not valid: continue
        bpy.ops.object.select_all(action="DESELECT")
        for o in valid: o.select_set(True)
        bpy.context.view_layer.objects.active=valid[0]; bpy.ops.object.join()
        o=bpy.context.object; o.name="STATIC_"+p+"_"+str(len(merged)); merged.append(o)
    from mathutils import Vector
    bpy.ops.object.camera_add(location=(w*.82,-dep*1.05,h*1.45)); cam=bpy.context.object
    cam.name=p+"_InspectionCamera"; cam.rotation_euler=(Vector((0,0,h*.35))-cam.location).to_track_quat("-Z","Y").to_euler()
    bpy.context.scene.camera=cam; cam.data.lens=42
    info=bpy.data.objects.new("DISTRICT_METADATA_"+p,None); bpy.context.collection.objects.link(info)
    info["district_name"]=cfg["name"]; info["district_kind"]=kind
    info["dimensions_m"]=f"{w} x {dep} x {h}"
    info["runtime_note"]="Static environment only. Java must implement collision, interaction, puzzle logic, AI, doors and saves."
    try: bpy.context.scene.render.engine="BLENDER_EEVEE_NEXT"
    except Exception: bpy.context.scene.render.engine="BLENDER_EEVEE"
    bpy.context.scene.render.resolution_x=1280; bpy.context.scene.render.resolution_y=800
    blend=os.path.join(root,cfg["file"]+".blend"); glb=os.path.join(root,cfg["file"]+".glb")
    bpy.ops.wm.save_as_mainfile(filepath=blend)
    bpy.ops.object.select_all(action="SELECT"); bpy.ops.export_scene.gltf(filepath=glb,export_format="GLB",use_selection=True)
    print("DISTRICT_BUILD_OK",cfg["name"],"static_meshes",len(merged),"blend",blend,"glb",glb)
