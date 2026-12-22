package com.toyfactory.android;

import android.content.res.AssetManager;
import android.opengl.GLES30;
import android.opengl.Matrix;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Runtime for Blender-authored articulated characters.
 * Blender exports one real mesh per rigged body component and sampled bone-driven
 * transforms. The Android renderer interpolates those transforms on the GPU draw path.
 */
final class AnimatedObjCharacter {
    private static final class Clip {
        final float[][][] frames;
        final long durationMs;
        final boolean loop;
        Clip(float[][][] frames,long durationMs,boolean loop){this.frames=frames;this.durationMs=durationMs;this.loop=loop;}
    }
    private final ObjMesh[] parts;
    private final Map<String,Clip> clips=new HashMap<>();
    private final float[] model=new float[16],delta=new float[16],combined=new float[16];
    private final float[] tint={.42f,.32f,.48f};
    private String activeAnimation="";
    private long animationStartedAt;

    private AnimatedObjCharacter(ObjMesh[] parts){this.parts=parts;}

    static AnimatedObjCharacter load(AssetManager assets,String directory,String manifest) throws Exception {
        String path=directory+"/"+manifest;
        byte[] bytes;
        try(InputStream in=assets.open(path);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);bytes=out.toByteArray();
        }
        JSONObject root=new JSONObject(new String(bytes,java.nio.charset.StandardCharsets.UTF_8));
        JSONArray list=root.getJSONArray("parts");
        ObjMesh[] meshes=new ObjMesh[list.length()];
        for(int i=0;i<list.length();i++){
            String file=list.getJSONObject(i).getString("file");
            meshes[i]=ObjMesh.load(assets,directory+"/"+file);
        }
        AnimatedObjCharacter character=new AnimatedObjCharacter(meshes);
        JSONObject animations=root.getJSONObject("animations");
        java.util.Iterator<String> keys=animations.keys();
        while(keys.hasNext()){
            String name=keys.next();JSONObject source=animations.getJSONObject(name);
            JSONArray frames=source.getJSONArray("frames");
            float[][][] matrices=new float[frames.length()][meshes.length][16];
            for(int f=0;f<frames.length();f++){
                JSONArray partMatrices=frames.getJSONObject(f).getJSONArray("matrices");
                if(partMatrices.length()!=meshes.length)throw new IllegalStateException("Rig part count mismatch: "+name);
                for(int p=0;p<meshes.length;p++){
                    JSONArray values=partMatrices.getJSONArray(p);
                    if(values.length()!=16)throw new IllegalStateException("Invalid bone matrix");
                    for(int k=0;k<16;k++)matrices[f][p][k]=(float)values.getDouble(k);
                }
            }
            long duration=source.optLong("duration",30)*1000L/Math.max(1,source.optInt("fps",24));
            character.clips.put(name,new Clip(matrices,Math.max(1L,duration),source.optBoolean("loop",true)));
        }
        if(character.clips.isEmpty())throw new IllegalStateException("Character has no animation clips");
        return character;
    }

    void draw(float[] vp,int pos,int norm,int mvpLoc,int modelLoc,int colorLoc,
              float x,float y,float z,long elapsedMs,String animation){
        Clip clip=clips.get(animation);
        if(clip==null)clip=clips.get("idle");
        if(clip==null)return;
        if(!animation.equals(activeAnimation)){activeAnimation=animation;animationStartedAt=elapsedMs;}
        long clipTime=Math.max(0L,elapsedMs-animationStartedAt);
        float phase=clip.loop?(clipTime%clip.durationMs)/(float)clip.durationMs:
                Math.min(1f,clipTime/(float)clip.durationMs);
        float framePosition=phase*(clip.frames.length-1);
        int a=(int)framePosition,b=Math.min(clip.frames.length-1,a+1);
        float blend=framePosition-a;
        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,x,y,z);
        for(int p=0;p<parts.length;p++){
            for(int k=0;k<16;k++)delta[k]=clip.frames[a][p][k]+(clip.frames[b][p][k]-clip.frames[a][p][k])*blend;
            Matrix.multiplyMM(combined,0,model,0,delta,0);
            parts[p].drawMatrix(vp,pos,norm,mvpLoc,modelLoc,colorLoc,combined,tint[0],tint[1],tint[2]);
        }
    }

    boolean hasAnimation(String name){return clips.containsKey(name);}
    int partCount(){return parts.length;}
}
