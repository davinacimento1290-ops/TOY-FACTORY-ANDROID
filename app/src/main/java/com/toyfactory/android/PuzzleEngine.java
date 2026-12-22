package com.toyfactory.android;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

/**
 * Stateful factory puzzle controller.
 * Each stage has its own rules; no musical-memory sequence is used.
 * Progress is persisted only after a mechanism is physically completed.
 */
public final class PuzzleEngine {
    private static final String PREFS = "toy_factory_progress";
    private static final String KEY_STAGE = "factory_stage";
    private static final String KEY_BATTERY = "battery_installed";
    private static final String KEY_PRESSURE = "pressure_completed";
    private static final String KEY_LEVERS = "levers_completed";
    private static final String KEY_VALVES = "valves_completed";
    private static final String KEY_GEARS = "gears_completed";
    private static final String KEY_THERMAL = "thermal_completed";
    private static final String KEY_CONVEYOR = "conveyor_completed";

    private static final int STAGES = 8;
    private static final int[] CIRCUIT_ROUTE = {0, 2, 4, 3};
    private static final int[] VALVE_TARGET = {1, 3, 0, 2};
    private static final int[] GEAR_TARGET = {2, 0, 3};
    private static final boolean[] LEVER_TARGET = {true, false, true, true};
    private static final boolean[] CONVEYOR_TARGET = {true, false, true, false};

    private final SharedPreferences prefs;
    private int stage;
    private int progress;
    private boolean active;
    private boolean batteryHeld;
    private boolean batteryInstalled;
    private boolean pressureLocked;
    private boolean pressureRunning;
    private float pressure;
    private long pressureEndsAt;
    private final boolean[] levers = new boolean[4];
    private final int[] valves = new int[4];
    private final boolean[] conveyor = new boolean[4];
    private final int[] gears = new int[3];
    private boolean hotPart;
    private boolean coldPart;
    private String feedback = "Aproxime-se do mecanismo e interaja.";

    public PuzzleEngine(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        stage = clamp(prefs.getInt(KEY_STAGE, 0), 0, STAGES);
        batteryInstalled = prefs.getBoolean(KEY_BATTERY, false);
        pressureLocked = prefs.getBoolean(KEY_PRESSURE, false);
        pressureRunning = false;
        if (stage >= 2) pressureLocked = true;
    }

    public synchronized void open() {
        if (stage >= STAGES) {
            active = false;
            feedback = "Todos os sistemas foram estabilizados. A passagem está liberada.";
            return;
        }
        active = true;
        progress = 0;
        feedback = instructionForStage();
        if (stage == 1) batteryHeld = false;
        if (stage == 2) {
            pressure = 0f;
            pressureRunning = false;
            pressureEndsAt = 0L;
        }
    }

    public synchronized void close() { active = false; }

    /** Advances timed machinery. Call once per renderer frame. */
    public synchronized void update() {
        if (pressureRunning && SystemClock.elapsedRealtime() >= pressureEndsAt) {
            pressureRunning = false;
            pressureLocked = false;
            pressure = 0f;
            feedback = "A pressão acabou. O tanque despressurizou; tente novamente.";
        }
    }

    /** Dispatches a real world target hit through the equipped GrabPack module. */
    public synchronized boolean interactTarget(int targetId, int toolId) {
        if (!active || stage >= STAGES) return false;
        int requiredTool;
        switch (stage) {
            case 0: requiredTool = 4; break; // electrical conductor hand
            case 1: requiredTool = 0; break; // yellow battery hand
            case 2: requiredTool = 1; break; // pneumatic pressure hand
            case 3: requiredTool = 1; break; // pressure hand for industrial levers
            case 4: requiredTool = 1; break; // pressure hand for valves
            case 5: requiredTool = 0; break; // yellow mechanical grip
            case 6: requiredTool = targetId == 0 ? 3 : 2; break; // fire / ice
            case 7: requiredTool = 1; break; // pressure hand for diverters
            default: return false;
        }
        if (toolId != requiredTool) {
            feedback = "Módulo incompatível. Selecione a mão correta do GrabPack.";
            return false;
        }
        return tap(targetId);
    }

    public synchronized boolean tap(int option) {
        update();
        if (!active || stage >= STAGES || option < 0 || option >= getOptionCount()) return false;
        switch (stage) {
            case 0: return tapCircuit(option);
            case 1: return tapBattery(option);
            case 2: return tapPressure(option);
            case 3: return tapLevers(option);
            case 4: return tapValves(option);
            case 5: return tapGears(option);
            case 6: return tapThermal(option);
            case 7: return tapConveyor(option);
            default: return false;
        }
    }

    private boolean tapCircuit(int option) {
        if (option == CIRCUIT_ROUTE[progress]) {
            progress++;
            feedback = "Contato confirmado. Continue conduzindo a energia.";
            if (progress == CIRCUIT_ROUTE.length) completeStage();
            return true;
        }
        progress = 0;
        feedback = "A conexão foi interrompida. Refaça o caminho pelos postes.";
        return false;
    }

