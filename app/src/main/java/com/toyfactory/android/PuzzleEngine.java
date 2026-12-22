package com.toyfactory.android;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Data-driven local puzzle progression. Each interaction is validated and persisted.
 * The sequence patterns are original to Toy Factory; the engine is independent of rendering.
 */
public final class PuzzleEngine {
    private static final String PREFS = "toy_factory_progress";
    private static final String KEY_STAGE = "puzzle_stage";
    private static final int[][] PATTERNS = {
            {0, 2, 4, 3},       // power routing
            {2, 0, 3, 1},       // memory relay
            {1, 2, 0},          // conveyor diverters
            {3, 1, 4, 2}        // treatment calibration
    };
    private static final String[] TITLES = {
            "RESTAURAR CIRCUITO",
            "RELÉ DE MEMÓRIA",
            "DESVIOS DA ESTEIRA",
            "CALIBRAÇÃO MÉDICA"
    };
    private static final String[] INSTRUCTIONS = {
            "Reproduza a rota indicada pelas luzes do painel.",
            "Repita a sequência de sinais sem inverter a ordem.",
            "Configure os desvios para liberar a linha correta.",
            "Ajuste os módulos para estabilizar o tratamento."
    };
    private final SharedPreferences preferences;
    private int stage;
    private int progress;
    private boolean active;
    private String feedback = "Aproxime-se do painel e interaja.";

    public PuzzleEngine(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        stage = Math.max(0, Math.min(4, preferences.getInt(KEY_STAGE, 0)));
    }

    public synchronized void open() {
        if (stage >= PATTERNS.length) {
            active = false;
            feedback = "Sistema estabilizado. A passagem está liberada.";
            return;
        }
        active = true;
        progress = 0;
        feedback = "Toque nos módulos na ordem correta.";
    }

    public synchronized void close() {
        active = false;
    }

    public synchronized boolean tap(int option) {
        if (!active || stage >= PATTERNS.length) return false;
        int count = getOptionCount();
        if (option < 0 || option >= count) return false;
        int[] pattern = PATTERNS[stage];
        if (option == pattern[progress]) {
            progress++;
            if (progress >= pattern.length) {
                stage++;
                preferences.edit().putInt(KEY_STAGE, stage).apply();
                progress = 0;
                if (stage >= PATTERNS.length) {
                    active = false;
                    feedback = "TRATAMENTO ESTABILIZADO — ACESSO LIBERADO";
                } else {
                    feedback = "Mecanismo concluído. Novo circuito identificado.";
                }
                return true;
            }
            feedback = "Conexão aceita. Continue.";
            return true;
        }
        progress = 0;
        feedback = "Sequência incorreta. O painel foi reiniciado.";
        return false;
    }

    public synchronized boolean isActive() { return active; }
    public synchronized boolean isSolved() { return stage >= PATTERNS.length; }
    public synchronized int getStage() { return stage; }
    public synchronized int getProgress() { return progress; }
    public synchronized int getTargetLength() {
        return stage >= PATTERNS.length ? 0 : PATTERNS[stage].length;
    }
    public synchronized int getOptionCount() {
        if (stage >= PATTERNS.length) return 0;
        return stage == 1 || stage == 2 ? 4 : 5;
    }
    public synchronized String getTitle() {
        return stage >= TITLES.length ? "SISTEMA ESTABILIZADO" : TITLES[stage];
    }
    public synchronized String getInstruction() {
        return stage >= INSTRUCTIONS.length
                ? "A porta médica foi liberada."
                : INSTRUCTIONS[stage];
    }
    public synchronized String getFeedback() { return feedback; }
    public synchronized String getProgressText() {
        return stage >= PATTERNS.length ? "4 / 4 SISTEMAS" : (stage + 1) + " / 4 SISTEMAS";
    }
    public synchronized String getOptionLabel(int index) {
        return index >= 0 && index < 5 ? String.valueOf((char) ('A' + index)) : "";
    }
    public synchronized void resetProgress() {
        stage = 0;
        progress = 0;
        active = false;
        feedback = "Progresso reiniciado.";
        preferences.edit().remove(KEY_STAGE).apply();
    }
}