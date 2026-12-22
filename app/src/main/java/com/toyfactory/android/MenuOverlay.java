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
    private enum Page { HOME, SETTINGS, CHAPTERS, EXTRAS }
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap prototypeArt;
    private final Runnable onContinue, onNewGame, onExit;
    private final SettingsListener settingsListener;
    private final SharedPreferences prefs;
    private final RectF[] hit = new RectF[6];
    private final RectF back = new RectF(), slider = new RectF();
    private Page page = Page.HOME;
    private float sensitivity;
    private boolean invertVertical;
    private int pressed = -1;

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
            c.drawBitmap(prototypeArt, null, new RectF(w * .43f, h * .015f, w * .99f, h * .99f), p);
        }
        p.setShader(new LinearGradient(0, 0, w * .78f, 0,
                new int[]{Color.rgb(4, 8, 13), Color.argb(245, 4, 8, 13),
                        Color.argb(170, 4, 8, 13), Color.TRANSPARENT},
                new float[]{0f, .58f, .82f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w * .82f, h, p);
        p.setShader(null);

        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(true);
        p.setColor(Color.rgb(190, 132, 70));
        p.setTextSize(h * .026f);
        c.drawText("CAPÍTULO 1  /  A FÁBRICA", w * .075f, h * .16f, p);
        p.setColor(Color.WHITE);
        p.setTextSize(h * .080f);
        c.drawText("POPPY", w * .07f, h * .265f, p);
        c.drawText("PLAYTIME", w * .07f, h * .355f, p);
        p.setColor(Color.rgb(196, 145, 83));
        p.setTextSize(h * .042f);
        c.drawText("6", w * .075f, h * .414f, p);
        p.setFakeBoldText(false);
        p.setColor(Color.rgb(183, 194, 202));
        p.setTextSize(h * .020f);
        c.drawText("A fábrica nunca encerrou o expediente.", w * .075f, h * .465f, p);

        if (page == Page.HOME) drawHome(c, w, h);
        else if (page == Page.SETTINGS) drawSettings(c, w, h);
        else if (page == Page.CHAPTERS) drawChapters(c, w, h);
        else drawExtras(c, w, h);

        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(false);
        p.setColor(Color.argb(150, 180, 190, 198));
        p.setTextSize(h * .015f);
        c.drawText("FAN GAME  •  JAVA 17  •  OPENGL ES 3.0", w * .075f, h * .965f, p);
    }

    private void drawHome(Canvas c, float w, float h) {
        String[] labels = {"CONTINUAR", "NOVO JOGO", "CONFIGURAÇÕES", "CAPÍTULOS", "EXTRAS", "SAIR"};
        float top = h * .515f, bh = h * .056f, gap = h * .012f;
        for (int i = 0; i < labels.length; i++) {
            float y = top + i * (bh + gap);
            hit[i].set(w * .075f, y, w * .365f, y + bh);
            boolean primary = i == 0;
            p.setColor(primary ? Color.rgb(112, 75, 43) : Color.argb(175, 18, 27, 35));
            c.drawRoundRect(hit[i], 9, 9, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.5f);
            p.setColor(primary ? Color.rgb(204, 151, 87) : Color.argb(155, 115, 133, 143));
            c.drawRoundRect(hit[i], 9, 9, p);
            p.setStyle(Paint.Style.FILL);
            p.setTextAlign(Paint.Align.LEFT);
            p.setFakeBoldText(true);
            p.setTextSize(h * .025f);
            p.setColor(Color.WHITE);
            c.drawText(labels[i], hit[i].left + w * .025f, hit[i].centerY() + h * .009f, p);
            p.setTextAlign(Paint.Align.RIGHT);
            p.setColor(Color.rgb(190, 145, 91));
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
        p.setColor(Color.rgb(95, 66, 43));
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
        p.setColor(Color.rgb(196, 139, 76));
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

    private void drawChapters(Canvas c, float w, float h) {
        drawPanel(c, w, h, "CAPÍTULOS");
        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(true);
        p.setTextSize(h * .027f);
        p.setColor(Color.rgb(224, 190, 135));
        c.drawText("CAPÍTULO 1 — ALA MÉDICA", w * .49f, h * .34f, p);
        p.setFakeBoldText(false);
        p.setTextSize(h * .021f);
        p.setColor(Color.rgb(205, 215, 220));
        c.drawText("Disponível: início da campanha", w * .49f, h * .40f, p);
        c.drawText("Demais capítulos: ainda em desenvolvimento", w * .49f, h * .49f, p);
        c.drawText("O progresso será liberado conforme a campanha for criada.", w * .49f, h * .55f, p);
    }

    private void drawExtras(Canvas c, float w, float h) {
        drawPanel(c, w, h, "EXTRAS");
        p.setTextAlign(Paint.Align.LEFT);
        p.setFakeBoldText(false);
        p.setTextSize(h * .023f);
        p.setColor(Color.rgb(205, 215, 220));
        c.drawText("Arquivos encontrados: 0", w * .49f, h * .36f, p);
        c.drawText("Galeria de personagens: bloqueada", w * .49f, h * .44f, p);
        c.drawText("Registros e segredos serão adicionados à campanha.", w * .49f, h * .52f, p);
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
        float x = e.getX(), y = e.getY(), w = getWidth(), h = getHeight();
        if (page == Page.HOME) {
            for (int i = 0; i < 6; i++) if (hit[i].contains(x, y)) {
                if (i == 0 && onContinue != null) onContinue.run();
                else if (i == 1 && onNewGame != null) onNewGame.run();
                else if (i == 2) page = Page.SETTINGS;
                else if (i == 3) page = Page.CHAPTERS;
                else if (i == 4) page = Page.EXTRAS;
                else if (i == 5 && onExit != null) onExit.run();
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
