package com.toyfactory.android;
import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public final class GameSurfaceView extends GLSurfaceView {
    private final GameRenderer renderer;
    private int movePointer = -1, lookPointer = -1;
    private float ox, oy, lastX, lastY;
    private volatile float lookSensitivity = 1.0f;
    private volatile boolean invertVertical;

    public GameSurfaceView(Context c) {
        super(c);
        setEGLContextClientVersion(3);
        setPreserveEGLContextOnPause(true);
        renderer = new GameRenderer(c);
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }

    public GameRenderer getGameRenderer() { return renderer; }

    public void setLookSettings(float sensitivity, boolean invert) {
        lookSensitivity = Math.max(.5f, Math.min(2f, sensitivity));
        invertVertical = invert;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (renderer.isCutsceneActive()) {
            movePointer = -1; lookPointer = -1; renderer.setMovement(0, 0); return true;
        }
        int a = e.getActionMasked(), i = e.getActionIndex(), id = e.getPointerId(i);
        float x = e.getX(i), y = e.getY(i), w = Math.max(1, getWidth());
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
            if (x < w * .43f && movePointer == -1) {
                movePointer = id; ox = x; oy = y; renderer.setMovement(0, 0);
            } else if (lookPointer == -1) {
                lookPointer = id; lastX = x; lastY = y;
            }
            return true;
        }
        if (a == MotionEvent.ACTION_MOVE) {
            for (int k = 0; k < e.getPointerCount(); k++) {
                int pid = e.getPointerId(k); float px = e.getX(k), py = e.getY(k);
                if (pid == movePointer) {
                    float r = Math.max(55, Math.min(getWidth(), getHeight()) * .13f);
                    renderer.setMovement(clamp((px - ox) / r, -1, 1), clamp((oy - py) / r, -1, 1));
                } else if (pid == lookPointer) {
                    float dx = (px - lastX) * .0032f * lookSensitivity;
                    float dy = (py - lastY) * .0025f * lookSensitivity * (invertVertical ? -1f : 1f);
                    renderer.addLook(dx, dy); lastX = px; lastY = py;
                }
            }
            return true;
        }
        if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_POINTER_UP || a == MotionEvent.ACTION_CANCEL) {
            if (id == movePointer) { movePointer = -1; renderer.setMovement(0, 0); }
            if (id == lookPointer) lookPointer = -1;
            if (a == MotionEvent.ACTION_UP) {
                if (x > w * .70f && y < getHeight() * .68f) renderer.fireGrab();
                else if (x > w * .70f && y > getHeight() * .72f) renderer.interact();
                else if (x < w * .24f && y < getHeight() * .18f) renderer.cycleTool();
                else if (x < w * .24f && y < getHeight() * .32f) renderer.toggleWhiteStar();
                else if (x < w * .24f && y < getHeight() * .46f) renderer.togglePurpleStar();
            }
            return true;
        }
        return true;
    }

    private static float clamp(float v, float a, float b) { return Math.max(a, Math.min(b, v)); }
}
