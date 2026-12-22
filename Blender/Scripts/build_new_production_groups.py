import bpy, os, json, math
from mathutils import Matrix

ROOT=os.path.abspath(os.path.join(os.path.dirname(__file__),"..",".."))
OUT=os.path.join(ROOT,"app","src","main","assets")
os.makedirs(OUT,exist_ok=True)

GROUPS=[
 ("character",12),("articulated_toy",24),("furniture",24),
 ("decoration",24),("special_machine",20),("architecture",16)
]
SECTORS=["01_MEDICAL","02_MAINTENANCE","03_TOOL_DEPOT","04_POWER","05_ASSEMBLY","06_TESTING","07_RECREATION","08_TEXTILE","09_LOGISTICS","10_UNDERGROUND_RESEARCH","11_INDUSTRIAL_CORE","12_PROTOTYPE_FACILITY"]

def clear():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)

def box(name,loc,size,bevel=0.025):
    bpy.ops.mesh.primitive_cube_add(size=1,location=loc)
    o=bpy.context.object;o.name=name;o.dimensions=size
    bpy.ops.object.transform_apply(location=False,rotation=False,scale=True)
    if bevel:
        b=o.modifiers.new("Edge finish","BEVEL");b.width=bevel;b.segments=2
        o.modifiers.new("Weighted normals","WEIGHTED_NORMAL")
    return o

def cyl(name,loc,radius,depth,axis="Z",verts=16):
    rot=(0,0,0) if axis=="Z" else ((math.pi/2,0,0) if axis=="Y" else (0,math.pi/2,0))
    bpy.ops.mesh.primitive_cylinder_add(vertices=verts,radius=radius,depth=depth,location=loc,rotation=rot)
    o=bpy.context.object;o.name=name
    b=o.modifiers.new("Machined edge","BEVEL");b.width=.012;b.segments=2
    return o

def sphere(name,loc,scale):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=12,ring_count=8,location=loc)
    o=bpy.context.object;o.name=name;o.scale=scale
    bpy.ops.object.transform_apply(location=False,rotation=False,scale=True)
    return o

def torus(name,loc,major,minor,axis="Z"):
    rot=(0,0,0) if axis=="Z" else ((math.pi/2,0,0) if axis=="Y" else (0,math.pi/2,0))
    bpy.ops.mesh.primitive_torus_add(major_radius=major,minor_radius=minor,major_segments=20,minor_segments=6,location=loc,rotation=rot)
    return bpy.context.object

