import bpy
import math
import os
from collections import defaultdict

# TOY FACTORY — exploration-only industrial campus.
# Static architecture and dressing only: intentionally NO puzzles, batteries,
# levers, pressure plates, objectives, enemies, or gameplay triggers.

ROOT = os.path.abspath(os.environ.get("TOY_FACTORY_EXPORT_DIR", "Exports"))
os.makedirs(ROOT, exist_ok=True)
MATS = {}
BUCKETS = defaultdict(list)

def material(name, color, metallic=0.0, roughness=0.65, emission=0.0):
    m = bpy.data.materials.new(name)
    m.diffuse_color = (*color, 1.0)
    m.use_nodes = True
    bsdf = m.node_tree.nodes.get("Principled BSDF")
    bsdf.inputs["Base Color"].default_value = (*color, 1.0)
    bsdf.inputs["Metallic"].default_value = metallic
    bsdf.inputs["Roughness"].default_value = roughness
    if emission > 0:
        bsdf.inputs["Emission Color"].default_value = (*color, 1.0)
        bsdf.inputs["Emission Strength"].default_value = emission
    MATS[name] = m
    return m

def block(name, loc, size, mat, bevel=0.0):
    bpy.ops.mesh.primitive_cube_add(size=1.0, location=loc)
    obj = bpy.context.object
    obj.name = name
    obj.dimensions = size
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    obj.data.materials.append(mat)
    if bevel > 0:
        mod = obj.modifiers.new("Small manufactured edge", "BEVEL")
        mod.width = bevel
        mod.segments = 2
        obj.modifiers.new("Weighted corner normals", "WEIGHTED_NORMAL")
    BUCKETS[mat.name].append(obj)
    return obj

def beam(name, a, b, width, mat):
    from mathutils import Vector
    va, vb = Vector(a), Vector(b)
    mid = (va + vb) * 0.5
    delta = vb - va
    obj = block(name, mid, (width, width, delta.length), mat, width * 0.06)
    obj.rotation_euler = delta.to_track_quat("Z", "Y").to_euler()
    return obj

def slab(name, x, y, w, d, z, mat):
    return block(name, (x, y, z), (w, d, 0.7), mat, 0.08)

def wall_x(name, x, y, length, height, z, mat, thickness=0.7):
    return block(name, (x, y, z + height/2), (length, thickness, height), mat, 0.04)

def wall_y(name, x, y, length, height, z, mat, thickness=0.7):
    return block(name, (x, y, z + height/2), (thickness, length, height), mat, 0.04)

def window_strip_x(prefix, x, y, length, z, glass, frame):
    block(prefix+"_Glass", (x,y,z), (length,0.10,2.2), glass)
    for i in range(9):
        xx = x - length/2 + i*length/8
        block(prefix+"_Mullion_"+str(i), (xx,y-0.08,z), (0.12,0.18,2.5), frame)

def window_strip_y(prefix, x, y, length, z, glass, frame):
    block(prefix+"_Glass", (x,y,z), (0.10,length,2.2), glass)
    for i in range(9):
        yy = y - length/2 + i*length/8
        block(prefix+"_Mullion_"+str(i), (x-0.08,yy,z), (0.18,0.12,2.5), frame)

def pillar(prefix, x, y, height, concrete, trim):
    block(prefix+"_Column",(x,y,height/2),(1.7,1.7,height),concrete,0.08)
    block(prefix+"_Base",(x,y,0.65),(2.0,2.0,0.35),trim,0.04)
    block(prefix+"_Cap",(x,y,height-0.35),(2.1,2.1,0.35),trim,0.04)

def lamp(prefix, x, y, z, housing, glow):
    block(prefix+"_Housing",(x,y,z),(2.8,0.8,0.22),housing,0.05)
    block(prefix+"_Lens",(x,y,z-0.13),(2.35,0.48,0.08),glow,0.02)

