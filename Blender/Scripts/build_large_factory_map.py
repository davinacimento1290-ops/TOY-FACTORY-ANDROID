import bpy
import math
import os
from mathutils import Vector

# TOY FACTORY: large continuous exploration map, built procedurally in Blender.
# All gameplay landmarks have stable names for later Unreal interaction binding.

def mat(name, color, metallic=0.0, rough=0.55, emission=0.0):
    m=bpy.data.materials.new(name); m.diffuse_color=(*color,1); m.use_nodes=True
    p=m.node_tree.nodes.get("Principled BSDF")
    p.inputs["Base Color"].default_value=(*color,1)
    p.inputs["Metallic"].default_value=metallic; p.inputs["Roughness"].default_value=rough
    if emission:
        p.inputs["Emission Color"].default_value=(*color,1); p.inputs["Emission Strength"].default_value=emission
    return m

def cube(name, loc, size, material, bevel=0.08):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc); o=bpy.context.object; o.name=name
    o.dimensions=size; bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(material)
    if bevel:
        b=o.modifiers.new("Industrial edge radius","BEVEL"); b.width=bevel; b.segments=3
        o.modifiers.new("Weighted normals","WEIGHTED_NORMAL")
    return o

def cyl(name, loc, radius, depth, material, rot=(0,0,0), verts=24):
    bpy.ops.mesh.primitive_cylinder_add(vertices=verts, radius=radius, depth=depth, location=loc, rotation=rot)
    o=bpy.context.object; o.name=name; o.data.materials.append(material)
    b=o.modifiers.new("Machined edges","BEVEL"); b.width=0.035; b.segments=2
    return o

def beam(name,a,b,width,material):
    mid=(Vector(a)+Vector(b))/2; vec=Vector(b)-Vector(a)
    o=cube(name,mid,(width,width,vec.length),material,width*0.12)
    o.rotation_euler=vec.to_track_quat('Z','Y').to_euler()
    return o

def room_shell(prefix,cx,cy,w,d,h,floor,wall,trim,openings=()):
    cube(prefix+"_Floor",(cx,cy,0),(w,d,0.5),floor,0.12)
    t=0.55
    # Four perimeter walls, leaving broad 6m openings on requested sides.
    if "N" not in openings: cube(prefix+"_NorthWall",(cx,cy+d/2,h/2),(w,t,h),wall)
    else:
        cube(prefix+"_NorthWall_L",(cx-w/2+3,cy+d/2,h/2),(w/2-3,t,h),wall)
        cube(prefix+"_NorthWall_R",(cx+w/2-3,cy+d/2,h/2),(w/2-3,t,h),wall)
    if "S" not in openings: cube(prefix+"_SouthWall",(cx,cy-d/2,h/2),(w,t,h),wall)
    else:
        cube(prefix+"_SouthWall_L",(cx-w/2+3,cy-d/2,h/2),(w/2-3,t,h),wall)
        cube(prefix+"_SouthWall_R",(cx+w/2-3,cy-d/2,h/2),(w/2-3,t,h),wall)
    if "E" not in openings: cube(prefix+"_EastWall",(cx+w/2,cy,h/2),(t,d,h),wall)
    else:
        cube(prefix+"_EastWall_F",(cx+w/2,cy-d/2+3,h/2),(t,d/2-3,h),wall)
        cube(prefix+"_EastWall_B",(cx+w/2,cy+d/2-3,h/2),(t,d/2-3,h),wall)
    if "W" not in openings: cube(prefix+"_WestWall",(cx-w/2,cy,h/2),(t,d,h),wall)
    else:
        cube(prefix+"_WestWall_F",(cx-w/2,cy-d/2+3,h/2),(t,d/2-3,h),wall)
        cube(prefix+"_WestWall_B",(cx-w/2,cy+d/2-3,h/2),(t,d/2-3,h),wall)
    # Tall roof trusses and large overhead lights.
    for x in (cx-w/2+2,cx,cx+w/2-2):
        beam(prefix+"_RoofTruss",(x,cy-d/2+1,h),(x,cy+d/2-1,h),0.22,trim)

