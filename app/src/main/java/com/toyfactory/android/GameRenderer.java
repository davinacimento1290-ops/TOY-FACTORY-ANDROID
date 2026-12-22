package com.toyfactory.android;
import android.content.Context;import android.opengl.GLES30;import android.opengl.GLSurfaceView;import android.opengl.Matrix;import android.os.SystemClock;import java.nio.ByteBuffer;import java.nio.ByteOrder;import java.nio.FloatBuffer;import javax.microedition.khronos.egl.EGLConfig;import javax.microedition.khronos.opengles.GL10;
public final class GameRenderer implements GLSurfaceView.Renderer{
 private static final String VS="#version 300 es\nin vec3 aPosition;in vec3 aNormal;uniform mat4 uMvp;uniform mat4 uModel;out vec3 vNormal;void main(){gl_Position=uMvp*vec4(aPosition,1.0);vNormal=mat3(uModel)*aNormal;}";
 private static final String FS="#version 300 es\nprecision mediump float;in vec3 vNormal;uniform vec4 uColor;out vec4 fragColor;void main(){float l=.48+.52*max(dot(normalize(vNormal),normalize(vec3(-.35,.85,.4))),0.0);fragColor=vec4(uColor.rgb*l,uColor.a);}";
 private final float[] proj=new float[16],view=new float[16],vp=new float[16],model=new float[16],mvp=new float[16];private final FloatBuffer vb;private final PuzzleEngine puzzles;private final FactoryStory story=new FactoryStory();private final Context appContext;private ObjMesh machineAsset,fanAsset;private AnimatedObjCharacter prototypeCharacter;private final ObjMesh[] factoryProps=new ObjMesh[80];private final ObjMesh[] productionProps=new ObjMesh[120];private final ObjMesh[] sectorArchitecture=new ObjMesh[12];
 private int program,pos,norm,mvpLoc,modelLoc,colorLoc;private volatile float mx,my,yaw,pitch;private float cx=0,cy=1.62f,cz=3.3f;private long started,eventUntil,cableUntil,objectiveUntil;private volatile String event="",objectiveEvent="";private String observedObjective="",transientObjective="";private long transientObjectiveUntil;private int objectiveStage=-1;private int equippedTool=4;private boolean whiteStarEnabled;private boolean purpleStarEnabled;private float cableX,cableY,cableZ;private boolean cableVisible;private final float[][] completedCircuit=new float[5][3];private int completedCircuitCount;
 public GameRenderer(Context c){appContext=c.getApplicationContext();puzzles=new PuzzleEngine(c);vb=ByteBuffer.allocateDirect(CUBE.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();vb.put(CUBE).position(0);}
 @Override public void onSurfaceCreated(GL10 g,EGLConfig c){program=makeProgram(VS,FS);try{machineAsset=ObjMesh.load(appContext.getAssets(),"factory_machine.obj");fanAsset=ObjMesh.load(appContext.getAssets(),"factory_fan.obj");}catch(Exception assetError){machineAsset=null;fanAsset=null;event="ASSET BLENDER INDISPONÍVEL: "+assetError.getMessage();eventUntil=SystemClock.elapsedRealtime()+5000;}for(int i=0;i<factoryProps.length;i++){try{factoryProps[i]=ObjMesh.load(appContext.getAssets(),String.format(java.util.Locale.US,"factory_prop_%03d.obj",i+1));}catch(Exception missingAsset){factoryProps[i]=null;}}for(int i=0;i<productionProps.length;i++){try{productionProps[i]=ObjMesh.load(appContext.getAssets(),String.format(java.util.Locale.US,"factory_new_%03d.obj",i+1));}catch(Exception missingAsset){productionProps[i]=null;}}for(int i=0;i<sectorArchitecture.length;i++){try{sectorArchitecture[i]=ObjMesh.load(appContext.getAssets(),String.format(java.util.Locale.US,"sector_arch_%02d.obj",i));}catch(Exception missingAsset){sectorArchitecture[i]=null;event="ARQUITETURA BLENDER DO SETOR "+(i+1)+" INDISPONÍVEL";eventUntil=SystemClock.elapsedRealtime()+5000;}}try{prototypeCharacter=AnimatedObjCharacter.load(appContext.getAssets(),"prototype","prototype_character.json");}catch(Exception characterError){prototypeCharacter=null;event="PERSONAGEM 3D DO PROTÓTIPO INDISPONÍVEL: "+characterError.getMessage();eventUntil=SystemClock.elapsedRealtime()+7000;}pos=GLES30.glGetAttribLocation(program,"aPosition");norm=GLES30.glGetAttribLocation(program,"aNormal");mvpLoc=GLES30.glGetUniformLocation(program,"uMvp");modelLoc=GLES30.glGetUniformLocation(program,"uModel");colorLoc=GLES30.glGetUniformLocation(program,"uColor");GLES30.glEnable(GLES30.GL_DEPTH_TEST);GLES30.glClearColor(.018f,.026f,.035f,1);started=SystemClock.elapsedRealtime();}
 @Override public void onSurfaceChanged(GL10 g,int w,int h){GLES30.glViewport(0,0,Math.max(1,w),Math.max(1,h));Matrix.perspectiveM(proj,0,68f,(float)Math.max(1,w)/Math.max(1,h),.08f,180);}
 @Override public void onDrawFrame(GL10 g){update();GLES30.glClearColor((story.isBlackout()||story.isTitleCard())?0f:.018f,(story.isBlackout()||story.isTitleCard())?0f:.026f,(story.isBlackout()||story.isTitleCard())?0f:.035f,1f);GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT|GLES30.GL_DEPTH_BUFFER_BIT);float cameraYaw=story.getCameraYaw(yaw),cameraPitch=story.getCameraPitch(pitch);float lx=cx+(float)Math.sin(cameraYaw)*(float)Math.cos(cameraPitch),ly=cy+(float)Math.sin(cameraPitch),lz=cz-(float)Math.cos(cameraYaw)*(float)Math.cos(cameraPitch);float shakeX=story.getElevatorShakeX(),shakeY=story.getElevatorShakeY();Matrix.setLookAtM(view,0,cx+shakeX,cy+shakeY,cz,lx+shakeX,ly+shakeY,lz,0,1,0);Matrix.multiplyMM(vp,0,proj,0,view,0);GLES30.glUseProgram(program);
 cube(0,-.16f,-.7f,8.2f,.28f,10.5f,.18f,.22f,.24f,1);cube(0,4.05f,-.7f,8.2f,.18f,10.5f,.12f,.15f,.17f,1);cube(-4.05f,2,-.7f,.18f,4.1f,10.5f,.22f,.28f,.29f,1);cube(4.05f,2,-.7f,.18f,4.1f,10.5f,.20f,.25f,.27f,1);cube(0,2,-5.95f,8.2f,4.1f,.18f,.16f,.21f,.23f,1);cube(0,-.16f,18f,8.2f,.28f,30f,.14f,.18f,.20f,1);cube(0,4.05f,18f,8.2f,.18f,30f,.09f,.12f,.14f,1);cube(-4.05f,2,18f,.18f,4.1f,30f,.18f,.23f,.25f,1);cube(4.05f,2,18f,.18f,4.1f,30f,.18f,.23f,.25f,1);
 cube(-1.7f,3.91f,-1,1.45f,.035f,.62f,.62f,.78f,.78f,1);cube(1.5f,3.91f,-3.5f,1.45f,.035f,.62f,.50f,.72f,.76f,1);cube(-1.35f,.62f,-1.45f,2.2f,.22f,3,.42f,.47f,.49f,1);cube(-1.35f,.82f,-1.55f,1.95f,.16f,2.45f,.68f,.73f,.72f,1);cube(-1.35f,1.04f,-2.25f,1.9f,.18f,.62f,.78f,.81f,.78f,1);cube(2.65f,.82f,-2.2f,1,1.55f,1,.28f,.34f,.35f,1);cube(2.65f,1.63f,-2.2f,1.08f,.08f,1.08f,.48f,.58f,.58f,1);
 cube(0,2.55f,-5.78f,2.25f,1.38f,.12f,.035f,.045f,.052f,1);cube(0,2.56f,-5.70f,2.02f,1.15f,.025f,.035f,.20f,.25f,1);cube(0,1.78f,-5.72f,.45f,.08f,.20f,.25f,.30f,.31f,1);if(story.isDoctorVisible())drawDoctorTransmission();else if(story.isDoctorSignalLost())drawDoctorSignalLoss();
 if(!puzzles.isSolved()&&!story.isChaseStarted())cube(3.28f,1.55f,-5.78f,1.1f,3,.10f,.12f,.17f,.18f,1);else{cube(3.28f,1.55f,-5.78f,.12f,3,.10f,.12f,.17f,.18f,1);cube(2.62f,1.55f,-5.69f,.18f,.55f,.16f,.10f,.72f,.38f,1);}
 cube(2.62f,1.55f,-5.69f,.18f,.55f,.16f,puzzles.isSolved()?.10f:.38f,.16f,.12f,1);cube(-3.45f,1.15f,-3,.24f,2,.25f,.28f,.33f,.34f,1);cube(-3.45f,2.25f,-3,.32f,.08f,.34f,.55f,.62f,.62f,1);
 // Physical machinery props for the first factory control room.
 cube(-3.35f,.75f,-4.25f,.62f,1.45f,.62f,.20f,.27f,.29f,1);
 cube(-3.35f,1.52f,-4.25f,.48f,.12f,.48f,.83f,.64f,.12f,1);
 cube(-2.48f,.55f,-4.15f,.42f,.95f,.42f,.28f,.32f,.34f,1);
 cube(-2.48f,1.08f,-4.15f,.30f,.12f,.30f,.18f,.72f,.82f,1);
 cube(-1.55f,.32f,-4.15f,.54f,.58f,.48f,.42f,.35f,.20f,1);
 cube(-1.55f,.64f,-4.15f,.36f,.10f,.34f,.82f,.68f,.18f,1);
 // Conductor posts and overhead bus.
 cube(-3.55f,1.35f,-2.15f,.12f,2.7f,.12f,.70f,.75f,.73f,1);
 cube(-2.75f,1.35f,-2.15f,.12f,2.7f,.12f,.70f,.75f,.73f,1);
 cube(-1.95f,1.35f,-2.15f,.12f,2.7f,.12f,.70f,.75f,.73f,1);
 cube(-2.75f,2.72f,-2.15f,1.72f,.10f,.12f,.82f,.60f,.15f,1);
 // Pressure tank, valve wheel and pneumatic pipework.
 cube(3.15f,.95f,-3.85f,.72f,1.75f,.72f,.30f,.35f,.37f,1);
 cube(3.15f,1.88f,-3.85f,.48f,.12f,.48f,.78f,.43f,.12f,1);
 cube(2.68f,1.25f,-3.85f,.20f,.20f,.20f,.80f,.72f,.35f,1);
 cube(2.28f,1.25f,-3.85f,.60f,.08f,.08f,.55f,.60f,.62f,1);
 // Four industrial levers.
 for(int lever=0;lever<4;lever++){float leverX=-.95f+lever*.62f;cube(leverX,.78f,-3.15f,.22f,.10f,.24f,.25f,.30f,.32f,1);cube(leverX,1.08f,-3.15f,.07f,.55f,.07f,.72f,.55f,.18f,1);cube(leverX,1.37f,-3.15f,.22f,.12f,.22f,.88f,.70f,.25f,1);}
 // Valve manifold and gear housing.
 cube(.85f,.78f,-4.45f,1.30f,.62f,.55f,.23f,.28f,.30f,1);
 for(int valve=0;valve<4;valve++){float vx=.38f+valve*.31f;cube(vx,1.22f,-4.45f,.08f,.42f,.08f,.75f,.42f,.16f,1);cube(vx,1.44f,-4.45f,.28f,.08f,.08f,.82f,.66f,.22f,1);}
 cube(1.95f,.68f,-4.55f,.72f,.88f,.62f,.27f,.31f,.32f,1);
 cube(1.95f,1.18f,-4.55f,.58f,.10f,.48f,.72f,.50f,.18f,1);

 // Distinct interactive gear teeth and conveyor diverter housings.
 for(int gear=0;gear<3;gear++){float gx=1.65f+gear*.30f;cube(gx,1.18f,-4.55f,.22f,.22f,.22f,.68f,.58f,.24f,1);}
 for(int diverter=0;diverter<4;diverter++){float dx=-1.35f+diverter*.62f;cube(dx,.88f,-1.55f,.32f,.22f,.36f,.30f,.38f,.38f,1);cube(dx,1.05f,-1.55f,.08f,.32f,.08f,.75f,.58f,.18f,1);}
 if(puzzles.isActive()&&puzzles.getStage()==0){for(int n=0;n<3;n++)cube(-3.55f+n*.8f,1.35f,-2.15f,.22f,.22f,.22f,.12f,.78f,.88f,1);}
 if(puzzles.isActive()&&puzzles.getStage()==1&&!puzzles.isSolved())cube(-3.35f,1.72f,-4.25f,.22f,.22f,.22f,.92f,.70f,.12f,1);
 float hx=cx+(float)Math.sin(yaw)*.42f+(float)Math.cos(yaw)*.30f,hy=cy-.28f,hz=cz-(float)Math.cos(yaw)*.42f+(float)Math.sin(yaw)*.30f;
 if(!story.isCutsceneActive()&&story.hasFirstGrabPack()&&!story.isGrabPackDisabled()){float[] handColor=toolColor();cube(hx,hy,hz,.30f,.19f,.34f,handColor[0],handColor[1],handColor[2],1);cube(hx,hy-.08f,hz-.17f,.22f,.10f,.13f,.18f,.20f,.22f,1);if(puzzles.isBatteryHeld())cube(hx,hy+.18f,hz-.05f,.13f,.28f,.13f,.82f,.76f,.30f,1);if(whiteStarEnabled){cube(hx,hy+.28f,hz-.12f,.12f,.42f,.07f,.96f,.92f,.70f,1);cube(hx,hy+.28f,hz-.12f,.42f,.12f,.07f,.96f,.92f,.70f,1);}if(purpleStarEnabled){cube(hx,hy+.28f,hz-.12f,.12f,.42f,.07f,.62f,.20f,.96f,1);cube(hx,hy+.28f,hz-.12f,.42f,.12f,.07f,.62f,.20f,.96f,1);}}
 if(puzzles.isActive()&&puzzles.getStage()==2){cube(3.15f,2.15f,-3.85f,.82f,.26f,.10f,.10f,.14f,.15f,1);float fill=puzzles.getPressurePercent()/100f;cube(2.80f+fill*.70f,2.15f,-3.77f,.08f,.18f,.06f,.94f,.68f,.16f,1);}
 if(puzzles.isActive()&&puzzles.getStage()==0){float px=hx,py=hy,pz=hz;for(int n=0;n<completedCircuitCount;n++){drawCable(px,py,pz,completedCircuit[n][0],completedCircuit[n][1],completedCircuit[n][2]);px=completedCircuit[n][0];py=completedCircuit[n][1];pz=completedCircuit[n][2];}}
 if(cableVisible&&SystemClock.elapsedRealtime()<cableUntil)drawCable(hx,hy,hz,cableX,cableY,cableZ);
 if(puzzles.isSolved()||story.isChaseStarted()){cube(3.25f,0,-10.4f,2.4f,.25f,9,.10f,.13f,.15f,1);cube(2.05f,2,-10.4f,.18f,4,9,.12f,.16f,.18f,1);cube(4.45f,2,-10.4f,.18f,4,9,.12f,.16f,.18f,1);cube(3.25f,4,-10.4f,2.4f,.18f,9,.07f,.09f,.11f,1);cube(3.25f,3.9f,-9.4f,1.4f,.04f,.4f,.15f,.65f,.7f,1);FactoryWorld.draw(this,SystemClock.elapsedRealtime(),cz);drawStorySet(SystemClock.elapsedRealtime());}if(story.isPrototypeRevealVisible())drawPrototype(story.getRevealPrototypeX(cx),story.getRevealPrototypeZ(cz),SystemClock.elapsedRealtime(),"reveal");else if(story.isPrototypeVisible())drawPrototype(cx,story.getPrototypeZ(cz),SystemClock.elapsedRealtime(),"chase");if(story.isHuggyVisible())drawHuggy(cx,story.getHuggyZ(cz),SystemClock.elapsedRealtime());
 }
 private void drawDoctorSignalLoss(){
  long now=SystemClock.elapsedRealtime();float flicker=((now/95L)%2L==0L)?.055f:.012f;
  cube(0,2.56f,-5.665f,2.02f,1.15f,.025f,.008f,.012f,.018f,1);
  for(int i=0;i<5;i++){float y=2.10f+i*.19f+(float)Math.sin(now*.013f+i*2f)*.035f;cube(0,y,-5.638f,1.92f,.018f,.018f,flicker,.055f,.065f,1);}
  cube(-.66f,2.55f,-5.635f,.22f,.035f,.018f,.18f,.025f,.035f,1);
 }
 private void drawDoctorTransmission(){
  cube(0,2.52f,-5.665f,.72f,.64f,.055f,.68f,.70f,.66f,1);
  cube(0,2.84f,-5.655f,.42f,.42f,.06f,.64f,.62f,.54f,1);
  cube(-.08f,2.87f,-5.615f,.12f,.08f,.04f,.08f,.10f,.12f,1);
  cube(.12f,2.87f,-5.615f,.12f,.08f,.04f,.08f,.10f,.12f,1);
  cube(0,2.22f,-5.64f,1.12f,.34f,.08f,.76f,.78f,.72f,1);
  cube(-.48f,2.18f,-5.60f,.16f,.55f,.08f,.55f,.58f,.56f,1);
  cube(.48f,2.18f,-5.60f,.16f,.55f,.08f,.55f,.58f,.56f,1);
 }
 private void drawPrototype(float x,float z,long now,String animation){if(prototypeCharacter==null)return;prototypeCharacter.draw(vp,pos,norm,mvpLoc,modelLoc,colorLoc,x,0f,z,now,animation);}
 private void drawGiblet(long now){
  float t=now*.001f;float bob=(float)Math.sin(t*3.2f)*.06f;
  float x=0f,z=-544f;
  cube(x,.92f+bob,z,.92f,1.25f,.66f,.52f,.34f,.12f,1);
  cube(x,1.92f+bob,z-.02f,.82f,.78f,.72f,.72f,.52f,.22f,1);
  cube(x-.23f,2.00f+bob,z-.38f,.12f,.14f,.06f,.10f,.72f,.78f,1);
  cube(x+.23f,2.00f+bob,z-.38f,.12f,.14f,.06f,.10f,.72f,.78f,1);
  cubeRotated(x-.65f,1.05f+bob,z,.20f,.90f,.24f,(float)Math.sin(t*2f)*8f,.58f,.38f,.15f,1);
  cubeRotated(x+.65f,1.05f+bob,z,.20f,.90f,.24f,-(float)Math.sin(t*2f)*8f,.58f,.38f,.15f,1);
  cube(x-.25f,.18f+bob,z,.28f,.42f,.34f,.30f,.22f,.12f,1);
  cube(x+.25f,.18f+bob,z,.28f,.42f,.34f,.30f,.22f,.12f,1);
 }
 private void drawHuggy(float x,float z,long now){float t=now*.001f,swing=(float)Math.sin(t*9f)*.34f;cube(x,1.72f,z,.92f,1.85f,.62f,.08f,.25f,.68f,1);cube(x,2.88f,z-.04f,.88f,.78f,.74f,.10f,.34f,.78f,1);cube(x-.20f,2.95f,z-.43f,.12f,.14f,.06f,.96f,.18f,.18f,1);cube(x+.20f,2.95f,z-.43f,.12f,.14f,.06f,.96f,.18f,.18f,1);cubeRotated(x-.65f,1.65f,z,.22f,1.42f,.24f,swing*20f,.07f,.22f,.62f,1);cubeRotated(x+.65f,1.65f,z,.22f,1.42f,.24f,-swing*20f,.07f,.22f,.62f,1);cubeRotated(x-.28f,.52f,z,.28f,1.12f,.30f,-swing*14f,.06f,.18f,.55f,1);cubeRotated(x+.28f,.52f,z,.28f,1.12f,.30f,swing*14f,.06f,.18f,.55f,1);}
 private void drawStorySet(long now){
  cube(0,-.24f,-552f,32f,.42f,34f,.20f,.22f,.22f,1);cube(0,6.8f,-552f,32f,.32f,34f,.11f,.14f,.16f,1);cube(-15.7f,3.3f,-552f,.45f,6.6f,34f,.25f,.29f,.29f,1);cube(15.7f,3.3f,-552f,.45f,6.6f,34f,.25f,.29f,.29f,1);
  for(int bay=0;bay<5;bay++){float z=-538f-bay*6.5f;cube(-11.5f,3.2f,z,.22f,6.2f,.22f,.34f,.39f,.38f,1);cube(11.5f,3.2f,z,.22f,6.2f,.22f,.34f,.39f,.38f,1);cube(0,6.25f,z,29f,.22f,.25f,.33f,.37f,.36f,1);cube(-7.5f,1.25f,z,4.2f,2.5f,1.1f,.28f,.34f,.35f,1);cube(7.5f,1.25f,z,4.2f,2.5f,1.1f,.28f,.34f,.35f,1);}
  // School furniture and wall dressing use the separately generated Blender asset families.
  drawProductionAsset(36,-8.0f,.02f,-543f,.82f,0f);
  drawProductionAsset(37,-5.9f,.02f,-543f,.82f,0f);
  drawProductionAsset(38,8.0f,.02f,-543f,.88f,0f);
  drawProductionAsset(39,-8.0f,.02f,-550f,.82f,0f);
  drawProductionAsset(40,7.0f,.02f,-550f,.72f,0f);
  drawProductionAsset(41,8.0f,.02f,-562f,.82f,0f);
  drawProductionAsset(60,0f,2.5f,-537.7f,.90f,0f);
  drawProductionAsset(62,-12.7f,1.6f,-550f,.72f,0f);
  drawProductionAsset(64,12.7f,1.4f,-558f,.80f,0f);
  drawProductionAsset(65,-12.7f,1.0f,-560f,.85f,0f);
  if(!story.hasFirstGrabPack()){cube(0,1.7f,-557f,1.7f,2.4f,.38f,.16f,.22f,.24f,1);cube(0,2.85f,-556.75f,1.25f,.22f,.12f,.88f,.72f,.20f,1);cube(-.36f,1.85f,-556.70f,.28f,.85f,.18f,.10f,.34f,.88f,1);cube(.36f,1.85f,-556.70f,.28f,.85f,.18f,.90f,.74f,.18f,1);}
  cube(-3.0f,2f,-592f,.28f,4f,.32f,.16f,.19f,.21f,1);cube(3.0f,2f,-592f,.28f,4f,.32f,.16f,.19f,.21f,1);cube(0,3.92f,-592f,6.2f,.16f,.32f,.16f,.19f,.21f,1);if(!story.isFirstPanelOpen())cube(0,2f,-592f,5.7f,3.7f,.22f,.22f,.27f,.29f,1);cube(0,1.8f,-591.78f,1.2f,1.2f,.08f,.08f,.11f,.13f,1);cube(0,1.8f,-591.70f,.68f,.68f,.05f,.90f,.70f,.12f,1);
  cube(0,-.10f,-642f,5.8f,.22f,6f,.15f,.19f,.21f,1);cube(0,4.35f,-642f,5.8f,.20f,6f,.12f,.16f,.18f,1);cube(-2.8f,2.1f,-642f,.20f,4.2f,6f,.15f,.19f,.21f,1);cube(2.8f,2.1f,-642f,.20f,4.2f,6f,.15f,.19f,.21f,1);cube(0,2.1f,-645f,5.8f,4.2f,.20f,.15f,.19f,.21f,1);cube(0,1.8f,-644.85f,1.2f,1.2f,.08f,.08f,.11f,.13f,1);cube(0,1.8f,-644.78f,.68f,.68f,.05f,.90f,.70f,.12f,1);
  if(story.isElevatorDamaged()){cube(-2.7f,3.5f,-642f,.18f,1.5f,.18f,.55f,.22f,.12f,1);cube(2.7f,2.8f,-642f,.18f,2.2f,.18f,.55f,.22f,.12f,1);}
  // A separate recovery chamber follows the elevator blackout; the second pack is a real pickup.
  cube(0,-.18f,-716f,28f,.34f,42f,.12f,.15f,.17f,1);cube(0,6.4f,-716f,28f,.25f,42f,.08f,.10f,.12f,1);
  cube(-13.8f,3.1f,-716f,.25f,6.2f,42f,.17f,.22f,.24f,1);cube(13.8f,3.1f,-716f,.25f,6.2f,42f,.17f,.22f,.24f,1);
  cube(0,3.1f,-695f,28f,6.2f,.25f,.17f,.22f,.24f,1);cube(-9f,3.1f,-737f,10f,6.2f,.25f,.17f,.22f,.24f,1);cube(9f,3.1f,-737f,10f,6.2f,.25f,.17f,.22f,.24f,1);
  if(!story.hasSecondGrabPack()){
   cube(0,1.25f,-727f,2.2f,1.9f,1.1f,.16f,.21f,.23f,1);
   cube(0,2.25f,-727f,1.5f,.18f,.8f,.86f,.70f,.18f,1);
   cube(-.38f,1.62f,-726.55f,.28f,.72f,.18f,.12f,.38f,.88f,1);
   cube(.38f,1.62f,-726.55f,.28f,.72f,.18f,.90f,.76f,.18f,1);
  }
  if(story.isPanelUnlocking()){float pulse=.5f+.5f*(float)Math.sin(now*.018f);cube(0,2.65f,-591.62f,.44f,.12f,.04f,.92f,.68f,.14f,1);cube(0,1.0f,-591.62f,.24f,.12f,.04f,.2f+.6f*pulse,.72f,.26f,1);}
 }
 private void update(){puzzles.update();boolean cinematic=story.isCutsceneActive();boolean worldOpen=puzzles.isSolved()||story.isChaseStarted();float s=3.5f/60,dx=cinematic?0:((float)Math.sin(yaw)*my+(float)Math.cos(yaw)*mx)*s,dz=cinematic?0:(-(float)Math.cos(yaw)*my+(float)Math.sin(yaw)*mx)*s;float nx=clamp(cx+dx,worldOpen?-36f:-3.55f,worldOpen?36f:3.55f);float nz=clamp(cz+dz,-(worldOpen?1040f:5.25f),4.35f);boolean walkX=!worldOpen||FactoryWorld.isWalkable(nx,cz);boolean walkZ=(!worldOpen||FactoryWorld.isWalkable(cx,nz))&&story.canEnterGibletZone(nz);if(nz<-535f&&nz>-570f&&Math.abs(nx)>15.3f)walkX=false;if(story.isInRecoveryWing()){if(nz>-695f)walkZ=false;if(nz<-695f&&nz>-737f&&Math.abs(nx)>13.2f)walkX=false;if(nz<-737f&&Math.abs(nx)>3.5f)walkZ=false;}if(walkX)cx=nx;if(walkZ)cz=nz;cy=1.62f+FactoryWorld.floorHeight(cx,cz);pitch=clamp(pitch,-.72f,.72f);story.update(dx,dz,cz,true);if(story.consumeWakeRelocation()){cx=0f;cy=1.62f;cz=-700f;yaw=0f;pitch=0f;objectiveStage=-1;}if(worldOpen){int zone=cz>-20f?0:cz>-31f?1:cz>-56f?2:cz>-80f?3:Math.min(15,4+(int)((-cz-80f)/80f));if(zone>objectiveStage){objectiveStage=zone;String[] goals={"SIGA PELO CORREDOR DE SERVIÇO","ENTRE NO SETOR DE PRODUÇÃO","INVESTIGUE AS LINHAS DE MONTAGEM","EXPLORE A ÁREA DE PRODUÇÃO","EXPLORE O DEPÓSITO INDUSTRIAL E A OFICINA DO GRABPACK","RESTABELEÇA A ENERGIA DA SUBESTAÇÃO","ATRAVESSE A FABRICAÇÃO E MONTAGEM","INVESTIGUE O LABORATÓRIO DE TESTES","EXPLORE A RECREAÇÃO E OS BRINQUEDOS","ATRAVESSE O COMPLEXO ESCOLAR","SIGA PELO COMPLEXO TÊXTIL","ALCANCE A LOGÍSTICA E TRANSPORTE","INVESTIGUE A PESQUISA SUBTERRÂNEA","EXPLORE O ARQUIVO MÉDICO","SIGA PARA O NÚCLEO INDUSTRIAL","ALCANCE A INSTALAÇÃO DO PROTÓTIPO"};objectiveEvent=goals[Math.min(zone,goals.length-1)];objectiveUntil=SystemClock.elapsedRealtime()+5200;}}}
 public void startStory(){story.reset();started=SystemClock.elapsedRealtime();objectiveStage=-1;objectiveEvent="";objectiveUntil=0L;event="";eventUntil=0L;}
 public void setMovement(float x,float y){if(story.isCutsceneActive()){mx=0;my=0;return;}mx=x;my=y;}public void addLook(float x,float y){if(story.isCutsceneActive())return;yaw+=x;pitch=clamp(pitch-y,-.72f,.72f);}
 public void cycleTool(){if(story.isCutsceneActive())return;equippedTool=(equippedTool+1)%5;show("GRABPACK: "+getToolName());}
 public int getEquippedTool(){return equippedTool;}public void toggleWhiteStar(){whiteStarEnabled=!whiteStarEnabled;if(whiteStarEnabled)purpleStarEnabled=false;show(whiteStarEnabled?"ESTRELA DE LUZ ATIVADA":"ESTRELA DE LUZ DESATIVADA");}public void togglePurpleStar(){purpleStarEnabled=!purpleStarEnabled;if(purpleStarEnabled)whiteStarEnabled=false;show(purpleStarEnabled?"ESTRELA ROXA UV ATIVADA — PROCURE SÍMBOLOS OCULTOS":"ESTRELA ROXA UV DESATIVADA");}public boolean isPurpleStarOn(){return purpleStarEnabled;}public boolean isWhiteStarOn(){return whiteStarEnabled;}
 public String getToolName(){String[] names={"MÃO AMARELA / BATERIAS","MÃO DE PRESSÃO","MÃO DE GELO","MÃO DE FOGO","MÃO ELÉTRICA"};return names[equippedTool];}
 private boolean aimsAtPanel(float tx,float ty,float tz){float fx=(float)Math.sin(yaw)*(float)Math.cos(pitch),fy=(float)Math.sin(pitch),fz=-(float)Math.cos(yaw)*(float)Math.cos(pitch);float dx=tx-cx,dy=ty-cy,dz=tz-cz;float along=dx*fx+dy*fy+dz*fz;if(along<.25f||along>9f)return false;float d2=dx*dx+dy*dy+dz*dz;float side2=Math.max(0f,d2-along*along);return side2<.75f;}
 private int findAimTarget(){
  if(!puzzles.isActive())return -1;
  float fx=(float)Math.sin(yaw)*(float)Math.cos(pitch),fy=(float)Math.sin(pitch),fz=-(float)Math.cos(yaw)*(float)Math.cos(pitch);
  int best=-1;float nearest=99f;
  for(int i=0;i<puzzles.getOptionCount();i++){float[] q=targetPosition(puzzles.getStage(),i);float dx=q[0]-cx,dy=q[1]-cy,dz=q[2]-cz;float along=dx*fx+dy*fy+dz*fz;if(along<=.25f||along>9f)continue;float d2=dx*dx+dy*dy+dz*dz;float side2=Math.max(0f,d2-along*along);if(side2<.20f&&along<nearest){best=i;nearest=along;}}
  return best;
 }
 public String getAimHint(){int i=findAimTarget();if(i<0)return puzzles.isActive()?"MIRE PARA UM MECANISMO":"ENCONTRE O PAINEL DE CONTROLE";return "ALVO: "+puzzles.getOptionLabel(i)+"  •  DISPARAR MÃO";}
 public void fireGrab(){
  if(story.isCutsceneActive())return;
  if(!story.hasFirstGrabPack()||story.isGrabPackDisabled()){show("VOCÊ AINDA NÃO TEM UM GRABPACK FUNCIONAL.");return;}
  if(story.isPanelActive()){float targetZ=story.getPanelTargetZ();if(!aimsAtPanel(0f,1.8f,targetZ)){show("MIRE DIRETAMENTE NO RECEPTOR DO PAINEL.");return;}if(story.firePanel(equippedTool,cx,cz)){cableX=0f;cableY=1.8f;cableZ=targetZ;cableVisible=true;cableUntil=SystemClock.elapsedRealtime()+2000L;}else{show("O RECEPTOR NÃO ACEITOU ESTA MÃO.");}return;}
  if(!puzzles.isActive()){show("Aproxime-se do painel de controle e interaja.");return;}
  int best=findAimTarget();
  if(best<0){show("Nenhum encaixe no alcance da mão. Mire diretamente no mecanismo.");return;}
  float[] q=targetPosition(puzzles.getStage(),best);cableX=q[0];cableY=q[1];cableZ=q[2];cableVisible=true;cableUntil=SystemClock.elapsedRealtime()+900;
  int stageBefore=puzzles.getStage();boolean ok=puzzles.interactTarget(best,equippedTool);
  if(ok){if(stageBefore==1&&best==0)show("BATERIA RECOLHIDA — leve até o encaixe.");else show("GRABPACK CONECTADO.");if(stageBefore==0&&completedCircuitCount<5){completedCircuit[completedCircuitCount][0]=q[0];completedCircuit[completedCircuitCount][1]=q[1];completedCircuit[completedCircuitCount][2]=q[2];completedCircuitCount++;}}
  else {show(puzzles.getFeedback());if(stageBefore==0)completedCircuitCount=0;}
 }
 private float[] targetPosition(int stage,int id){
  switch(stage){
   case 0:{float[][] a={{-3.55f,1.35f,-2.15f},{-2.75f,1.35f,-2.15f},{-1.95f,1.35f,-2.15f},{0f,1.78f,-5.72f},{3.15f,.95f,-3.85f}};return a[id];}
   case 1:{float[][] a={{-3.35f,1.52f,-4.25f},{2.65f,1.63f,-2.2f}};return a[id];}
   case 2:{float[][] a={{2.28f,1.25f,-3.85f},{2.68f,1.25f,-3.85f},{3.15f,.95f,-3.85f}};return a[id];}
   case 3:return new float[]{-.95f+id*.62f,1.37f,-3.15f};
   case 4:return new float[]{.38f+id*.31f,1.44f,-4.45f};
   case 5:return new float[]{1.65f+id*.30f,1.18f,-4.55f};
   case 6:return id==0?new float[]{-2.48f,1.08f,-4.15f}:new float[]{-1.55f,.64f,-4.15f};
   case 7:return new float[]{-1.35f+id*.62f,.90f,-1.55f};
   default:return new float[]{0,0,0};
  }
 }
 public void interact(){if(story.isCutsceneActive())return;if(story.interact(cx,cz))return;if(puzzles.isActive())return;float tv=(float)Math.sqrt(cx*cx+(cz+5.2f)*(cz+5.2f)),panel=(float)Math.sqrt((cx-2.62f)*(cx-2.62f)+(cz+5.2f)*(cz+5.2f));if(panel<2.5f&&!puzzles.isSolved()){puzzles.open();return;}if(tv<4.8f){show("A transmissão terminou. A tela exibe apenas estática.");return;}show(puzzles.isSolved()?"Acesso médico liberado. Explore o corredor de serviço.":"A porta está trancada. O painel lateral precisa de energia.");}
 public void puzzleTap(int i){puzzles.tap(i);}public void resetGameProgress(){puzzles.resetProgress();}public void closePuzzle(){puzzles.close();}public boolean isPuzzleActive(){return puzzles.isActive();}public String getPuzzleTitle(){return puzzles.getTitle();}public String getPuzzleInstruction(){return puzzles.getInstruction();}public String getPuzzleProgressText(){return puzzles.getProgressText();}public String getPuzzleFeedback(){return puzzles.getFeedback();}public int getPuzzleProgress(){return puzzles.getProgress();}public int getPuzzleLength(){return puzzles.getTargetLength();}public int getPuzzleOptionCount(){return puzzles.getOptionCount();}public String getPuzzleOptionLabel(int i){return puzzles.getOptionLabel(i);}
 private void show(String s){event=s;eventUntil=SystemClock.elapsedRealtime()+3500;}
 public boolean isCutsceneActive(){return story.isCutsceneActive();}public boolean isTitleCard(){return story.isTitleCard();}public boolean isBlackout(){return story.isBlackout();}public String getSubtitle(){String line=story.getSubtitle();if(!line.isEmpty())return line;return SystemClock.elapsedRealtime()<eventUntil?event:"";}
 public String getObjective(){long now=SystemClock.elapsedRealtime();String candidate=story.getObjective(cz);if(candidate.isEmpty()&&!puzzles.isSolved()&&cz<-3.5f)candidate="INVESTIGUE O PAINEL AO LADO DA PORTA";if(candidate.isEmpty()&&now<objectiveUntil)candidate=objectiveEvent;if(!candidate.equals(observedObjective)){observedObjective=candidate;if(!candidate.isEmpty()){transientObjective=candidate;transientObjectiveUntil=now+4200L;}}return now<transientObjectiveUntil?transientObjective:"";}public String getStoryInteractionHint(){return story.getInteractionHint(cx,cz);}public int getStoryDelayCount(){return story.getCompletedDelays();}public float getPrototypeDistance(){return story.getChaseDistance();}
 private float[] toolColor(){switch(equippedTool){case 0:return new float[]{.94f,.72f,.12f};case 1:return new float[]{.90f,.48f,.16f};case 2:return new float[]{.25f,.72f,.95f};case 3:return new float[]{.95f,.30f,.10f};default:return new float[]{.22f,.86f,.90f};}}
 private void drawCable(float ax,float ay,float az,float bx,float by,float bz){
  float[] v={ax,ay,az,bx,by,bz};FloatBuffer b=ByteBuffer.allocateDirect(v.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();b.put(v).position(0);
  GLES30.glUseProgram(program);Matrix.setIdentityM(model,0);Matrix.multiplyMM(mvp,0,vp,0,model,0);GLES30.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);GLES30.glUniformMatrix4fv(modelLoc,1,false,model,0);GLES30.glUniform4f(colorLoc,.95f,.68f,.16f,1f);GLES30.glLineWidth(5f);GLES30.glEnableVertexAttribArray(pos);GLES30.glVertexAttribPointer(pos,3,GLES30.GL_FLOAT,false,0,b);GLES30.glDisableVertexAttribArray(norm);GLES30.glDrawArrays(GLES30.GL_LINES,0,2);GLES30.glEnableVertexAttribArray(norm);
 }
 void cubeRotated(float x,float y,float z,float sx,float sy,float sz,float angle,float r,float gr,float b,float a){Matrix.setIdentityM(model,0);Matrix.translateM(model,0,x,y,z);Matrix.rotateM(model,0,angle,0,1,0);Matrix.scaleM(model,0,sx,sy,sz);Matrix.multiplyMM(mvp,0,vp,0,model,0);GLES30.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);GLES30.glUniformMatrix4fv(modelLoc,1,false,model,0);GLES30.glUniform4f(colorLoc,r,gr,b,a);vb.position(0);GLES30.glEnableVertexAttribArray(pos);GLES30.glEnableVertexAttribArray(norm);GLES30.glVertexAttribPointer(pos,3,GLES30.GL_FLOAT,false,24,vb);vb.position(3);GLES30.glVertexAttribPointer(norm,3,GLES30.GL_FLOAT,false,24,vb);GLES30.glDrawArrays(GLES30.GL_TRIANGLES,0,36);}
 void drawFactoryAsset(int id,float x,float y,float z,float scale,float rotation){if(id<0||id>=factoryProps.length||factoryProps[id]==null)return;float r=.34f,g=.43f,b=.46f;switch(id/10){case 0:r=.55f;g=.35f;b=.18f;break;case 1:r=.18f;g=.43f;b=.55f;break;case 2:r=.48f;g=.52f;b=.54f;break;case 3:r=.28f;g=.34f;b=.38f;break;case 4:r=.22f;g=.48f;b=.52f;break;case 5:r=.62f;g=.42f;b=.16f;break;case 6:r=.38f;g=.45f;b=.32f;break;default:r=.48f;g=.68f;b=.62f;break;}factoryProps[id].draw(vp,pos,norm,mvpLoc,modelLoc,colorLoc,x,y,z,scale,scale,scale,rotation,r,g,b);}
 void drawSectorArchitecture(int sector,float center){if(sector<0||sector>=sectorArchitecture.length)return;ObjMesh mesh=sectorArchitecture[sector];if(mesh!=null)mesh.draw(vp,pos,norm,mvpLoc,modelLoc,colorLoc,0f,0f,center,1f,1f,1f,0f,.34f,.40f,.42f);}void drawProductionAsset(int id,float x,float y,float z,float scale,float rotation){if(id<0||id>=productionProps.length||productionProps[id]==null)return;float r=.42f,gr=.46f,b=.48f;switch(id<12?0:id<36?1:id<60?2:id<84?3:id<104?4:5){case 0:r=.20f;gr=.42f;b=.46f;break;case 1:r=.62f;gr=.34f;b=.18f;break;case 2:r=.38f;gr=.40f;b=.42f;break;case 3:r=.54f;gr=.47f;b=.22f;break;case 4:r=.22f;gr=.35f;b=.40f;break;default:r=.34f;gr=.42f;b=.45f;break;}productionProps[id].draw(vp,pos,norm,mvpLoc,modelLoc,colorLoc,x,y,z,scale,scale,scale,rotation,r,gr,b);}
 void drawBlenderMachine(float x,float y,float z,float scale,float rotation){if(machineAsset!=null)machineAsset.draw(vp,pos,norm,mvpLoc,modelLoc,colorLoc,x,y,z,scale,scale,scale,rotation,.34f,.43f,.46f);}
 void drawBlenderFan(float x,float y,float z,float scale,float rotation){if(fanAsset!=null)fanAsset.draw(vp,pos,norm,mvpLoc,modelLoc,colorLoc,x,y,z,scale,scale,scale,rotation,.36f,.46f,.49f);}
 void cube(float x,float y,float z,float sx,float sy,float sz,float r,float gr,float b,float a){Matrix.setIdentityM(model,0);Matrix.translateM(model,0,x,y,z);Matrix.scaleM(model,0,sx,sy,sz);Matrix.multiplyMM(mvp,0,vp,0,model,0);GLES30.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);GLES30.glUniformMatrix4fv(modelLoc,1,false,model,0);GLES30.glUniform4f(colorLoc,r,gr,b,a);vb.position(0);GLES30.glEnableVertexAttribArray(pos);GLES30.glEnableVertexAttribArray(norm);GLES30.glVertexAttribPointer(pos,3,GLES30.GL_FLOAT,false,24,vb);vb.position(3);GLES30.glVertexAttribPointer(norm,3,GLES30.GL_FLOAT,false,24,vb);GLES30.glDrawArrays(GLES30.GL_TRIANGLES,0,36);}
 private static int makeProgram(String v,String f){int vs=shader(GLES30.GL_VERTEX_SHADER,v),fs=shader(GLES30.GL_FRAGMENT_SHADER,f),p=GLES30.glCreateProgram();GLES30.glAttachShader(p,vs);GLES30.glAttachShader(p,fs);GLES30.glLinkProgram(p);int[] ok=new int[1];GLES30.glGetProgramiv(p,GLES30.GL_LINK_STATUS,ok,0);if(ok[0]==0){String log=GLES30.glGetProgramInfoLog(p);GLES30.glDeleteProgram(p);throw new IllegalStateException(log);}GLES30.glDeleteShader(vs);GLES30.glDeleteShader(fs);return p;}
 private static int shader(int type,String src){int s=GLES30.glCreateShader(type);GLES30.glShaderSource(s,src);GLES30.glCompileShader(s);int[] ok=new int[1];GLES30.glGetShaderiv(s,GLES30.GL_COMPILE_STATUS,ok,0);if(ok[0]==0){String log=GLES30.glGetShaderInfoLog(s);GLES30.glDeleteShader(s);throw new IllegalStateException(log);}return s;}
 private static float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
 private static final float[] CUBE={-.5f,-.5f,.5f,0,0,1,.5f,-.5f,.5f,0,0,1,.5f,.5f,.5f,0,0,1,-.5f,-.5f,.5f,0,0,1,.5f,.5f,.5f,0,0,1,-.5f,.5f,.5f,0,0,1,.5f,-.5f,-.5f,0,0,-1,-.5f,-.5f,-.5f,0,0,-1,-.5f,.5f,-.5f,0,0,-1,.5f,-.5f,-.5f,0,0,-1,-.5f,.5f,-.5f,0,0,-1,.5f,.5f,-.5f,0,0,-1,-.5f,-.5f,-.5f,-1,0,0,-.5f,-.5f,.5f,-1,0,0,-.5f,.5f,.5f,-1,0,0,-.5f,-.5f,-.5f,-1,0,0,-.5f,.5f,.5f,-1,0,0,-.5f,.5f,-.5f,-1,0,0,.5f,-.5f,.5f,1,0,0,.5f,-.5f,-.5f,1,0,0,.5f,.5f,-.5f,1,0,0,.5f,-.5f,.5f,1,0,0,.5f,.5f,-.5f,1,0,0,.5f,.5f,.5f,1,0,0,-.5f,.5f,.5f,0,1,0,.5f,.5f,.5f,0,1,0,.5f,.5f,-.5f,0,1,0,-.5f,.5f,.5f,0,1,0,.5f,.5f,-.5f,0,1,0,-.5f,.5f,-.5f,0,1,0,-.5f,-.5f,-.5f,0,-1,0,.5f,-.5f,-.5f,0,-1,0,.5f,-.5f,.5f,0,-1,0,-.5f,-.5f,-.5f,0,-1,0,.5f,-.5f,.5f,0,-1,0,-.5f,-.5f,.5f,0,-1,0};
}