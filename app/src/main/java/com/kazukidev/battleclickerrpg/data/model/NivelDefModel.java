package com.kazukidev.battleclickerrpg.data.model;

public class NivelDefModel {
    public final int nivel;
    public final int expNecesaria;

    public final int vidaMax;
    public final int manaMax;

    public NivelDefModel(
            int nivel,
            int expNecesaria,
            int vidaMax,
            int manaMax
    ) {
        this.nivel = nivel;
        this.expNecesaria = expNecesaria;
        this.vidaMax = vidaMax;
        this.manaMax = manaMax;
    }
}