def machine_hall(prefix, cx, cy, w, d, height, mats, machine_count=4):
    floor, wall, steel, dark, trim, glass, glow = mats
    slab(prefix+"_Floor",cx,cy,w,d,0,floor)
    # Outer walls leave centered, generous openings on all four sides.
    gap = 15.0
    side_len = (w-gap)/2
    wall_x(prefix+"_NorthWingL",cx-(gap/2+side_len/2),cy+d/2,side_len,height,0,wall)
    wall_x(prefix+"_NorthWingR",cx+(gap/2+side_len/2),cy+d/2,side_len,height,0,wall)
    wall_x(prefix+"_SouthWingL",cx-(gap/2+side_len/2),cy-d/2,side_len,height,0,wall)
    wall_x(prefix+"_SouthWingR",cx+(gap/2+side_len/2),cy-d/2,side_len,height,0,wall)
    side_len_y = (d-gap)/2
    wall_y(prefix+"_WestWingA",cx-w/2,cy-(gap/2+side_len_y/2),side_len_y,height,0,wall)
    wall_y(prefix+"_WestWingB",cx-w/2,cy+(gap/2+side_len_y/2),side_len_y,height,0,wall)
    wall_y(prefix+"_EastWingA",cx+w/2,cy-(gap/2+side_len_y/2),side_len_y,height,0,wall)
    wall_y(prefix+"_EastWingB",cx+w/2,cy+(gap/2+side_len_y/2),side_len_y,height,0,wall)
    # High clerestory windows, structural grid and roof.
    for xx in (cx-w/2+4,cx+w/2-4):
        for yy in (cy-d/2+5,cy+d/2-5):
            pillar(prefix+"_Frame_"+str(xx)+"_"+str(yy),xx,yy,height,steel,trim)
    for yy in (cy-d/2+5,cy+d/2-5):
        beam(prefix+"_RoofGirder_"+str(yy),(cx-w/2+2,yy,height),(cx+w/2-2,yy,height),0.55,steel)
    block(prefix+"_Roof",(cx,cy,height+0.25),(w+1,d+1,0.55),dark,0.05)
    for xx in (cx-w/2+8,cx,cx+w/2-8):
        window_strip_x(prefix+"_Clerestory_"+str(xx),xx,cy+d/2-0.45,w/3,height-3,glass,steel)
    # Large static production equipment; kept away from door openings.
    for i in range(machine_count):
        xx = cx - (machine_count-1)*9/2 + i*9
        yy = cy + (d/2-17) if i % 2 == 0 else cy - (d/2-17)
        block(prefix+"_Machine_"+str(i),(xx,yy,1.9),(5.4,6.5,3.8),dark,0.15)
        front_y = yy - 3.33
        block(prefix+"_Machine_Fascia_"+str(i),(xx,front_y,2.1),(4.7,0.16,1.5),steel,0.04)
        block(prefix+"_Machine_Light_"+str(i),(xx,front_y-0.11,3.2),(1.5,0.08,0.18),glow,0.02)
    for xx in (cx-w/2+5,cx+w/2-5):
        lamp(prefix+"_CeilingLamp_"+str(xx),xx,cy,height-0.25,steel,glow)

