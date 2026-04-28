package com.kazukidev.battleclickerrpg.data.model;

public class JugadorHabilidadModel {
    public final int jugadorId;
    public final int habilidadId;
    public final int nivel;

    public JugadorHabilidadModel(int jugadorId, int habilidadId, int nivel) {
        this.jugadorId = jugadorId;
        this.habilidadId = habilidadId;
        this.nivel = nivel;
    }
}
