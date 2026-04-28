package com.kazukidev.battleclickerrpg.data.model;

public class EnemigoDefModel {
    public final int id;
    public final String nombre;
    public final int nivel;
    public final String tipo;
    public final String spriteName;
    public final String soundBase;
    public final String tipoVelocidad;



    public EnemigoDefModel(
            int id,
            String nombre,
            int nivel,
            String tipo,
            String spriteName,
            String soundBase,
            String tipoVelocidad
    ) {
        this.id = id;
        this.nombre = nombre;
        this.nivel = nivel;
        this.tipo = tipo;
        this.spriteName = spriteName;
        this.soundBase = soundBase;
        this.tipoVelocidad = tipoVelocidad;
    }
}
