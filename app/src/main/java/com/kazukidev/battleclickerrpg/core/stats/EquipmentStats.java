package com.kazukidev.battleclickerrpg.core.stats;

public class EquipmentStats {

    public int vidaMax = 0;
    public int manaMax = 0;
    public int ataque = 0;
    public int defensa = 0;
    public int velAtaqueMs = 0;
    public float porcentajeCritico = 0f;
    public float danioCritico = 0f;
    public float punteria = 0f;
    public float esquiva = 0f;

    public float vidaRegen = 0f;
    public float manaRegen = 0f;

    public void clear() {
        vidaMax = manaMax = ataque = defensa = velAtaqueMs = 0;
        porcentajeCritico = danioCritico = punteria = esquiva = 0f;
        vidaRegen = manaRegen = 0f;
    }
}