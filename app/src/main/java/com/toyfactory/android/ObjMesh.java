package com.toyfactory.android;

import android.content.res.AssetManager;
import android.opengl.GLES30;
import android.opengl.Matrix;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

/** Small OBJ triangle loader for Blender-exported, static factory props. */
final class ObjMesh {
    private final FloatBuffer data;
    private final int count;
    private final float[] model=new float[16],mvp=new float[16];

    private ObjMesh(float[] vertices) {
        count = vertices.length / 6;
        data = ByteBuffer.allocateDirect(vertices.length * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        data.put(vertices).position(0);
    }

    static ObjMesh load(AssetManager assets, String name) throws Exception {
        List<float[]> positions = new ArrayList<>();
        List<float[]> triangles = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(assets.open(name)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String v = line.trim();
                if (v.startsWith("v ")) {
                    String[] p = v.split("\\s+");
                    positions.add(new float[]{Float.parseFloat(p[1]),
                            Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                } else if (v.startsWith("f ")) {
                    String[] p = v.substring(2).trim().split("\\s+");
                    int[] face = new int[p.length];
                    for (int i = 0; i < p.length; i++) {
                        String index = p[i].split("/")[0];
                        int raw = Integer.parseInt(index);
                        face[i] = raw > 0 ? raw - 1 : positions.size() + raw;
                    }
                    for (int i = 1; i < face.length - 1; i++) {
                        triangles.add(new float[]{face[0], face[i], face[i + 1]});
                    }
                }
            }
        }
        float[] out = new float[triangles.size() * 18];
        int at = 0;
        for (float[] tri : triangles) {
            float[] a = positions.get((int)tri[0]);
            float[] b = positions.get((int)tri[1]);
            float[] c = positions.get((int)tri[2]);
            float ux=b[0]-a[0], uy=b[1]-a[1], uz=b[2]-a[2];
            float vx=c[0]-a[0], vy=c[1]-a[1], vz=c[2]-a[2];
            float nx=uy*vz-uz*vy, ny=uz*vx-ux*vz, nz=ux*vy-uy*vx;
            float len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
            if(len<0.00001f)len=1f;
            nx/=len;ny/=len;nz/=len;
            for(int index=0;index<3;index++){
                float[] q=positions.get((int)tri[index]);
                out[at++]=q[0];out[at++]=q[1];out[at++]=q[2];
                out[at++]=nx;out[at++]=ny;out[at++]=nz;
            }
        }
        if(out.length==0)throw new IllegalStateException("OBJ has no triangles: "+name);
        return new ObjMesh(out);
    }

    void draw(float[] vp, int pos, int norm, int mvpLoc, int modelLoc,
              int colorLoc, float x, float y, float z, float sx, float sy,
              float sz, float rotation, float r, float g, float b) {
        Matrix.setIdentityM(model,0);
        Matrix.translateM(model,0,x,y,z);
        Matrix.rotateM(model,0,rotation,0,1,0);
        Matrix.scaleM(model,0,sx,sy,sz);
        Matrix.multiplyMM(mvp,0,vp,0,model,0);
        GLES30.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);
        GLES30.glUniformMatrix4fv(modelLoc,1,false,model,0);
        GLES30.glUniform4f(colorLoc,r,g,b,1f);
        data.position(0);
        GLES30.glEnableVertexAttribArray(pos);
        GLES30.glEnableVertexAttribArray(norm);
        GLES30.glVertexAttribPointer(pos,3,GLES30.GL_FLOAT,false,24,data);
        data.position(3);
        GLES30.glVertexAttribPointer(norm,3,GLES30.GL_FLOAT,false,24,data);
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES,0,count);
    }

    void drawMatrix(float[] vp,int pos,int norm,int mvpLoc,int modelLoc,int colorLoc,
                    float[] transform,float r,float g,float b) {
        float[] projection=new float[16];
        Matrix.multiplyMM(projection,0,vp,0,transform,0);
        GLES30.glUniformMatrix4fv(mvpLoc,1,false,projection,0);
        GLES30.glUniformMatrix4fv(modelLoc,1,false,transform,0);
        GLES30.glUniform4f(colorLoc,r,g,b,1f);
        data.position(0);
        GLES30.glEnableVertexAttribArray(pos);
        GLES30.glEnableVertexAttribArray(norm);
        GLES30.glVertexAttribPointer(pos,3,GLES30.GL_FLOAT,false,24,data);
        data.position(3);
        GLES30.glVertexAttribPointer(norm,3,GLES30.GL_FLOAT,false,24,data);
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES,0,count);
    }
}
