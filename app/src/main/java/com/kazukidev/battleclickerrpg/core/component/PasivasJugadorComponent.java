package com.kazukidev.battleclickerrpg.core.component;

public class PasivasJugadorComponent {

    // ======================
    // NIVELES (estado)
    // ======================
    private int autoAreaNivel;
    private int dobleGolpeNivel;
    private int reduccionCdNivel;
    private int reduccionManaNivel;

    // ======================
    // CONSTRUCTOR
    // ======================
    public PasivasJugadorComponent(
            int autoAreaNivel,
            int dobleGolpeNivel,
            int reduccionCdNivel,
            int reduccionManaNivel
    ) {
        this.autoAreaNivel = autoAreaNivel;
        this.dobleGolpeNivel = dobleGolpeNivel;
        this.reduccionCdNivel = reduccionCdNivel;
        this.reduccionManaNivel = reduccionManaNivel;
    }

    // ======================
    // GETTERS DE NIVELES
    // ======================
    public int getAutoAreaNivel() {
        return autoAreaNivel;
    }

    public int getDobleGolpeNivel() {
        return dobleGolpeNivel;
    }

    public int getReduccionCdNivel() {
        return reduccionCdNivel;
    }

    public int getReduccionManaNivel() {
        return reduccionManaNivel;
    }

    // ======================
    // EFECTOS CALCULADOS
    // ======================

    /** 0.0f – 1.0f */
    public float getAutoAreaMultiplier() {
        return autoAreaNivel * 0.2f;
    }

    /** 0.0f – 1.0f */
    public float getDobleGolpeChance() {
        return dobleGolpeNivel * 0.2f;
    }

    /** segundos */
    public int getCooldownReduction() {
        return reduccionCdNivel;
    }

    /** 0.0f – 0.5f */
    public float getManaReductionPercent() {
        return reduccionManaNivel * 0.1f;
    }

    // ======================
    // ACTUALIZACIÓN (cuando compras)
    // ======================
    public void subirAutoArea() {
        if (autoAreaNivel < 5) autoAreaNivel++;
    }

    public void subirDobleGolpe() {
        if (dobleGolpeNivel < 5) dobleGolpeNivel++;
    }

    public void subirReduccionCd() {
        if (reduccionCdNivel < 5) reduccionCdNivel++;
    }

    public void subirReduccionMana() {
        if (reduccionManaNivel < 5) reduccionManaNivel++;
    }

    public int calcularCosteManaFinal(int costeBase) {
        float reduccion = getManaReductionPercent();
        return Math.max(1, Math.round(costeBase * (1f - reduccion)));
    }
}
