package com.toyfactory.android;

import android.content.Context;
import android.content.SharedPreferences;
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
    interface SettingsListener { void onChanged(float sensitivity, boolean invertVertical); }
    private enum Page { HOME, SETTINGS, EXTRAS }

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap prototypeArt;
    private final Runnable onContinue, onNewGame, onExit;
    private final SettingsListener settingsListener;
    private final SharedPreferences prefs;
    private final RectF[] hit = new RectF[5];
    private final RectF back = new RectF(), slider = new RectF();
    private Page page = Page.HOME;
    private float sensitivity;
    private boolean invertVertical;

    public MenuOverlay(Context c, Runnable resume, Runnable fresh,
                       SettingsListener listener, Runnable exit) {
        super(c);
        onContinue = resume;
        onNewGame = fresh;
        settingsListener = listener;
        onExit = exit;
        prefs = c.getSharedPreferences("toy_factory_menu", Context.MODE_PRIVATE);
        sensitivity = prefs.getFloat("look_sensitivity", 1.0f);
        invertVertical = prefs.getBoolean("invert_vertical", false);
        for (int i = 0; i < hit.length; i++) hit[i] = new RectF();
        int id = getResources().getIdentifier("menu_mascot", "drawable", c.getPackageName());
        Bitmap art = null;
        if (id != 0) art = BitmapFactory.decodeResource(getResources(), id);
        prototypeArt = art;
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        setClickable(true);
        applySettings();
    }

    private void applySettings() {
        if (settingsListener != null) settingsListener.onChanged(sensitivity, invertVertical);
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w = getWidth(), h = getHeight();
        p.setShader(new LinearGradient(0, 0, w, h,
                new int[]{Color.rgb(4, 8, 13), Color.rgb(17, 23, 30), Color.rgb(3, 6, 10)},
                null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        if (prototypeArt != null) {
            p.setAlpha(255);
            c.drawBitmap(prototypeArt, null, new RectF(w * .42f, h * .015f, w * 1.01f, h * .99f), p);
        }
        p.setShader(new LinearGradient(0, 0, w * .84f, 0,
                new int[]{Color.rgb(4, 8, 13), Color.argb(248, 4, 8, 13),
                        Color.argb(180, 4, 8, 13), Color.TRANSPARENT},
                new float[]{0f, .58f, .82f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w * .86f, h, p);
        p.setShader(null);

        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(true);
        p.setColor(Color.WHITE);
        p.setTextSize(h * .078f);
        c.drawText("POPPY", w * .065f, h * .19f, p);
        c.drawText("PLAYTIME", w * .065f, h * .275f, p);
        p.setColor(Color.rgb(196, 55, 48));
        p.setTextSize(h * .075f);
        c.drawText("6", w * .067f, h * .36f, p);
        p.setFakeBoldText(false);
        p.setColor(Color.rgb(190, 199, 204));
        p.setTextSize(h * .019f);
        c.drawText("A FÁBRICA AINDA NÃO DORMIU...", w * .07f, h * .425f, p);

        if (page == Page.HOME) drawHome(c, w, h);
        else if (page == Page.SETTINGS) drawSettings(c, w, h);
        else drawExtras(c, w, h);

        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(false);
        p.setColor(Color.argb(150, 180, 190, 198));
        p.setTextSize(h * .014f);
        c.drawText("FAN GAME  •  JAVA 17  •  OPENGL ES 3.0", w * .07f, h * .965f, p);
    }

    private void drawHome(Canvas c, float w, float h) {
        String[] labels = {"JOGAR", "CONTINUAR", "CONFIGURAÇÕES", "EXTRAS", "SAIR"};
        float top = h * .49f, bh = h * .066f, gap = h * .018f;
        for (int i = 0; i < labels.length; i++) {
            float y = top + i * (bh + gap);
            hit[i].set(w * .07f, y, w * .39f, y + bh);
            boolean primary = i == 0;
            p.setColor(primary ? Color.rgb(133, 40, 35) : Color.argb(190, 18, 27, 35));
            c.drawRoundRect(hit[i], 9, 9, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.5f);
            p.setColor(primary ? Color.rgb(220, 86, 70) : Color.argb(155, 115, 133, 143));
            c.drawRoundRect(hit[i], 9, 9, p);
            p.setStyle(Paint.Style.FILL);
            p.setTextAlign(Paint.Align.LEFT);
            p.setFakeBoldText(true);
            p.setTextSize(h * .026f);
            p.setColor(Color.WHITE);
            c.drawText(labels[i], hit[i].left + w * .025f, hit[i].centerY() + h * .009f, p);
            p.setTextAlign(Paint.Align.RIGHT);
            p.setColor(Color.rgb(210, 91, 76));
            c.drawText("›", hit[i].right - w * .018f, hit[i].centerY() + h * .015f, p);
        }
    }

    private void drawPanel(Canvas c, float w, float h, String title) {
        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(true);
        p.setColor(Color.WHITE);
        p.setTextSize(h * .045f);
        c.drawText(title, w * .49f, h * .22f, p);
        back.set(w * .49f, h * .78f, w * .68f, h * .87f);
        p.setColor(Color.rgb(125, 43, 37));
        c.drawRoundRect(back, 9, 9, p);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(h * .024f);
        p.setColor(Color.WHITE);
        c.drawText("VOLTAR", back.centerX(), back.centerY() + h * .008f, p);
    }

    private void drawSettings(Canvas c, float w, float h) {
        drawPanel(c, w, h, "CONFIGURAÇÕES");
        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(false);
        p.setColor(Color.rgb(205, 214, 218));
        p.setTextSize(h * .026f);
        c.drawText("Sensibilidade da câmera", w * .49f, h * .34f, p);
        slider.set(w * .49f, h * .39f, w * .84f, h * .43f);
        p.setColor(Color.rgb(45, 58, 67));
        c.drawRoundRect(slider, 8, 8, p);
        float knobX = slider.left + (sensitivity - .5f) / 1.5f * slider.width();
        p.setColor(Color.rgb(196, 65, 54));
        c.drawRoundRect(new RectF(slider.left, slider.top, knobX, slider.bottom), 8, 8, p);
        p.setColor(Color.WHITE);
        c.drawCircle(knobX, slider.centerY(), h * .018f, p);
        p.setTextSize(h * .021f);
        p.setColor(Color.rgb(178, 190, 197));
        c.drawText(String.format(java.util.Locale.US, "%.1fx", sensitivity), w * .85f, h * .42f, p);
        hit[0].set(w * .49f, h * .49f, w * .84f, h * .59f);
        p.setColor(Color.argb(190, 20, 31, 39));
        c.drawRoundRect(hit[0], 8, 8, p);
        p.setColor(Color.WHITE);
        p.setTextSize(h * .023f);
        c.drawText("Inverter câmera vertical: " + (invertVertical ? "SIM" : "NÃO"), hit[0].left + 12, hit[0].centerY() + h * .008f, p);
        p.setColor(Color.rgb(169, 184, 192));
        p.setTextSize(h * .017f);
        c.drawText("As alterações são salvas automaticamente.", w * .49f, h * .68f, p);
    }

    private void drawExtras(Canvas c, float w, float h) {
        drawPanel(c, w, h, "EXTRAS");
        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(false);
        p.setTextSize(h * .023f);
        p.setColor(Color.rgb(205, 215, 220));
        c.drawText("Arquivos encontrados: 0", w * .49f, h * .36f, p);
        c.drawText("Registros e segredos descobertos durante a campanha.", w * .49f, h * .44f, p);
    }

    private void saveSettings() {
        prefs.edit().putFloat("look_sensitivity", sensitivity)
                .putBoolean("invert_vertical", invertVertical).apply();
        applySettings();
        invalidate();
    }

    private void setSensitivity(float x) {
        float t = Math.max(0f, Math.min(1f, (x - slider.left) / Math.max(1f, slider.width())));
        sensitivity = .5f + 1.5f * t;
        saveSettings();
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getActionMasked() != MotionEvent.ACTION_UP) return true;
        float x = e.getX(), y = e.getY();
        if (page == Page.HOME) {
            for (int i = 0; i < 5; i++) if (hit[i].contains(x, y)) {
                if (i == 0 && onNewGame != null) onNewGame.run();
                else if (i == 1 && onContinue != null) onContinue.run();
                else if (i == 2) page = Page.SETTINGS;
                else if (i == 3) page = Page.EXTRAS;
                else if (i == 4 && onExit != null) onExit.run();
                invalidate();
                return true;
            }
        } else {
            if (page == Page.SETTINGS && slider.contains(x, y)) { setSensitivity(x); return true; }
            if (page == Page.SETTINGS && hit[0].contains(x, y)) {
                invertVertical = !invertVertical; saveSettings(); return true;
            }
            if (back.contains(x, y)) { page = Page.HOME; invalidate(); return true; }
        }
        return true;
    }

    public float getSensitivity() { return sensitivity; }
    public boolean isInvertVertical() { return invertVertical; }
}
