package com.kazukidev.battleclickerrpg.data.model;

public class FaseEquipmentDropModel {

    public final int faseId;
    public final int equipmentId;
    public final float probabilidad;

    public FaseEquipmentDropModel(
            int faseId,
            int equipmentId,
            float probabilidad
    ) {
        this.faseId = faseId;
        this.equipmentId = equipmentId;
        this.probabilidad = probabilidad;
    }
}