def sign(prefix,loc,text,material):
    o=cube(prefix+"_SignBoard",loc,(5.2,0.22,1.0),material,0.12)
    o["display_label"]=text
    # Text object is useful for Blender preview and can be replaced by Unreal UI.
    bpy.ops.object.text_add(location=(loc[0]-2.25,loc[1]-0.14,loc[2]-0.18))
    t=bpy.context.object; t.name=prefix+"_Readable_Label"; t.data.body=text
    t.data.size=0.48; t.data.extrude=0.006; t.data.materials.append(material)

def battery(prefix,loc,body,glow):
    cube(prefix+"_BatteryBody",loc,(0.75,0.42,1.25),body,0.12)
    cube(prefix+"_BatteryTop",(loc[0],loc[1],loc[2]+0.68),(0.42,0.28,0.12),glow,0.04)
    for z in (-0.25,0,0.25):
        cube(prefix+"_ChargeBar_"+str(z),(loc[0],loc[1]-0.22,loc[2]+z),(0.38,0.035,0.08),glow,0.02)

def power_panel(prefix,loc,metal,glow,red):
    x,y,z=loc
    cube(prefix+"_PanelCabinet",(x,y,z),(2.4,0.65,2.8),metal,0.15)
    cube(prefix+"_PanelScreen",(x,y-0.36,z+0.55),(1.45,0.08,0.62),glow,0.04)
    for i in range(3):
        cyl(prefix+"_Socket_"+str(i),(x-0.72+i*0.72,y-0.42,z-0.25),0.19,0.12,red,(math.pi/2,0,0))
    cube(prefix+"_BatteryBay",(x,y-0.44,z-1.0),(0.95,0.12,0.5),glow,0.04)
    o=bpy.data.objects[prefix+"_PanelCabinet"]; o["interaction"]="Insert carried battery, then use both GrabPack hands to route power."

def lever(prefix,loc,metal,glow):
    x,y,z=loc
    cube(prefix+"_LeverBase",(x,y,z),(0.85,0.55,0.35),metal,0.08)
    cyl(prefix+"_Pivot",(x,y,z+0.28),0.19,0.28,glow)
    beam(prefix+"_LeverHandle",(x,y,z+0.35),(x,y,z+1.25),0.14,metal)
    sphere= bpy.ops.mesh.primitive_uv_sphere_add(segments=16,ring_count=8,radius=0.22,location=(x,y,z+1.3))
    bpy.context.object.name=prefix+"_GrabHandle"; bpy.context.object.data.materials.append(glow)
    bpy.data.objects[prefix+"_LeverBase"]["interaction"]="Grab and push/pull lever to complete circuit."

