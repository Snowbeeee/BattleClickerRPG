package com.kazukidev.battleclickerrpg.core.entity;

public class Habilidad {

    public final int id;
    public final String nombre;
    public final String tipo; // DAÑO, DEBUFF, CURACION
    public final int valor;
    public final long duracionMs;
    public final long cooldownMs;
    public final boolean esArea;
    public final String animKey;
    public final String soundKey;
    public final int manaCost;

    private final int cooldownTicksBase;

    // ====== ESTADO EN COMBATE ======
    private int cooldownTicksRestantes = 0;
    private int cooldownTicksMax;

    private static final int TICK_MS = 100; //Mismo cd que el ticksystem

    public Habilidad(
            int id,
            String nombre,
            String tipo,
            int valor,
            long duracionMs,
            long cooldownMs,
            boolean esArea,
            String animKey,
            String soundKey,
            int manaCost
    ) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.valor = valor;
        this.duracionMs = duracionMs;
        this.cooldownMs = cooldownMs;
        this.esArea = esArea;
        this.animKey = animKey;
        this.soundKey = soundKey;
        this.manaCost = manaCost;

        this.cooldownTicksBase = (int) Math.ceil(cooldownMs / (float) TICK_MS);
        this.cooldownTicksMax = cooldownTicksBase;
    }

    // ======================
    // TICK
    // ======================
    public void onTick() {
        if (cooldownTicksRestantes > 0) {
            cooldownTicksRestantes--;
        }
    }

    // ======================
    // ESTADO
    // ======================
    public boolean estaEnCooldown() {
        return cooldownTicksRestantes > 0;
    }

    public void activar() {
        cooldownTicksMax = cooldownTicksBase;
        cooldownTicksRestantes = cooldownTicksBase;
    }

    public void activarConReduccion(int reduccionSegundos) {

        int reduccionTicks = (int) Math.ceil((reduccionSegundos * 1000f) / TICK_MS);

        int cooldownFinal = Math.max(
                1,
                cooldownTicksBase - reduccionTicks
        );

        cooldownTicksMax = cooldownFinal;
        cooldownTicksRestantes = cooldownFinal;
    }

    public float getCooldownRatio() {
        if (cooldownTicksMax == 0) return 1f;
        return 1f - (cooldownTicksRestantes / (float) cooldownTicksMax);
    }

    public int getCooldownTicksRestantes() {
        return cooldownTicksRestantes;
    }
}