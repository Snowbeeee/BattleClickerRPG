package com.kazukidev.battleclickerrpg.data.model;

public class ItemDefModel {

    public final int id;
    public final String nombre;
    public final String tipo;
    public final int valor;
    public final int duracionMs;
    public final int cooldownMs;
    public final String iconKey;
    public final String animKey;
    public final String soundKey;
    public final int precio;

    public ItemDefModel(
            int id,
            String nombre,
            String tipo,
            int valor,
            int duracionMs,
            int cooldownMs,
            String iconKey,
            String animKey,
            String soundKey,
            int precio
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
        this.precio = precio;
    }
}
