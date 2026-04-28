package com.kazukidev.battleclickerrpg.data.model;

public class BaseStatsDefModel {

    public final float critico;
    public final float danioCritico;
    public final float punteria;
    public final float esquiva;
    public final float vidaRegen;
    public final float manaRegen;


    public BaseStatsDefModel(
            float critico,
            float danioCritico,
            float punteria,
            float esquiva,
            float vidaRegen,
            float manaRegen
    ) {
        this.critico = critico;
        this.danioCritico = danioCritico;
        this.punteria = punteria;
        this.esquiva = esquiva;
        this.vidaRegen = vidaRegen;
        this.manaRegen = manaRegen;
    }
}
