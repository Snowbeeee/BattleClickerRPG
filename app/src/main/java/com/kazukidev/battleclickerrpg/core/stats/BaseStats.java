package com.kazukidev.battleclickerrpg.core.stats;

public class BaseStats {

    public int vidaMax;
    public int manaMax;
    public int ataque;
    public int defensa;
    public int velAtaqueMs;
    public float porcentajeCritico;
    public float danioCritico;
    public float punteria;
    public float esquiva;
    public float vidaRegen;
    public float manaRegen;

    public BaseStats(
            int vidaMax,
            int manaMax,
            int ataque,
            int defensa,
            int velAtaqueMs,
            float porcentajeCritico,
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
        this.porcentajeCritico = porcentajeCritico;
        this.danioCritico = danioCritico;
        this.punteria = punteria;
        this.esquiva = esquiva;
        this.vidaRegen = vidaRegen;
        this.manaRegen = manaRegen;
    }
}