package com.kazukidev.battleclickerrpg.core.stats;

public class StatModifier {

    // ======================
    // DATOS DEL MODIFICADOR
    // ======================
    public final StatType stat;
    public final float valor;
    public final boolean porcentaje;
    public final long duracionMs;

    // ======================
    // CONFIG TICK
    // ======================
    private static final int TICK_MS = 100; // mismo tick que el juego

    // ======================
    // ESTADO EN COMBATE
    // ======================
    private final int duracionTicksMax;
    private int ticksRestantes;

    // ======================
    // CONSTRUCTOR (MISMA FIRMA)
    // ======================
    public StatModifier(
            StatType stat,
            float valor,
            boolean porcentaje,
            long duracionMs
    ) {
        this.stat = stat;
        this.valor = valor;
        this.porcentaje = porcentaje;
        this.duracionMs = duracionMs;

        if (duracionMs <= 0) {
            // buff permanente
            this.duracionTicksMax = -1;
            this.ticksRestantes = -1;
        } else {
            this.duracionTicksMax = (int) Math.ceil(duracionMs / (float) TICK_MS);
            this.ticksRestantes = duracionTicksMax;
        }
    }

    // ======================
    // TICK
    // ======================
    public void onTick() {
        if (ticksRestantes > 0) {
            ticksRestantes--;
        }
    }

    // ======================
    // ESTADO
    // ======================
    public boolean isExpired() {
        return duracionTicksMax > 0 && ticksRestantes <= 0;
    }

    public boolean isActive() {
        return duracionTicksMax < 0 || ticksRestantes > 0;
    }

    public int getRemainingTicks() {
        return ticksRestantes;
    }

    public int getRemainingSeconds() {
        if (duracionTicksMax < 0) return -1; // infinito
        return (int) Math.ceil(ticksRestantes * (TICK_MS / 1000f));
    }
}