def make_model(group,variant):
    parts=[];v=variant
    def B(n,p,s,b=.025): parts.append(box(n,p,s,b))
    def C(n,p,r,d,a="Z"): parts.append(cyl(n,p,r,d,a))
    def S(n,p,s): parts.append(sphere(n,p,s))
    def T(n,p,r,m,a="Z"): parts.append(torus(n,p,r,m,a))
    if group=="character":
        # Static full-body character display models; joints are distinct mesh components.
        height=1.65+(v%4)*.12
        S("Toy head",(0,height+.32,0),(.30,.34,.28))
        B("Torso",(0,height-.18,0),(.48,.72,.28))
        B("Pelvis",(0,height-.62,0),(.40,.25,.25))
        for side in (-1,1):
            B("Upper arm",(side*.34,height-.10,0),(.18,.60,.19))
            C("Shoulder joint",(side*.34,height+.16,0),.13,.16)
            B("Forearm",(side*.37,height-.50,.02),(.16,.42,.17))
            C("Elbow joint",(side*.37,height-.34,0),.10,.14)
            B("Leg",(side*.13,.47,0),(.19,.76,.22))
            C("Knee joint",(side*.13,.34,0),.105,.14)
            B("Toy shoe",(side*.13,.08,-.07),(.30,.16,.43))
        S("Eye left",(-.11,height+.36,-.25),(.045,.055,.025))
        S("Eye right",(.11,height+.36,-.25),(.045,.055,.025))
        if v%3==0: T("Neck collar",(0,height+.10,0),.22,.035)
    elif group=="articulated_toy":
        B("Toy body",(0,.65,0),(.60,.78,.34))
        S("Toy head",(0,1.22,0),(.36,.34,.32))
        for side in (-1,1):
            C("Shoulder",(side*.34,.92,0),.14,.16,"X")
            B("Upper arm",(side*.48,.76,0),(.32,.15,.16))
            C("Elbow",(side*.64,.76,0),.105,.14,"X")
            B("Lower arm",(side*.78,.62,0),(.28,.13,.14))
            C("Hip",(side*.18,.26,0),.13,.16,"X")
            B("Leg",(side*.20,.12,0),(.16,.34,.18))
            C("Knee",(side*.20,-.08,0),.10,.13,"X")
        if v%4==0: T("Windup key",(0,.68,.22),.18,.035,"Y")
        if v%4==1: B("Toy backpack",(0,.70,.27),(.34,.42,.16))
        if v%4==2: C("Toy wheel",(0,.28,.25),.22,.12,"Y")
    elif group=="furniture":
        kind=v%6
        if kind==0: # desk
            B("Desktop",(0,.78,0),(1.5,.12,.85))
            for x in (-.62,.62):
                for z in (-.32,.32): B("Desk leg",(x,.38,z),(.10,.72,.10))
            B("Drawer",(0,.58,-.28),(.65,.18,.28))
        elif kind==1: # chair
            B("Seat",(0,.55,0),(.62,.12,.62));B("Back",(0,.92,.25),(.62,.72,.12))
            C("Pedestal",(0,.25,0),.09,.50)
            for a in range(4):
                ang=a*math.pi/2;B("Chair foot",(math.cos(ang)*.27,.08,math.sin(ang)*.27),(.48,.07,.08))
        elif kind==2:
            B("Cabinet",(0,.85,0),(.9,1.7,.55))
            for y in (.35,.85,1.35): B("Cabinet door",(0,y,-.29),(.78,.42,.04))
        elif kind==3:
            B("Bench",(0,.55,0),(1.8,.14,.62))
            for x in (-.72,.72): B("Bench support",(x,.28,0),(.12,.55,.55))
        elif kind==4:
            B("Sofa base",(0,.32,0),(1.7,.36,.72));B("Sofa back",(0,.75,.28),(1.7,.65,.16))
            for x in (-.72,.72): B("Armrest",(x,.58,0),(.22,.52,.72))
        else:
            B("Shelf frame",(0,.95,0),(1.2,1.9,.18))
            for y in (.25,.75,1.25,1.75): B("Shelf board",(0,y,.20),(1.2,.08,.55))
    elif group=="decoration":
        kind=v%8
        if kind==0: B("Wall sign",(0,1.5,0),(1.3,.7,.08))
        elif kind==1: B("Floor marking",(0,.015,0),(1.8,.025,.55),.005)
        elif kind==2: B("Wall clock",(0,1.5,0),(.72,.72,.08))
        elif kind==3:
            C("Warning beacon base",(0,.15,0),.22,.18);S("Beacon lens",(0,.38,0),(.18,.24,.18))
        elif kind==4:
            B("Poster frame",(0,1.3,0),(.9,1.2,.08));B("Poster inset",(0,1.3,-.05),(.78,1.08,.025))
        elif kind==5:
            for x in (-.25,0,.25): C("Wall cable",(x,1.0,0),.035,1.8,"Y")
        elif kind==6:
            B("Wall keypad",(0,1.45,0),(.48,.62,.12))
            for y in range(3):
                for x in range(3): C("Key",(x*.12-.12,1.58-y*.12,-.08),.035,.035,"Y")
        else:
            T("Secret star frame",(0,1.35,0),.34,.045)
            S("Star center",(0,1.35,-.04),(.12,.12,.05))
    elif group=="special_machine":
        kind=v%5
        if kind==0:
            B("Elevator platform",(0,.12,0),(2.6,.24,2.3))
            for x in (-1.15,1.15):
                B("Elevator guide",(x,1.4,-.95),(.12,2.6,.12))
                B("Elevator guard",(x,1.2,.95),(.12,2.2,.12))
            B("Emergency panel",(0,1.4,-1.08),(.55,.72,.12))
        elif kind==1:
            B("Robotic base",(0,.25,0),(.8,.5,.8));C("Turntable",(0,.58,0),.42,.16)
            B("Robot lower arm",(.0,1.05,0),(.18,.85,.18))
            C("Robot elbow",(0,1.48,0),.18,.22,"X")
            B("Robot upper arm",(.38,1.55,0),(.85,.16,.16))
            C("Robot gripper",(.82,1.55,0),.14,.22,"X")
        elif kind==2:
            B("Control cabinet",(0,.9,0),(1.1,1.8,.6))
            B("Main display",(0,1.2,-.32),(.72,.46,.04))
            for x in (-.3,0,.3): C("Selector",(x,.55,-.34),.07,.08,"Y")
        elif kind==3:
            C("Industrial drum",(0,.9,0),.65,1.5)
            T("Drum rim",(0,1.5,0),.66,.06)
            B("Service hatch",(0,1.0,-.62),(.5,.45,.08))
        else:
            B("Pressure chamber",(0,1,0),(1.5,1.8,1.3))
            for x in (-.55,.55): C("Pressure piston",(x,.3,0),.13,.75)
            T("Pressure seal",(0,1,0),.65,.04)
    elif group=="architecture":
        kind=v%8
        if kind==0:
            B("Door frame",(-.55,1.5,0),(.16,3,.22));B("Door frame",(.55,1.5,0),(.16,3,.22));B("Lintel",(0,2.95,0),(1.25,.18,.22))
        elif kind==1:
            B("Catwalk deck",(0,.12,0),(3,.24,1.5))
            for x in (-1.4,1.4): B("Catwalk rail",(x,.72,0),(.10,1.2,1.5))
        elif kind==2:
            B("Stair base",(0,.15,0),(1.4,.3,2.2))
            for i in range(7): B("Stair step",(0,.3+i*.22,-.85+i*.28),(1.4,.16,.42))
        elif kind==3:
            B("Wall module",(0,1.5,0),(3,3,.22))
            B("Service recess",(0,1.5,-.14),(1.1,1.8,.05))
        elif kind==4:
            B("Ceiling beam",(0,0,0),(3,.35,.4))
            B("Suspension plate",(0,-.28,0),(.5,.25,.5))
        elif kind==5:
            B("Pipe bridge",(0,1.8,0),(3,.2,.2))
            for x in (-1,0,1): C("Bridge pipe",(x,1.35,0),.09,2.6)
        elif kind==6:
            B("Floor hatch",(0,.04,0),(1.4,.08,1.4))
            B("Hatch handle",(0,.16,-.55),(.3,.18,.08))
        else:
            B("Bulkhead",(0,1.5,0),(2.8,3,.3))
            B("Inspection window",(0,1.8,-.18),(.8,.7,.05))
    else:
        raise ValueError(group)
    bpy.ops.object.select_all(action="DESELECT")
    for o in parts:o.select_set(True)
    bpy.context.view_layer.objects.active=parts[0]
    bpy.ops.object.join()
    obj=bpy.context.object
    obj.name=f"TFNEW_{group.upper()}_{variant+1:03d}"
    bpy.ops.object.origin_set(type="ORIGIN_GEOMETRY",center="BOUNDS")
    bpy.ops.object.transform_apply(location=True,rotation=True,scale=True)
    return obj

