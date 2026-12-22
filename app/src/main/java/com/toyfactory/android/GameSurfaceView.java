package com.toyfactory.android;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

public final class GameSurfaceView extends GLSurfaceView {
    private final GameRenderer renderer;
    private int activeMovePointer = -1;
    private int activeLookPointer = -1;
    private float moveOriginX, moveOriginY, lastLookX, lastLookY;
    private float moveX, moveY;
    private final float touchSlop;

    public GameSurfaceView(Context context) {
        super(context);
        setEGLContextClientVersion(3);
        setPreserveEGLContextOnPause(true);
        renderer = new GameRenderer();
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public GameRenderer getGameRenderer() { return renderer; }

    @Override public boolean onTouchEvent(MotionEvent event) {
        final int action = event.getActionMasked();
        final int index = event.getActionIndex();
        final int pointerId = event.getPointerId(index);
        final float x = event.getX(index);
        final float y = event.getY(index);
        final float w = Math.max(1f, getWidth());
        final float h = Math.max(1f, getHeight());

        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            if (x < w * 0.43f && activeMovePointer == -1) {
                activeMovePointer = pointerId;
                moveOriginX = x;
                moveOriginY = y;
                moveX = moveY = 0f;
                renderer.setMovement(0f, 0f);
            } else if (activeLookPointer == -1) {
                activeLookPointer = pointerId;
                lastLookX = x;
                lastLookY = y;
            }
            return true;
        }

        if (action == MotionEvent.ACTION_MOVE) {
            for (int i = 0; i < event.getPointerCount(); i++) {
                int id = event.getPointerId(i);
                float px = event.getX(i);
                float py = event.getY(i);
                if (id == activeMovePointer) {
                    float radius = Math.max(55f, Math.min(w, h) * 0.13f);
                    moveX = clamp((px - moveOriginX) / radius, -1f, 1f);
                    moveY = clamp((moveOriginY - py) / radius, -1f, 1f);
                    renderer.setMovement(moveX, moveY);
                } else if (id == activeLookPointer) {
                    float dx = px - lastLookX;
                    float dy = py - lastLookY;
                    lastLookX = px;
                    lastLookY = py;
                    renderer.addLook(dx * 0.0032f, dy * 0.0025f);
                }
            }
            return true;
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP
                || action == MotionEvent.ACTION_CANCEL) {
            if (pointerId == activeMovePointer) {
                activeMovePointer = -1;
                moveX = moveY = 0f;
                renderer.setMovement(0f, 0f);
            }
            if (pointerId == activeLookPointer) activeLookPointer = -1;
            if (action == MotionEvent.ACTION_UP && x > w * 0.70f && y > h * 0.72f) {
                renderer.interact();
            }
            return true;
        }
        return true;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
