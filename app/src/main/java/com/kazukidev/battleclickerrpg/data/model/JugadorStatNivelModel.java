package com.kazukidev.battleclickerrpg.data.model;

public class JugadorStatNivelModel {
    public final int jugadorId;
    public final int ataqueNivel;
    public final int defensaNivel;
    public final int velocidadAtaqueNivel;


    public JugadorStatNivelModel(int jugadorId, int ataqueNivel, int defensaNivel, int velocidadAtaqueNivel) {
        this.jugadorId = jugadorId;
        this.ataqueNivel = ataqueNivel;
        this.defensaNivel = defensaNivel;
        this.velocidadAtaqueNivel = velocidadAtaqueNivel;
    }
}