def export_obj(obj,path):
    mesh=obj.data
    mesh.calc_loop_triangles()
    world=obj.matrix_world
    with open(path,"w",encoding="utf-8") as f:
        f.write("# TOY FACTORY production asset\n")
        for v in mesh.vertices:
            p=world @ v.co
            f.write("v %.6f %.6f %.6f\n"%(p.x,p.z,-p.y))
        for tri in mesh.loop_triangles:
            a,b,c=[i+1 for i in tri.vertices]
            f.write("f %d %d %d\n"%(a,b,c))

def main():
    clear()
    manifest=[];asset_id=0
    for group,count in GROUPS:
        for variant in range(count):
            clear()
            obj=make_model(group,variant)
            asset_id+=1
            filename=f"factory_new_{asset_id:03d}.obj"
            export_obj(obj,os.path.join(OUT,filename))
            sector=SECTORS[(asset_id-1)*12//120]
            manifest.append({"id":asset_id,"group":group,"variant":variant,"sector":sector,"file":filename,"vertices":len(obj.data.vertices),"triangles":sum(len(p.vertices)-2 for p in obj.data.polygons)})
            if asset_id%20==0: print("NEW_PRODUCTION_ASSETS",asset_id,"/120")
    with open(os.path.join(OUT,"factory_new_manifest.json"),"w",encoding="utf-8") as f:
        json.dump({"asset_count":len(manifest),"groups":[g for g,_ in GROUPS],"sectors":SECTORS,"models":manifest},f,ensure_ascii=False,indent=2)
    assert len(manifest)==120
    print("TOY_FACTORY_NEW_GROUPS_OK",len(manifest))
if __name__=="__main__": main()