    private boolean tapBattery(int option) {
        if (option == 0) {
            if (batteryInstalled) {
                feedback = "O encaixe já está alimentado.";
                return false;
            }
            batteryHeld = true;
            feedback = "Bateria recolhida. Leve-a até o receptáculo.";
            return true;
        }
        if (option == 1) {
            if (!batteryHeld) {
                feedback = "O receptáculo está vazio. Primeiro encontre a bateria.";
                return false;
            }
            batteryHeld = false;
            batteryInstalled = true;
            prefs.edit().putBoolean(KEY_BATTERY, true).apply();
            feedback = "Bateria encaixada. Alimentação estabilizada.";
            completeStage();
            return true;
        }
        feedback = "Esse comando não serve para o encaixe.";
        return false;
    }

    private boolean tapPressure(int option) {
        if (option == 0) {
            if (pressureLocked) {
                feedback = "A válvula principal já está travada.";
                return false;
            }
            pressure = Math.min(100f, pressure + 18f);
            feedback = "Pressão: " + Math.round(pressure) + "%. Mantenha o medidor na faixa verde.";
            return true;
        }
        if (option == 1) {
            if (pressure < 65f || pressure > 88f) {
                feedback = "Pressão fora da faixa segura. Ajuste antes de travar a alavanca.";
                return false;
            }
            pressureLocked = true;
            pressureRunning = true;
            pressureEndsAt = SystemClock.elapsedRealtime() + 12000L;
            feedback = "Válvula travada! A máquina ficará ativa por 12 segundos.";
            return true;
        }
        if (option == 2) {
            if (!pressureRunning || SystemClock.elapsedRealtime() >= pressureEndsAt) {
                feedback = "A máquina não está recebendo pressão.";
                return false;
            }
            long remaining = pressureEndsAt - SystemClock.elapsedRealtime();
            if (remaining > 0L) {
                pressureRunning = false;
                prefs.edit().putBoolean(KEY_PRESSURE, true).apply();
                feedback = "Pressão aproveitada. Mecanismo concluído.";
                completeStage();
                return true;
            }
        }
        return false;
    }

    private boolean tapLevers(int option) {
        levers[option] = !levers[option];
        int correct = 0;
        for (int i = 0; i < levers.length; i++) if (levers[i] == LEVER_TARGET[i]) correct++;
        feedback = "Alavancas alinhadas: " + correct + "/4.";
        if (correct == 4) {
            saveBooleans(KEY_LEVERS, levers);
            completeStage();
        }
        return true;
    }

    private boolean tapValves(int option) {
        valves[option] = (valves[option] + 1) % 4;
        int correct = 0;
        for (int i = 0; i < valves.length; i++) if (valves[i] == VALVE_TARGET[i]) correct++;
        feedback = "Fluxo direcionado: " + correct + "/4 válvulas.";
        if (correct == 4) {
            saveInts(KEY_VALVES, valves);
            completeStage();
        }
        return true;
    }

    private boolean tapGears(int option) {
        gears[option] = (gears[option] + 1) % 4;
        int correct = 0;
        for (int i = 0; i < gears.length; i++) if (gears[i] == GEAR_TARGET[i]) correct++;
        feedback = "Engrenagens sincronizadas: " + correct + "/3.";
        if (correct == 3) {
            saveInts(KEY_GEARS, gears);
            completeStage();
        }
        return true;
    }

    private boolean tapThermal(int option) {
        if (option == 0) {
            hotPart = true;
            feedback = "Componente aquecido. O bloqueio térmico foi removido.";
        } else if (option == 1) {
            coldPart = true;
            feedback = "Componente resfriado. O circuito térmico foi estabilizado.";
        }
        if (hotPart && coldPart) {
            prefs.edit().putBoolean(KEY_THERMAL, true).apply();
            completeStage();
        }
        return true;
    }

    private boolean tapConveyor(int option) {
        conveyor[option] = !conveyor[option];
        int correct = 0;
        for (int i = 0; i < conveyor.length; i++) if (conveyor[i] == CONVEYOR_TARGET[i]) correct++;
        feedback = "Desvios configurados: " + correct + "/4.";
        if (correct == 4) {
            saveBooleans(KEY_CONVEYOR, conveyor);
            completeStage();
        }
        return true;
    }

    private void completeStage() {
        stage = Math.min(STAGES, stage + 1);
        progress = 0;
        prefs.edit().putInt(KEY_STAGE, stage).apply();
        if (stage >= STAGES) {
            active = false;
            feedback = "SISTEMAS RESTAURADOS — ACESSO LIBERADO";
        } else {
            feedback = "Mecanismo concluído. O próximo setor pode ser explorado.";
        }
    }

    public synchronized void resetProgress() {
        stage = 0;
        progress = 0;
        active = false;
        batteryHeld = false;
        batteryInstalled = false;
        pressureLocked = false;
        pressureRunning = false;
        pressure = 0f;
        hotPart = false;
        coldPart = false;
        for (int i = 0; i < 4; i++) {
            levers[i] = false;
            valves[i] = 0;
            conveyor[i] = false;
        }
        for (int i = 0; i < gears.length; i++) gears[i] = 0;
        feedback = "Campanha reiniciada.";
        prefs.edit().clear().apply();
    }

