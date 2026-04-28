package com.kazukidev.battleclickerrpg.data.model;

public class HabilidadDefModel {
    public final int id;
    public final String nombre;
    public final String tipo;
    public final long duracionMs;
    public final long cooldownMs;
    public final boolean esArea;

    public final String animKey;
    public final String soundKey;
    public final int manaCost;
    public final String iconKey;
    public final int precio;



    public HabilidadDefModel(
            int id,
            String nombre,
            String tipo,
            long duracionMs,
            long cooldownMs,
            boolean esArea,
            String animKey,
            String soundKey,
            int manaCost,
            String iconKey,
            int precio
    ) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.duracionMs = duracionMs;
        this.cooldownMs = cooldownMs;
        this.esArea = esArea;
        this.animKey = animKey;
        this.soundKey = soundKey;
        this.manaCost = manaCost;
        this.iconKey = iconKey;
        this.precio = precio;
    }
}
