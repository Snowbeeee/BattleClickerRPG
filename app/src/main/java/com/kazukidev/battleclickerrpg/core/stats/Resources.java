package com.kazukidev.battleclickerrpg.core.stats;

import com.kazukidev.battleclickerrpg.core.component.StatsComponent;

public class Resources {

    private static final float SECONDS_PER_TICK = 0.1f; // 100 ms
    private int vidaActual;
    private int manaActual;

    private float vidaRegenAcumulada = 0f;
    private float manaRegenAcumulada = 0f;

    private long lastRegenTime;


    public Resources(int vidaMax, int manaMax) {
        this.vidaActual = vidaMax;
        this.manaActual = manaMax;
        this.lastRegenTime = System.currentTimeMillis();
    }


    // ======================
    // UPDATE (REGEN)
    // ======================
    public void onTick(StatsComponent stats) {

        // acumular regeneración fraccional
        vidaRegenAcumulada += stats.getVidaRegenFinal() * SECONDS_PER_TICK;
        manaRegenAcumulada += stats.getManaRegenFinal() * SECONDS_PER_TICK;

        int vidaEntera = (int) vidaRegenAcumulada;
        int manaEntera = (int) manaRegenAcumulada;

        if (vidaEntera > 0) {
            vidaActual = Math.min(
                    stats.getVidaMaxFinal(),
                    vidaActual + vidaEntera
            );
            vidaRegenAcumulada -= vidaEntera;
        }

        if (manaEntera > 0) {
            manaActual = Math.min(
                    stats.getManaMaxFinal(),
                    manaActual + manaEntera
            );
            manaRegenAcumulada -= manaEntera;
        }
    }

    public void recibirDanio(int dmg) {
        vidaActual = Math.max(0, vidaActual - dmg);
    }

    public boolean estaMuerto() {
        return vidaActual <= 0;
    }

    public int getVidaActual() {
        return vidaActual;
    }

    public int getManaActual() {
        return manaActual;
    }
    public void setVidaActual(int vidaActual) {
        this.vidaActual = Math.max(0, vidaActual);
    }

    public void setManaActual(int manaActual) {
        this.manaActual = Math.max(0, manaActual);
    }

    public void curar(int cantidad, int vidaMaxFinal) {
        vidaActual = Math.min(vidaMaxFinal, vidaActual + cantidad);
    }

    public void curarPorcentaje(int porcentaje, int vidaMaxFinal) {
        if (porcentaje <= 0) return;

        int cantidadCuracion = (vidaMaxFinal * porcentaje) / 100;
        vidaActual = Math.min(vidaMaxFinal, vidaActual + cantidadCuracion);
    }

    // ======================
    // MANÁ
    // ======================
    public boolean gastarMana(int cantidad) {
        if (cantidad <= 0) return true;

        if (manaActual < cantidad) {
            return false;
        }

        manaActual -= cantidad;
        return true;
    }

    public void recuperarMana(int cantidad, int manaMaxFinal) {
        manaActual = Math.min(manaMaxFinal, manaActual + cantidad);
    }
}