def office_block(prefix, cx, cy, w, d, floors, mats):
    concrete, wall, glass, frame, trim, glow = mats
    floor_h = 4.4
    total_h = floors*floor_h
    slab(prefix+"_Foundation",cx,cy,w,d,0,concrete)
    for f in range(floors):
        z = f*floor_h
        block(prefix+"_FloorSlab_"+str(f),(cx,cy,z+0.18),(w,d,0.35),concrete,0.04)
        # Perimeter facade is segmented, leaving repeated glazing bands.
        wall_x(prefix+"_FacadeFront_"+str(f),cx,cy-d/2,w,floor_h,z,wall,0.55)
        wall_x(prefix+"_FacadeBack_"+str(f),cx,cy+d/2,w,total_h if f==floors-1 else floor_h,z,wall,0.55)
        wall_y(prefix+"_FacadeLeft_"+str(f),cx-w/2,cy,d,total_h if f==floors-1 else floor_h,z,wall,0.55)
        wall_y(prefix+"_FacadeRight_"+str(f),cx+w/2,cy,d,total_h if f==floors-1 else floor_h,z,wall,0.55)
        window_strip_x(prefix+"_FrontWindows_"+str(f),cx,cy-d/2-0.3,w-5,z+2.35,glass,frame)
        window_strip_x(prefix+"_BackWindows_"+str(f),cx,cy+d/2+0.3,w-5,z+2.35,glass,frame)
        for xx in (cx-w/2+2,cx+w/2-2):
            window_strip_y(prefix+"_SideWindows_"+str(f)+"_"+str(xx),xx,cy,d-5,z+2.35,glass,frame)
    block(prefix+"_Roof",(cx,cy,total_h+0.35),(w+2,d+2,0.6),trim,0.06)
    # Exterior loading canopy and stairs.
    block(prefix+"_Canopy",(cx,cy-d/2-5,3.2),(w*0.7,8,0.45),frame,0.06)
    for xx in (cx-w*0.32,cx+w*0.32):
        beam(prefix+"_CanopyPost_"+str(xx),(xx,cy-d/2-7,0.4),(xx,cy-d/2-7,3.1),0.32,frame)
    for i in range(6):
        block(prefix+"_EntryStep_"+str(i),(cx,cy-d/2-2.0-i*0.65,0.18+i*0.03),(w*0.32,0.7,0.35),concrete,0.03)

def connector(prefix, x1, y1, x2, y2, width, floor, rail):
    from mathutils import Vector
    dx,dy=x2-x1,y2-y1
    length=math.sqrt(dx*dx+dy*dy)
    angle=math.atan2(dy,dx)
    midx,midy=(x1+x2)/2,(y1+y2)/2
    obj=slab(prefix+"_Road",midx,midy,length,width,0,floor)
    obj.rotation_euler[2]=angle
    for side in (-1,1):
        off=width/2-0.35
        px=midx-math.sin(angle)*off*side
        py=midy+math.cos(angle)*off*side
        edge=block(prefix+"_RoadEdge_"+str(side),(px,py,0.52),(length,0.22,0.28),rail,0.03)
        edge.rotation_euler[2]=angle

