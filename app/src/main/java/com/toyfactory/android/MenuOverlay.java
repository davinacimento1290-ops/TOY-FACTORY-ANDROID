package com.toyfactory.android;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

public final class MenuOverlay extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap mascot;
    private final Runnable onStart;
    private RectF startButton = new RectF();
    private RectF continueButton = new RectF();

    public MenuOverlay(Context context, Runnable onStart) {
        super(context);
        this.onStart = onStart;
        Bitmap loaded = null;
        try { loaded = BitmapFactory.decodeResource(getResources(), R.drawable.menu_mascot); }
        catch (Exception ignored) { }
        mascot = loaded;
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        setClickable(true);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        paint.setShader(new LinearGradient(0, 0, w, h,
                new int[]{Color.rgb(5, 10, 17), Color.rgb(18, 22, 32), Color.rgb(5, 8, 13)},
                null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        if (mascot != null) {
            float imageW = w * 0.57f;
            float imageH = h * 0.96f;
            RectF dst = new RectF(w - imageW, h * 0.02f, w, h * 0.98f);
            paint.setAlpha(255);
            canvas.drawBitmap(mascot, null, dst, paint);
        } else {
            drawFallbackMascot(canvas, w, h);
        }

        paint.setShader(new LinearGradient(0, 0, w * 0.64f, 0,
                new int[]{Color.rgb(5, 9, 15), Color.argb(235, 5, 9, 15), Color.TRANSPARENT},
                null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w * 0.72f, h, paint);
        paint.setShader(null);

        paint.setColor(Color.rgb(74, 196, 205));
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(h * 0.027f);
        paint.setFakeBoldText(true);
        canvas.drawText("UM COMPLEXO. MIL SEGREDOS.", w * 0.075f, h * 0.20f, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(h * 0.105f);
        canvas.drawText("TOY", w * 0.07f, h * 0.34f, paint);
        canvas.drawText("FACTORY", w * 0.07f, h * 0.45f, paint);

        paint.setColor(Color.rgb(185, 197, 205));
        paint.setTextSize(h * 0.026f);
        paint.setFakeBoldText(false);
        canvas.drawText("O turno terminou. A fábrica ainda está acordada.", w * 0.075f, h * 0.52f, paint);

        startButton.set(w * 0.075f, h * 0.64f, w * 0.34f, h * 0.75f);
        paint.setColor(Color.rgb(28, 151, 164));
        canvas.drawRoundRect(startButton, 12f, 12f, paint);
        paint.setColor(Color.WHITE);
        paint.setTextSize(h * 0.032f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("NOVO JOGO", startButton.centerX(), startButton.centerY() + h * 0.011f, paint);

        continueButton.set(w * 0.075f, h * 0.79f, w * 0.34f, h * 0.88f);
        paint.setColor(Color.argb(150, 24, 32, 42));
        canvas.drawRoundRect(continueButton, 12f, 12f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        paint.setColor(Color.argb(180, 100, 180, 190));
        canvas.drawRoundRect(continueButton, 12f, 12f, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setTextSize(h * 0.027f);
        canvas.drawText("CONTINUAR", continueButton.centerX(), continueButton.centerY() + h * 0.009f, paint);

        paint.setTextAlign(Paint.Align.LEFT);
        paint.setFakeBoldText(false);
        paint.setColor(Color.argb(155, 180, 190, 200));
        paint.setTextSize(h * 0.018f);
        canvas.drawText("JAVA 17  •  OPENGL ES 3.0  •  FAN GAME", w * 0.075f, h * 0.95f, paint);
    }

    private void drawFallbackMascot(Canvas c, float w, float h) {
        float cx = w * 0.75f, cy = h * 0.49f;
        paint.setColor(Color.rgb(18, 78, 86));
        c.drawOval(cx - w*.16f, cy - h*.30f, cx + w*.16f, cy + h*.34f, paint);
        paint.setColor(Color.rgb(32, 135, 139));
        c.drawCircle(cx, cy - h*.12f, h*.22f, paint);
        paint.setColor(Color.rgb(8, 18, 24));
        c.drawCircle(cx - w*.065f, cy - h*.16f, h*.055f, paint);
        c.drawCircle(cx + w*.065f, cy - h*.16f, h*.055f, paint);
        paint.setColor(Color.rgb(240, 177, 75));
        c.drawCircle(cx - w*.065f, cy - h*.16f, h*.025f, paint);
        c.drawCircle(cx + w*.065f, cy - h*.16f, h*.025f, paint);
        paint.setColor(Color.rgb(190, 92, 57));
        c.drawRoundRect(cx - w*.09f, cy + h*.01f, cx + w*.09f, cy + h*.065f, 12f, 12f, paint);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float x = event.getX(), y = event.getY();
            if (startButton.contains(x, y) || continueButton.contains(x, y)) {
                if (onStart != null) onStart.run();
                return true;
            }
        }
        return true;
    }
}