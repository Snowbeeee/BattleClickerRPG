package com.kazukidev.battleclickerrpg.data.model;

public class EquipmentDefModel {

    public final int id;
    public final String nombre;
    public final String slot;
    public final String iconKey;

    public final int vidaMax;
    public final int manaMax;
    public final int ataque;
    public final int defensa;
    public final int velAtaque;

    public final float critico;
    public final float danioCritico;
    public final float punteria;
    public final float esquiva;
    public final float vidaRegen;
    public final float manaRegen;

    public EquipmentDefModel(
            int id,
            String nombre,
            String slot,
            String iconKey,
            int vidaMax,
            int manaMax,
            int ataque,
            int defensa,
            int velAtaque,
            float critico,
            float danioCritico,
            float punteria,
            float esquiva,
            float vidaRegen,
            float manaRegen
    ) {
        this.id = id;
        this.nombre = nombre;
        this.slot = slot;
        this.iconKey = iconKey;
        this.vidaMax = vidaMax;
        this.manaMax = manaMax;
        this.ataque = ataque;
        this.defensa = defensa;
        this.velAtaque = velAtaque;
        this.critico = critico;
        this.danioCritico = danioCritico;
        this.punteria = punteria;
        this.esquiva = esquiva;
        this.vidaRegen = vidaRegen;
        this.manaRegen = manaRegen;
    }
}
