package com.kazukidev.battleclickerrpg.core.entity;

public class Item {

    // ======================
    // DATOS DE DEFINICIÓN
    // ======================
    public final int id;
    public final String nombre;
    public final String tipo;
    public final int valor;
    public final long duracionMs;
    public final long cooldownMs;
    public final String iconKey;
    public final String animKey;
    public final String soundKey;

    // ======================
    // CONFIG TICK
    // ======================
    private static final int TICK_MS = 100;

    // ======================
    // ESTADO EN PARTIDA
    // ======================
    private int cantidad;

    private final int cooldownTicksMax;
    private int cooldownTicksRestantes = 0;

    // ======================
    // CONSTRUCTOR (SIN CAMBIOS)
    // ======================
    public Item(
            int id,
            String nombre,
            String tipo,
            int valor,
            long duracionMs,
            long cooldownMs,
            String iconKey,
            String animKey,
            String soundKey,
            int cantidad
    ) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.valor = valor;
        this.duracionMs = duracionMs;
        this.cooldownMs = cooldownMs;
        this.iconKey = iconKey;
        this.animKey = animKey;
        this.soundKey = soundKey;
        this.cantidad = cantidad;
        this.cooldownTicksMax = (int) Math.ceil(cooldownMs / (float) TICK_MS);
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

    public void activarCooldown() {
        cooldownTicksRestantes = cooldownTicksMax;
    }

    public float getCooldownRatio() {
        if (cooldownTicksMax <= 0) return 1f;
        return 1f - (cooldownTicksRestantes / (float) cooldownTicksMax);
    }

    // ======================
    // CONSUMO
    // ======================
    public boolean seHaAgotado() {
        return cantidad <= 0;
    }

    public void reducirCantidad(int delta) {
        cantidad = Math.max(0, cantidad - delta);
    }

    // ======================
    // GETTERS
    // ======================
    public int getCantidad() {
        return cantidad;
    }
}
