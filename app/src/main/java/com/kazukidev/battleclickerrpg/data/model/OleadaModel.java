package com.kazukidev.battleclickerrpg.data.model;

import java.util.List;

public class OleadaModel {

    public final int id;
    public final int orden;
    public final List<OleadaEnemigoModel> enemigos;

    public OleadaModel(int id, int orden, List<OleadaEnemigoModel> enemigos) {
        this.id = id;
        this.orden = orden;
        this.enemigos = enemigos;
    }
}