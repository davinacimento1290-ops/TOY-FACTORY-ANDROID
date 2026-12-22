package com.toyfactory.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

public final class HudOverlay extends View {
    private final GameRenderer renderer;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public HudOverlay(Context context, GameRenderer renderer) {
        super(context);
        this.renderer = renderer;
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        setFocusable(false);
        setClickable(false);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();

        // Minimal crosshair
        paint.setColor(Color.argb(220, 225, 235, 235));
        paint.setStrokeWidth(2.2f);
        float cx = w * 0.5f, cy = h * 0.48f;
        canvas.drawLine(cx - 8, cy, cx - 3, cy, paint);
        canvas.drawLine(cx + 3, cy, cx + 8, cy, paint);
        canvas.drawLine(cx, cy - 8, cx, cy - 3, paint);
        canvas.drawLine(cx, cy + 3, cx, cy + 8, paint);

        // Contextual subtitle: only appears during a transmission/event
        String subtitle = renderer.getSubtitle();
        if (!subtitle.isEmpty()) {
            float boxW = Math.min(w * 0.82f, 850f);
            RectF box = new RectF((w - boxW) / 2f, h * 0.79f,
                    (w + boxW) / 2f, h * 0.91f);
            paint.setColor(Color.argb(190, 5, 10, 13));
            canvas.drawRoundRect(box, 12f, 12f, paint);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(Math.max(15f, h * 0.026f));
            canvas.drawText(subtitle, w / 2f, h * 0.86f, paint);
        }

        // Objective briefly appears, then disappears to preserve exploration
        String objective = renderer.getObjective();
        if (!objective.isEmpty()) {
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(Math.max(17f, h * 0.031f));
            paint.setColor(Color.argb(235, 224, 232, 224));
            canvas.drawText(objective, w / 2f, h * 0.16f, paint);
            paint.setColor(Color.argb(160, 100, 190, 180));
            paint.setStrokeWidth(2f);
            canvas.drawLine(w * 0.36f, h * 0.19f, w * 0.64f, h * 0.19f, paint);
        }

        // Interaction hint, without directional arrows or permanent objective markers
        paint.setTextAlign(Paint.Align.RIGHT);
        paint.setTextSize(Math.max(12f, h * 0.021f));
        paint.setColor(Color.argb(175, 220, 230, 230));
        canvas.drawText("TOQUE AQUI PARA INTERAGIR", w - 28f, h - 28f, paint);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setColor(Color.argb(150, 205, 215, 215));
        canvas.drawText("MOVER", 28f, h - 28f, paint);

        postInvalidateDelayed(50L);
    }
}