def create_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    concrete=material("01 | aged concrete",(0.19,0.23,0.24),0.12,0.9)
    floor=material("02 | factory floor",(0.105,0.145,0.155),0.18,0.82)
    wall=material("03 | deep teal industrial enamel",(0.045,0.105,0.12),0.5,0.52)
    steel=material("04 | structural steel",(0.27,0.34,0.36),0.82,0.32)
    dark=material("05 | graphite machinery",(0.025,0.036,0.043),0.72,0.38)
    trim=material("06 | faded safety ochre",(0.82,0.42,0.075),0.25,0.48)
    glass=material("07 | reinforced blue glass",(0.035,0.18,0.22),0.35,0.22,0.12)
    glow=material("08 | cool fluorescent",(0.38,0.78,0.82),0.1,0.24,1.8)
    red=material("09 | warning paint",(0.52,0.075,0.045),0.2,0.55)
    grass=material("10 | neglected grounds",(0.075,0.105,0.075),0.0,1.0)
    road=material("11 | asphalt",(0.055,0.067,0.071),0.05,0.96)
    mats=(floor,wall,steel,dark,trim,glass,glow)

    # Campus footprint: approx. 520 m x 430 m, open service yards and broad links.
    slab("Campus_Base",0,0,520,430,-1.0,grass)
    # Nine distinct districts in a connected campus grid.
    machine_hall("CENTRAL_PRODUCTION_ATRIUM",0,0,112,92,22,mats,6)
    machine_hall("WEST_TOY_MANUFACTURING",-142,0,104,88,17,mats,5)
    machine_hall("EAST_QUALITY_AND_RESEARCH",142,0,104,88,17,mats,5)
    machine_hall("NORTH_POWER_AND_UTILITIES",0,132,108,86,19,mats,5)
    machine_hall("NORTH_WEST_MATERIALS",-142,132,104,86,16,mats,4)
    machine_hall("NORTH_EAST_PACKAGING",142,132,104,86,16,mats,5)
    machine_hall("SOUTH_TESTING_AND_STORAGE",0,-132,112,86,18,mats,5)
    machine_hall("SOUTH_WEST_MAINTENANCE",-142,-132,104,86,15,mats,4)
    machine_hall("SOUTH_EAST_ARCHIVES",142,-132,104,86,15,mats,3)

    # Raised covered concourses create continuous, broad, readable circulation.
    connector("Central_to_West",-57,0,-90,0,20,road,steel)
    connector("Central_to_East",57,0,90,0,20,road,steel)
    connector("Central_to_North",0,47,0,89,22,road,steel)
    connector("Central_to_South",0,-47,0,-89,22,road,steel)
    connector("West_to_NorthWest",-142,44,-142,89,18,road,steel)
    connector("East_to_NorthEast",142,44,142,89,18,road,steel)
    connector("West_to_SouthWest",-142,-44,-142,-89,18,road,steel)
    connector("East_to_SouthEast",142,-44,142,-89,18,road,steel)

    # Large administration / medical complex at the outer campus edge.
    office_block("MEDICAL_AND_ADMINISTRATION_COMPLEX",0,244,104,62,3,
                 (concrete,wall,glass,steel,trim,glow))
    office_block("VISITOR_AND_SECURITY_BUILDING",-142,244,72,52,2,
                 (concrete,wall,glass,steel,trim,glow))
    office_block("LOGISTICS_CONTROL_TOWER",142,244,58,52,4,
                 (concrete,wall,glass,steel,trim,glow))

    # Exterior loading yards, parking, roads and perimeter structures.
    slab("North_Service_Apron",0,194,360,42,0,road)
    slab("South_Logistics_Apron",0,-205,390,40,0,road)
    for i in range(10):
        x=-165+i*36
        block("North_Dock_Bay_"+str(i),(x,181,1.2),(22,9,2.4),steel,0.1)
        block("North_Dock_Roof_"+str(i),(x,181,5.4),(23,10,0.45),dark,0.05)
        block("North_Dock_Lamp_"+str(i),(x,175.8,4.4),(2.2,0.15,0.22),glow,0.02)
    for i in range(12):
        x=-198+i*36
        block("Parking_Island_"+str(i),(x,-220,0.12),(15,0.28,0.12),trim,0.01)
    # Perimeter fence with regular posts and heavy gates at the access roads.
    for x in range(-250,251,10):
        if abs(x)>22:
            block("Perimeter_North_Post_"+str(x),(x,208,2.0),(0.32,0.32,4.0),steel,0.03)
            block("Perimeter_South_Post_"+str(x),(x,-208,2.0),(0.32,0.32,4.0),steel,0.03)
    for y in range(-200,209,10):
        block("Perimeter_West_Post_"+str(y),(-250,y,2.0),(0.32,0.32,4.0),steel,0.03)
        block("Perimeter_East_Post_"+str(y),(250,y,2.0),(0.32,0.32,4.0),steel,0.03)
    for x in range(-245,246,5):
        block("Fence_North_Rail_"+str(x),(x,208,3.0),(5.0,0.12,0.12),steel)
        block("Fence_South_Rail_"+str(x),(x,-208,3.0),(5.0,0.12,0.12),steel)

    # Outdoor pipes, ventilation stacks, tanks and utility gantries.
    for i,x in enumerate((-205,-170,-105,105,170,205)):
        block("Cooling_Tower_Base_"+str(i),(x,35,4),(9,9,8),dark,0.18)
        cyl = bpy.ops.mesh.primitive_cylinder_add(vertices=32,radius=4.4,depth=13,location=(x,35,14))
        obj=bpy.context.object; obj.name="Cooling_Tower_"+str(i); obj.data.materials.append(steel); BUCKETS[steel.name].append(obj)
        block("Cooling_Tower_Rim_"+str(i),(x,35,20.5),(10,10,0.6),trim,0.08)
    for i,x in enumerate(range(-210,211,30)):
        beam("Outdoor_Pipe_Rack_"+str(i),(x,70,10),(x,185,10),0.45,steel)
        for y in range(70,186,20):
            beam("Pipe_Rack_Support_"+str(i)+"_"+str(y),(x,y,0.6),(x,y,9.7),0.25,trim)

    # Wayfinding by architecture only: color-coded district entry portals, no HUD arrows.
    district_colors=[trim,glow,red,steel]
    entrances=[(-142,44),(142,44),(0,46),(-142,-44),(142,-44),(0,-44)]
    for i,(x,y) in enumerate(entrances):
        col=district_colors[i%len(district_colors)]
        beam("District_Portal_Left_"+str(i),(x-8,y,0.5),(x-8,y,10),0.5,col)
        beam("District_Portal_Right_"+str(i),(x+8,y,0.5),(x+8,y,10),0.5,col)
        beam("District_Portal_Top_"+str(i),(x-8,y,10),(x+8,y,10),0.5,col)

    # Distant skyline silhouettes add scale without excessive geometry.
    for i in range(24):
        x=-300+(i%8)*85
        y=270+(i//8)*34
        h=18+(i*7)%28
        block("Distant_Silo_"+str(i),(x,y,h/2),(13,13,h),dark,0.12)
        cyl=bpy.ops.mesh.primitive_cylinder_add(vertices=20,radius=6.4,depth=4,location=(x,y,h+2))
        obj=bpy.context.object; obj.name="Distant_Silo_Cap_"+str(i); obj.data.materials.append(steel); BUCKETS[steel.name].append(obj)

    # Join static meshes by material to reduce draw calls and object overhead.
    bpy.ops.object.select_all(action="DESELECT")
    merged=[]
    for mat_name, objects in BUCKETS.items():
        valid=[o for o in objects if o and o.name in bpy.data.objects]
        if not valid: continue
        bpy.ops.object.select_all(action="DESELECT")
        for o in valid: o.select_set(True)
        bpy.context.view_layer.objects.active=valid[0]
        bpy.ops.object.join()
        joined=bpy.context.object
        joined.name="STATIC_WORLD_"+mat_name.replace(" ","_").replace("|","")
        merged.append(joined)

    # Overview camera and scene metadata.
    bpy.ops.object.camera_add(location=(430,-520,430))
    camera=bpy.context.object
    camera.name="Exploration_Map_Overview_Camera"
    from mathutils import Vector
    camera.rotation_euler=(Vector((0,35,0))-camera.location).to_track_quat("-Z","Y").to_euler()
    camera.data.lens=42
    bpy.context.scene.camera=camera
    world=bpy.context.scene.world
    if world: world.color=(0.035,0.045,0.05)
    scene=bpy.context.scene
    try: scene.render.engine="BLENDER_EEVEE_NEXT"
    except Exception: scene.render.engine="BLENDER_EEVEE"
    scene.render.resolution_x=1600
    scene.render.resolution_y=1000
    scene.render.resolution_percentage=100

    info=bpy.data.objects.new("MAP_INFO_EXPLORATION_ONLY",None)
    bpy.context.collection.objects.link(info)
    info["map_dimensions_m"]="520 x 430"
    info["district_count"]=12
    info["design"]="Large connected industrial campus with halls, offices, yards, towers, loading docks and exterior utility structures."
    info["gameplay_systems"]="None. Puzzles, batteries, levers, pressure plates, objectives, enemies and triggers intentionally excluded."
    info["optimization"]="Static architecture joined by material for fewer draw calls; keep dynamic gameplay actors separate."

    bpy.ops.object.select_all(action="SELECT")
    bpy.context.view_layer.objects.active=merged[0] if merged else camera
    blend_path=os.path.join(ROOT,"ToyFactory_Exploration_Map.blend")
    glb_path=os.path.join(ROOT,"ToyFactory_Exploration_Map.glb")
    bpy.ops.wm.save_as_mainfile(filepath=blend_path)
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.export_scene.gltf(filepath=glb_path,export_format="GLB",use_selection=True)
    print("TOY_FACTORY_EXPLORATION_MAP_OK", "objects",len(bpy.context.scene.objects),
          "merged_static_meshes",len(merged), "blend",blend_path, "glb",glb_path)

if __name__ == "__main__":
    create_scene()
