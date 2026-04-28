package com.kazukidev.battleclickerrpg.data.model;

public class EnemigoStatsModel {

    public final int vidaMax;
    public final int manaMax;
    public final int ataque;
    public final int defensa;
    public final int velAtaqueMs;

    public final float critico;
    public final float danioCritico;
    public final float punteria;
    public final float esquiva;
    public final float vidaRegen;
    public final float manaRegen;

    public EnemigoStatsModel(
            int vidaMax,
            int manaMax,
            int ataque,
            int defensa,
            int velAtaqueMs,
            float critico,
            float danioCritico,
            float punteria,
            float esquiva,
            float vidaRegen,
            float manaRegen
    ) {
        this.vidaMax = vidaMax;
        this.manaMax = manaMax;
        this.ataque = ataque;
        this.defensa = defensa;
        this.velAtaqueMs = velAtaqueMs;
        this.critico = critico;
        this.danioCritico = danioCritico;
        this.punteria = punteria;
        this.esquiva = esquiva;
        this.vidaRegen = vidaRegen;
        this.manaRegen = manaRegen;
    }
}
