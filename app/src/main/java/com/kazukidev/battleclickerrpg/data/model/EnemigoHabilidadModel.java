package com.kazukidev.battleclickerrpg.data.model;

public class EnemigoHabilidadModel {

    public final int id;
    public final int enemigoId;
    public final int habilidadId;

    public EnemigoHabilidadModel(
            int id,
            int enemigoId,
            int habilidadId
    ) {
        this.id = id;
        this.enemigoId = enemigoId;
        this.habilidadId = habilidadId;
    }
}
