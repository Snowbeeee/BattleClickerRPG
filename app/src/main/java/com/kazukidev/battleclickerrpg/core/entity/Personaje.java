package com.kazukidev.battleclickerrpg.core.entity;

import com.kazukidev.battleclickerrpg.core.component.StatsComponent;

public abstract class Personaje {

    protected final StatsComponent stats;

    protected Personaje(StatsComponent stats) {
        this.stats = stats;
    }

    // ======================
    // UPDATE (buffs / debuffs)
    // ======================
    public void onTick() {
        stats.onTick();
    }

    // ======================
    // COMBATE
    // ======================
    public void recibirDanio(int dmg) {
        stats.recibirDanio(dmg);
    }

    public boolean estaMuerto() {
        return stats.estaMuerto();
    }

    // ======================
    // ACCESOS COMUNES
    // ======================
    public int getVidaActual() {
        return stats.getVidaActual();
    }

    public int getVidaMax() {
        return stats.getVidaMaxFinal();
    }

    public int getAtaque() {
        return stats.getAtaqueFinal();
    }

    public int getDefensa() {
        return stats.getDefensaFinal();
    }

    public int getVelAtaqueMs() {
        return stats.getVelAtaqueMsFinal();
    }

    public StatsComponent getStats() {
        return stats;
    }
}