    public synchronized boolean isActive() { return active; }
    public synchronized boolean isSolved() { return stage >= STAGES; }
    public synchronized int getStage() { return stage; }
    public synchronized boolean isBatteryHeld() { return batteryHeld; }
    public synchronized int getPressurePercent() { return Math.round(pressure); }
    public synchronized int getProgress() { return progress; }
    public synchronized int getTargetLength() {
        if (stage == 0) return CIRCUIT_ROUTE.length;
        if (stage == 2) return 3;
        if (stage == 3 || stage == 4 || stage == 7) return 4;
        if (stage == 5) return 3;
        return 2;
    }
    public synchronized int getOptionCount() {
        if (stage >= STAGES) return 0;
        if (stage == 1) return 2;
        if (stage == 2) return 3;
        if (stage == 3 || stage == 4 || stage == 7) return 4;
        if (stage == 5) return 3;
        if (stage == 6) return 2;
        return 5;
    }
    public synchronized String getTitle() {
        String[] titles = {"CIRCUITO DOS POSTES", "BATERIA E RECEPTÁCULO", "TANQUE DE PRESSÃO",
                "ALAVANCAS INDUSTRIAIS", "DISTRIBUIÇÃO DE GÁS", "SINCRONIA DE ENGRENAGENS",
                "CONTROLE TÉRMICO", "DESVIOS DA ESTEIRA"};
        return stage >= STAGES ? "SISTEMA ESTABILIZADO" : titles[stage];
    }
    public synchronized String getInstruction() {
        return stage >= STAGES ? "A passagem foi liberada." : instructionForStage();
    }
    private String instructionForStage() {
        String[] instructions = {
                "Conduza a energia pelos postes até o receptor, sem perder a conexão.",
                "Retire a bateria do suporte e encaixe-a no receptáculo correto.",
                "Bombeie até a faixa verde, trave a válvula e use a pressão antes que acabe.",
                "Ajuste as alavancas para alinhar o mecanismo industrial.",
                "Gire as válvulas para direcionar o fluxo até o reservatório.",
                "Gire as engrenagens até os dentes se encaixarem.",
                "Use calor e frio nos componentes compatíveis.",
                "Configure os desvios para liberar a esteira."
        };
        return stage >= STAGES ? "Sistema concluído." : instructions[stage];
    }
    public synchronized String getFeedback() {
        update();
        if (stage == 2 && pressureRunning) {
            long left = Math.max(0L, pressureEndsAt - SystemClock.elapsedRealtime());
            return feedback + "  TEMPO: " + (left / 1000f) + "s";
        }
        if (stage == 2 && !pressureLocked) return feedback + "  MEDIDOR: " + Math.round(pressure) + "%";
        return feedback;
    }
    public synchronized String getProgressText() {
        return stage >= STAGES ? STAGES + " / " + STAGES + " SISTEMAS" : (stage + 1) + " / " + STAGES + " SISTEMAS";
    }
    public synchronized String getOptionLabel(int i) {
        if (i < 0 || i >= getOptionCount()) return "";
        switch (stage) {
            case 0: return "POSTE " + (i + 1);
            case 1: return i == 0 ? (batteryHeld ? "BATERIA NA MÃO" : "RETIRAR BATERIA") : "ENCAIXAR";
            case 2: return i == 0 ? "BOMBEAR" : i == 1 ? "TRAVAR VÁLVULA" : "ACIONAR MÁQUINA";
            case 3: return "ALAVANCA " + (i + 1) + (levers[i] ? "  LIGADA" : "  DESLIGADA");
            case 4: return "VÁLVULA " + (i + 1) + "  " + valves[i];
            case 5: return "ENGRENAGEM " + (i + 1) + "  " + gears[i];
            case 6: return i == 0 ? "AQUECER" : "RESFRIAR";
            case 7: return "DESVIO " + (char)('A' + i) + (conveyor[i] ? "  LIGADO" : "  DESLIGADO");
            default: return "";
        }
    }

    private void saveBooleans(String key, boolean[] values) {
        SharedPreferences.Editor e = prefs.edit();
        for (int i = 0; i < values.length; i++) e.putBoolean(key + "_" + i, values[i]);
        e.apply();
    }
    private void loadBooleans(String key, boolean[] values, boolean[] defaults) {
        for (int i = 0; i < values.length; i++) values[i] = prefs.getBoolean(key + "_" + i, defaults[i]);
    }
    private void saveInts(String key, int[] values) {
        SharedPreferences.Editor e = prefs.edit();
        for (int i = 0; i < values.length; i++) e.putInt(key + "_" + i, values[i]);
        e.apply();
    }
    private void loadInts(String key, int[] values, int[] defaults) {
        for (int i = 0; i < values.length; i++) values[i] = prefs.getInt(key + "_" + i, defaults[i]);
    }
    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
}
