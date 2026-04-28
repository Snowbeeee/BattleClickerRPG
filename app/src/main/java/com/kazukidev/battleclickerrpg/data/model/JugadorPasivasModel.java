package com.kazukidev.battleclickerrpg.data.model;

public class JugadorPasivasModel {

    private final int jugadorId;

    private int autoAreaNivel;
    private int dobleGolpeNivel;
    private int reduccionCdNivel;
    private int reduccionManaNivel;

    public JugadorPasivasModel(int jugadorId) {
        this.jugadorId = jugadorId;
    }

    // ======================
    // GETTERS
    // ======================
    public int getJugadorId() { return jugadorId; }
    public int getAutoAreaNivel() { return autoAreaNivel; }
    public int getDobleGolpeNivel() { return dobleGolpeNivel; }
    public int getReduccionCdNivel() { return reduccionCdNivel; }
    public int getReduccionManaNivel() { return reduccionManaNivel; }

    // ======================
    // SETTERS
    // ======================
    public void setAutoAreaNivel(int nivel) { this.autoAreaNivel = nivel; }
    public void setDobleGolpeNivel(int nivel) { this.dobleGolpeNivel = nivel; }
    public void setReduccionCdNivel(int nivel) { this.reduccionCdNivel = nivel; }
    public void setReduccionManaNivel(int nivel) { this.reduccionManaNivel = nivel; }
}