def main():
    bpy.ops.object.select_all(action="SELECT"); bpy.ops.object.delete(use_global=False)
    floor=mat("Concrete | worn blue grey",(0.12,0.17,0.19),0.15,0.88)
    wall=mat("Painted steel | deep teal",(0.045,0.12,0.14),0.55,0.48)
    trim=mat("Safety yellow",(0.95,0.48,0.045),0.35,0.38)
    dark=mat("Machine graphite",(0.025,0.035,0.045),0.72,0.35)
    steel=mat("Brushed steel",(0.32,0.39,0.4),0.8,0.3)
    blue=mat("Omni blue",(0.025,0.22,0.95),0.25,0.25,1.4)
    amber=mat("Pressure amber",(1.0,0.42,0.015),0.2,0.28,1.1)
    green=mat("Power active green",(0.05,0.8,0.34),0.15,0.25,1.6)
    red=mat("Warning red",(0.85,0.035,0.025),0.15,0.3,0.8)
    cream=mat("Old enamel",(0.72,0.69,0.55),0.2,0.5)

    # Continuous campus: eight broad spaces arranged around a central production atrium.
    # Each connection is a 6m+ opening, never a narrow corridor or teleport.
    zones=[
      ("01_INTAKE_YARD",0,0,52,44,15,("N","E")),
      ("02_PRODUCTION_ATRIUM",0,62,64,52,19,("S","N","E","W")),
      ("03_TOY_ASSEMBLY",-70,62,58,48,15,("E","N")),
      ("04_QUALITY_LAB",70,62,58,48,15,("W","N")),
      ("05_POWER_STATION",0,132,58,48,16,("S","E")),
      ("06_PACKAGING_HALL",-70,132,58,48,15,("S","E")),
      ("07_TESTING_ARENA",70,132,58,48,18,("S","W")),
      ("08_FOUNDRY_DEPTHS",0,202,66,54,20,("S",)),
    ]
    for name,x,y,w,d,h,opens in zones:
        room_shell(name,x,y,w,d,h,floor,wall,trim,opens)
        sign(name,(x,y-d/2+1.0,3.3),name.replace("_"," "),trim)
        # Perimeter columns and floor safety lanes.
        for sx in (-w/2+2,w/2-2):
            for sy in (-d/2+2,d/2-2):
                cube(name+"_Column",(x+sx,y+sy,h/2),(1.1,1.1,h),dark,0.1)
                cube(name+"_ColumnStripe",(x+sx,y+sy,2.0),(1.15,1.15,0.25),trim,0.04)
        for side in (-1,1):
            cube(name+"_FloorLane",(x+side*(w/2-2.2),y,0.29),(0.16,d-4,0.035),trim,0.01)

    # Wide connector plazas, continuous floor links (no teleport nodes).
    links=[("Intake_to_Atrium",(0,22,0),(0,36,0),14,14),
           ("Atrium_to_Assembly",(-32,62,0),(-41,62,0),9,18),
           ("Atrium_to_Lab",(32,62,0),(41,62,0),9,18),
           ("Atrium_to_Power",(0,88,0),(0,108,0),20,20),
           ("Power_to_Packaging",(-29,132,0),(-41,132,0),12,18),
           ("Power_to_Testing",(29,132,0),(41,132,0),12,18),
           ("Power_to_Foundry",(0,156,0),(0,175,0),18,19)]
    for n,a,b,w,d in links:
        mid=(Vector(a)+Vector(b))/2
        cube(n+"_ContinuousWalkway",(mid.x,mid.y,0),(w,d,0.5),floor,0.08)
        for s in (-1,1):
            cube(n+"_GuardRail",(mid.x+s*(w/2-0.25),mid.y,1.0),(0.18,d,1.4),steel,0.04)

    # Intake: broad reception, conveyor machinery and first power tutorial.
    cube("Intake_Conveyor_Bed",(-12,0,1.0),(18,3.2,1.0),dark,0.12)
    for i in range(12):
        cyl("Intake_Roller_"+str(i),(-20+i*1.45,0,1.55),0.34,3.0,steel,(math.pi/2,0,0))
    battery("Tutorial_Removable_Battery",(12,-7,1.0),cream,green)
    power_panel("Tutorial_Power_Panel",(19,8,2.0),steel,green,red)
    lever("Tutorial_Main_Lever",(-18,8,0.5),steel,amber)

    # Atrium: huge central hall with catwalks, crane and assembly islands.
    for x in (-22,-11,0,11,22):
        cube("Atrium_Assembly_Island_"+str(x),(x,64,0.85),(6,12,1.2),dark,0.18)
        for j in range(3):
            cyl("Atrium_Machine_"+str(x)+"_"+str(j),(x,60+j*3,2.0),0.9,2.2,steel)
    for x in (-24,24):
        beam("Atrium_Overhead_CraneLeg_"+str(x),(x,48,13),(x,80,13),0.6,trim)
    beam("Atrium_Overhead_Crane_Bridge",(-24,64,13),(24,64,13),0.8,steel)
    cube("Atrium_Crane_Hoist",(0,64,11),(3,2,2),dark,0.2)

    # Assembly hall: toy presses and a pressure-hand plate puzzle.
    for i in range(4):
        x=-88+i*12
        cube("Assembly_Press_"+str(i),(x,62,3),(5,5,6),steel,0.2)
        cube("Assembly_Press_HazardBand_"+str(i),(x,59.3,1.4),(4.5,0.12,0.25),trim,0.03)
    cube("Pressure_Plate_A",(-83,77,0.55),(3.5,3.5,0.35),amber,0.12)
    cube("Pressure_Plate_B",(-57,77,0.55),(3.5,3.5,0.35),amber,0.12)
    cube("Dual_Hand_Pressure_Gate",(-70,39,4),(8,0.7,8),dark,0.15)
    bpy.data.objects["Dual_Hand_Pressure_Gate"]["interaction"]="Hold both pressure plates with the yellow Pressure Hand to release the gate."

    # Lab: route a live cable with blue Omni hand and insert a portable cell.
    for i in range(5):
        cube("Lab_Experiment_Bench_"+str(i),(52+i*9,66,1.0),(5.5,3,1.8),dark,0.12)
        cyl("Lab_Sample_Canister_"+str(i),(52+i*9,66,2.25),0.65,0.9,blue if i%2==0 else amber)
    battery("Lab_Cell_A",(84,78,1.0),cream,blue)
    power_panel("Lab_Routing_Panel",(92,48,2.0),steel,blue,red)
    lever("Lab_Circuit_Lever",(50,48,0.5),steel,amber)
    cube("Lab_Conductor_Route",(70,83,5),(24,0.28,0.28),blue,0.05)

    # Power station: multiple battery sockets and lever sequence.
    for i in range(3):
        battery("PowerStation_Cell_"+str(i),(-18+i*8,126,1.0),cream,green)
        power_panel("PowerStation_Rack_"+str(i),(-18+i*8,147,2.0),steel,green,red)
        lever("PowerStation_Switch_"+str(i),(-18+i*8,112,0.5),steel,amber)
    cube("PowerStation_MainBus",(0,139,8),(35,0.45,0.5),green,0.08)
    for x in (-14,-7,0,7,14):
        cyl("PowerStation_Transformer_"+str(x),(x,137,4),1.2,4,steel)

    # Packaging: maze-like machinery islands but open sightlines and broad circulation.
    for i in range(6):
        x=-92+(i%3)*20; y=120+(i//3)*22
        cube("Packaging_Palletizer_"+str(i),(x,y,2.2),(8,7,4.4),dark,0.18)
        cube("Packaging_Status_Lamp_"+str(i),(x,y,4.7),(1.0,1.0,0.5),green,0.1)
    battery("Packaging_Spare_Cell",(-88,150,1.0),cream,amber)
    power_panel("Packaging_Exit_Panel",(-52,150,2.0),steel,green,red)

    # Testing arena: wide open play space with moving-test rigs and hand targets.
    for i in range(8):
        x=48+(i%4)*14; y=118+(i//4)*25
        cube("TestArena_TargetStand_"+str(i),(x,y,2),(2.2,2.2,4),steel,0.12)
        cyl("TestArena_GrabTarget_"+str(i),(x,y,4.3),0.62,0.25,blue if i%2==0 else amber)
    cube("TestArena_CentralPlatform",(70,141,0.8),(22,16,1.2),dark,0.2)
    for x in (60,80):
        lever("TestArena_Lever_"+str(x),(x,141,1.5),steel,amber)
    cube("TestArena_FinalPressurePlate",(70,154,0.55),(5,5,0.35),amber,0.12)

    # Foundry: final power routing chamber, huge furnace props, overhead pipes.
    for x in (-22,-8,8,22):
        cube("Foundry_Furnace_"+str(x),(x,198,5),(6,8,10),dark,0.25)
        cube("Foundry_Furnace_Window_"+str(x),(x,193.8,5),(2.8,0.12,3.2),red,0.08)
        cyl("Foundry_Exhaust_"+str(x),(x,198,11),1.2,5,steel)
    for z in (14,16):
        beam("Foundry_Overhead_Pipe_"+str(z),(-28,184,z),(28,184,z),0.55,steel)
    battery("Foundry_Master_Cell",(0,218,1.0),cream,green)
    power_panel("Foundry_Master_Control",(0,180,2.0),steel,green,red)
    lever("Foundry_Final_Lever",(0,225,0.5),steel,amber)
    cube("Foundry_Exit_Door",(0,228,5),(12,0.8,10),dark,0.2)
    cube("Foundry_Exit_Door_Light",(0,227.5,8),(4,0.12,0.4),green,0.04)

    # Outdoor service yard beyond the main intake: open yard and loading docks.
    cube("Outdoor_Service_Yard",(0,-36,-0.3),(82,30,0.5),floor,0.1)
    for x in (-32,-16,0,16,32):
        cube("Yard_LoadingDock_"+str(x),(x,-43,1.0),(10,6,2),steel,0.12)
        cube("Yard_DockStripe_"+str(x),(x,-39.8,2.05),(8,0.12,0.12),trim,0.02)
    for x in (-36,36):
        cube("Yard_LightPole_"+str(x),(x,-34,8),(0.35,0.35,16),dark,0.05)
        cube("Yard_LightHead_"+str(x),(x,-34,16),(2,1,0.5),amber,0.08)

    # Environmental dressing: ceiling beams, pipes, signs, crates and work lights.
    for x in range(-100,101,20):
        for y in range(0,221,20):
            cyl("Utility_Pipe_Support_"+str(x)+"_"+str(y),(x,y,13),0.16,4,trim)
    for x,y in [(-20,15),(20,15),(-20,60),(20,60),(-90,60),(90,60),(-20,132),(20,132),(0,200)]:
        bpy.ops.object.light_add(type="AREA", location=(x,y,12))
        l=bpy.context.object; l.name="Factory_Area_Light"; l.data.energy=1700; l.data.shape="DISK"; l.data.size=8
        l.rotation_euler=(0,0,0)

    # Metadata marker: dimensions and playtime are design targets, not measured runtime.
    root=bpy.data.objects.new("MAP_INFO_TOY_FACTORY",None); bpy.context.collection.objects.link(root)
    root["design_target_playtime_minutes"]=120
    root["layout"]="Continuous connected industrial campus; broad openings and plazas; no teleport travel."
    root["zones"]="Intake Yard, Production Atrium, Toy Assembly, Quality Lab, Power Station, Packaging Hall, Testing Arena, Foundry Depths"
    root["puzzle_loop"]="Find portable cell -> carry to socket -> route cable with blue Omni Hand -> hold pressure plate with yellow Pressure Hand -> pull lever -> energize gate."

    # Camera for an overview render in Blender.
    bpy.ops.object.camera_add(location=(145,-115,150))
    cam=bpy.context.object; cam.name="Map_Overview_Camera"
    target=Vector((0,105,0)); cam.rotation_euler=(target- cam.location).to_track_quat("-Z","Y").to_euler()
    cam.data.lens=38; bpy.context.scene.camera=cam
    bpy.ops.object.light_add(type="AREA",location=(0,80,150))
    bpy.context.object.data.energy=12000; bpy.context.object.data.shape="DISK"; bpy.context.object.data.size=100
    scene=bpy.context.scene
    try: scene.render.engine="BLENDER_EEVEE_NEXT"
    except: scene.render.engine="BLENDER_EEVEE"
    scene.render.resolution_x=1600; scene.render.resolution_y=1000; scene.render.resolution_percentage=100
    scene.world.color=(0.025,0.035,0.045)
    out=os.environ.get("TOY_FACTORY_EXPORT_DIR",os.path.abspath("Exports")); os.makedirs(out,exist_ok=True)
    blend=os.path.join(out,"ToyFactory_Large_Map.blend")
    glb=os.path.join(out,"ToyFactory_Large_Map.glb")
    bpy.ops.wm.save_as_mainfile(filepath=blend)
    bpy.ops.object.select_all(action="SELECT")
    bpy.context.view_layer.objects.active=bpy.context.selected_objects[0]
    bpy.ops.export_scene.gltf(filepath=glb,export_format="GLB",use_selection=True)
    print("TOY_FACTORY_MAP_EXPORT_OK",blend,glb,"objects",len(bpy.context.scene.objects))

if __name__=="__main__": main()
