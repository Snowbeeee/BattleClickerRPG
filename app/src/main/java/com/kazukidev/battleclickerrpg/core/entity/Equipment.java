package com.kazukidev.battleclickerrpg.core.entity;

import com.kazukidev.battleclickerrpg.core.component.EquipmentSlot;
import com.kazukidev.battleclickerrpg.core.stats.EquipmentStats;
import com.kazukidev.battleclickerrpg.data.model.EquipmentDefModel;

public class Equipment {

    public final int id;
    public final String nombre;
    public final EquipmentSlot slot;
    public final EquipmentStats stats;
    public final String iconKey;

    public Equipment(EquipmentDefModel def) {
        this.id = def.id;
        this.nombre = def.nombre;
        this.slot = EquipmentSlot.valueOf(def.slot);
        this.iconKey = def.iconKey;

        this.stats = new EquipmentStats();
        stats.vidaMax = def.vidaMax;
        stats.manaMax = def.manaMax;
        stats.ataque = def.ataque;
        stats.defensa = def.defensa;
        stats.velAtaqueMs = def.velAtaque;
        stats.porcentajeCritico = def.critico;
        stats.danioCritico = def.danioCritico;
        stats.punteria = def.punteria;
        stats.esquiva = def.esquiva;
        stats.vidaRegen = def.vidaRegen;
        stats.manaRegen = def.manaRegen;
    }
}
