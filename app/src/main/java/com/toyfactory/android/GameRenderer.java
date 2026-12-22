package com.toyfactory.android;

import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.os.SystemClock;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public final class GameRenderer implements GLSurfaceView.Renderer {
    private static final String VERTEX_SHADER =
            "#version 300 es\n" +
            "in vec3 aPosition; in vec3 aNormal;\n" +
            "uniform mat4 uMvp; uniform mat4 uModel;\n" +
            "out vec3 vNormal;\n" +
            "void main(){ gl_Position=uMvp*vec4(aPosition,1.0); vNormal=mat3(uModel)*aNormal; }";
    private static final String FRAGMENT_SHADER =
            "#version 300 es\n" +
            "precision mediump float; in vec3 vNormal; uniform vec4 uColor; out vec4 fragColor;\n" +
            "void main(){ float light=0.48+0.52*max(dot(normalize(vNormal),normalize(vec3(-0.35,0.85,0.4))),0.0); fragColor=vec4(uColor.rgb*light,uColor.a); }";

    private final float[] projection = new float[16];
    private final float[] view = new float[16];
    private final float[] viewProjection = new float[16];
    private final float[] model = new float[16];
    private final float[] mvp = new float[16];
    private FloatBuffer vertexBuffer;
    private int program;
    private int positionHandle, normalHandle, mvpHandle, modelHandle, colorHandle;
    private int width = 1, height = 1;
    private volatile float moveX, moveY, yaw, pitch;
    private float cameraX = 0f, cameraY = 1.62f, cameraZ = 3.3f;
    private long startTime;
    private volatile String eventMessage = "";
    private volatile long eventUntil;

    public GameRenderer() {
        vertexBuffer = ByteBuffer.allocateDirect(CUBE.length * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        vertexBuffer.put(CUBE).position(0);
    }

    @Override public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER);
        positionHandle = GLES30.glGetAttribLocation(program, "aPosition");
        normalHandle = GLES30.glGetAttribLocation(program, "aNormal");
        mvpHandle = GLES30.glGetUniformLocation(program, "uMvp");
        modelHandle = GLES30.glGetUniformLocation(program, "uModel");
        colorHandle = GLES30.glGetUniformLocation(program, "uColor");
        GLES30.glEnable(GLES30.GL_DEPTH_TEST);
        GLES30.glClearColor(0.018f, 0.026f, 0.035f, 1f);
        startTime = SystemClock.elapsedRealtime();
    }

    @Override public void onSurfaceChanged(GL10 gl, int w, int h) {
        width = Math.max(1, w);
        height = Math.max(1, h);
        GLES30.glViewport(0, 0, width, height);
        Matrix.perspectiveM(projection, 0, 68f, (float) width / height, 0.08f, 80f);
    }

    @Override public void onDrawFrame(GL10 gl) {
        updateCamera();
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT | GLES30.GL_DEPTH_BUFFER_BIT);
        float lookX = cameraX + (float) Math.sin(yaw) * (float) Math.cos(pitch);
        float lookY = cameraY + (float) Math.sin(pitch);
        float lookZ = cameraZ - (float) Math.cos(yaw) * (float) Math.cos(pitch);
        Matrix.setLookAtM(view, 0, cameraX, cameraY, cameraZ,
                lookX, lookY, lookZ, 0f, 1f, 0f);
        Matrix.multiplyMM(viewProjection, 0, projection, 0, view, 0);
        GLES30.glUseProgram(program);

        // Medical room shell
        cube(0f, -0.16f, -0.7f, 8.2f, 0.28f, 10.5f, 0.18f, 0.22f, 0.24f, 1f);
        cube(0f, 4.05f, -0.7f, 8.2f, 0.18f, 10.5f, 0.12f, 0.15f, 0.17f, 1f);
        cube(-4.05f, 2f, -0.7f, 0.18f, 4.1f, 10.5f, 0.22f, 0.28f, 0.29f, 1f);
        cube(4.05f, 2f, -0.7f, 0.18f, 4.1f, 10.5f, 0.20f, 0.25f, 0.27f, 1f);
        cube(0f, 2f, -5.95f, 8.2f, 4.1f, 0.18f, 0.16f, 0.21f, 0.23f, 1f);

        // Ceiling fixtures and cold clinical lighting panels
        cube(-1.7f, 3.91f, -1.0f, 1.45f, 0.035f, 0.62f, 0.62f, 0.78f, 0.78f, 1f);
        cube(1.5f, 3.91f, -3.5f, 1.45f, 0.035f, 0.62f, 0.50f, 0.72f, 0.76f, 1f);

        // Bed, cabinet and medical equipment
        cube(-1.35f, 0.62f, -1.45f, 2.2f, 0.22f, 3.0f, 0.42f, 0.47f, 0.49f, 1f);
        cube(-1.35f, 0.82f, -1.55f, 1.95f, 0.16f, 2.45f, 0.68f, 0.73f, 0.72f, 1f);
        cube(-1.35f, 1.04f, -2.25f, 1.9f, 0.18f, 0.62f, 0.78f, 0.81f, 0.78f, 1f);
        cube(2.65f, 0.82f, -2.2f, 1.0f, 1.55f, 1.0f, 0.28f, 0.34f, 0.35f, 1f);
        cube(2.65f, 1.63f, -2.2f, 1.08f, 0.08f, 1.08f, 0.48f, 0.58f, 0.58f, 1f);

        // Television on the far wall; emissive-looking blue screen
        cube(0f, 2.55f, -5.78f, 2.25f, 1.38f, 0.12f, 0.035f, 0.045f, 0.052f, 1f);
        cube(0f, 2.56f, -5.70f, 2.02f, 1.15f, 0.025f, 0.035f, 0.20f, 0.25f, 1f);
        cube(0f, 1.78f, -5.72f, 0.45f, 0.08f, 0.20f, 0.25f, 0.30f, 0.31f, 1f);

        // Exit door and its unpowered access panel
        cube(3.28f, 1.55f, -5.78f, 1.1f, 3.0f, 0.10f, 0.12f, 0.17f, 0.18f, 1f);
        cube(2.62f, 1.55f, -5.69f, 0.18f, 0.55f, 0.16f, 0.38f, 0.16f, 0.12f, 1f);

        // Small environmental details
        cube(-3.45f, 1.15f, -3.0f, 0.24f, 2.0f, 0.25f, 0.28f, 0.33f, 0.34f, 1f);
        cube(-3.45f, 2.25f, -3.0f, 0.32f, 0.08f, 0.34f, 0.55f, 0.62f, 0.62f, 1f);
    }

    private void updateCamera() {
        float speed = 2.15f / 60f;
        float dx = ((float) Math.sin(yaw) * moveY + (float) Math.cos(yaw) * moveX) * speed;
        float dz = (-(float) Math.cos(yaw) * moveY + (float) Math.sin(yaw) * moveX) * speed;
        cameraX = clamp(cameraX + dx, -3.55f, 3.55f);
        cameraZ = clamp(cameraZ + dz, -5.25f, 4.35f);
        pitch = clamp(pitch, -0.72f, 0.72f);
    }

    public void setMovement(float x, float y) { moveX = x; moveY = y; }
    public void addLook(float dx, float dy) { yaw += dx; pitch = clamp(pitch - dy, -0.72f, 0.72f); }

    public void interact() {
        float tvDistance = (float) Math.sqrt(cameraX * cameraX + (cameraZ + 5.2f) * (cameraZ + 5.2f));
        if (tvDistance < 4.8f) {
            showEvent("A transmissão terminou. A tela exibe apenas estática.");
        } else {
            showEvent("A porta está trancada. O painel de acesso está sem energia.");
        }
    }

    private void showEvent(String message) {
        eventMessage = message;
        eventUntil = SystemClock.elapsedRealtime() + 3500L;
    }

    public String getSubtitle() {
        long elapsed = (SystemClock.elapsedRealtime() - startTime) / 1000L;
        if (elapsed >= 3 && elapsed < 10) return "O MÉDICO: Se está me ouvindo, mantenha a calma. A ala foi isolada.";
        if (elapsed >= 10 && elapsed < 14) return "O MÉDICO: Encontre uma maneira de se curar. Não confie no sistema.";
        if (SystemClock.elapsedRealtime() < eventUntil) return eventMessage;
        return "";
    }

    public String getObjective() {
        long elapsed = (SystemClock.elapsedRealtime() - startTime) / 1000L;
        return elapsed >= 10 && elapsed < 16 ? "ENCONTRE UMA MANEIRA DE SE CURAR" : "";
    }

    private void cube(float x, float y, float z, float sx, float sy, float sz,
                      float r, float g, float b, float a) {
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, x, y, z);
        Matrix.scaleM(model, 0, sx, sy, sz);
        Matrix.multiplyMM(mvp, 0, viewProjection, 0, model, 0);
        GLES30.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0);
        GLES30.glUniformMatrix4fv(modelHandle, 1, false, model, 0);
        GLES30.glUniform4f(colorHandle, r, g, b, a);
        vertexBuffer.position(0);
        GLES30.glEnableVertexAttribArray(positionHandle);
        GLES30.glEnableVertexAttribArray(normalHandle);
        vertexBuffer.position(0);
        GLES30.glVertexAttribPointer(positionHandle, 3, GLES30.GL_FLOAT, false, 24, vertexBuffer);
        vertexBuffer.position(3);
        GLES30.glVertexAttribPointer(normalHandle, 3, GLES30.GL_FLOAT, false, 24, vertexBuffer);
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 36);
    }

    private static int createProgram(String vertex, String fragment) {
        int vs = compileShader(GLES30.GL_VERTEX_SHADER, vertex);
        int fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fragment);
        int p = GLES30.glCreateProgram();
        GLES30.glAttachShader(p, vs);
        GLES30.glAttachShader(p, fs);
        GLES30.glLinkProgram(p);
        int[] status = new int[1];
        GLES30.glGetProgramiv(p, GLES30.GL_LINK_STATUS, status, 0);
        if (status[0] == 0) {
            String log = GLES30.glGetProgramInfoLog(p);
            GLES30.glDeleteProgram(p);
            throw new IllegalStateException("OpenGL link failed: " + log);
        }
        GLES30.glDeleteShader(vs);
        GLES30.glDeleteShader(fs);
        return p;
    }

    private static int compileShader(int type, String source) {
        int shader = GLES30.glCreateShader(type);
        GLES30.glShaderSource(shader, source);
        GLES30.glCompileShader(shader);
        int[] status = new int[1];
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0);
        if (status[0] == 0) {
            String log = GLES30.glGetShaderInfoLog(shader);
            GLES30.glDeleteShader(shader);
            throw new IllegalStateException("OpenGL shader failed: " + log);
        }
        return shader;
    }

    private static float clamp(float v, float min, float max) { return Math.max(min, Math.min(max, v)); }

    private static final float[] CUBE = {
        // Front
        -0.5f,-0.5f,0.5f, 0,0,1,  0.5f,-0.5f,0.5f, 0,0,1,  0.5f,0.5f,0.5f, 0,0,1,
        -0.5f,-0.5f,0.5f, 0,0,1,  0.5f,0.5f,0.5f, 0,0,1,  -0.5f,0.5f,0.5f, 0,0,1,
        // Back
        0.5f,-0.5f,-0.5f, 0,0,-1, -0.5f,-0.5f,-0.5f, 0,0,-1, -0.5f,0.5f,-0.5f, 0,0,-1,
        0.5f,-0.5f,-0.5f, 0,0,-1, -0.5f,0.5f,-0.5f, 0,0,-1, 0.5f,0.5f,-0.5f, 0,0,-1,
        // Left
        -0.5f,-0.5f,-0.5f, -1,0,0, -0.5f,-0.5f,0.5f, -1,0,0, -0.5f,0.5f,0.5f, -1,0,0,
        -0.5f,-0.5f,-0.5f, -1,0,0, -0.5f,0.5f,0.5f, -1,0,0, -0.5f,0.5f,-0.5f, -1,0,0,
        // Right
        0.5f,-0.5f,0.5f, 1,0,0, 0.5f,-0.5f,-0.5f, 1,0,0, 0.5f,0.5f,-0.5f, 1,0,0,
        0.5f,-0.5f,0.5f, 1,0,0, 0.5f,0.5f,-0.5f, 1,0,0, 0.5f,0.5f,0.5f, 1,0,0,
        // Top
        -0.5f,0.5f,0.5f, 0,1,0, 0.5f,0.5f,0.5f, 0,1,0, 0.5f,0.5f,-0.5f, 0,1,0,
        -0.5f,0.5f,0.5f, 0,1,0, 0.5f,0.5f,-0.5f, 0,1,0, -0.5f,0.5f,-0.5f, 0,1,0,
        // Bottom
        -0.5f,-0.5f,-0.5f, 0,-1,0, 0.5f,-0.5f,-0.5f, 0,-1,0, 0.5f,-0.5f,0.5f, 0,-1,0,
        -0.5f,-0.5f,-0.5f, 0,-1,0, 0.5f,-0.5f,0.5f, 0,-1,0, -0.5f,-0.5f,0.5f, 0,-1,0
    };
}
