package com.kazukidev.battleclickerrpg.data.model;

public class FaseItemDropModel {

    public final int faseId;
    public final int itemId;
    public final float probabilidad;
    public final int cantidadMin;
    public final int cantidadMax;

    public FaseItemDropModel(
            int faseId,
            int itemId,
            float probabilidad,
            int cantidadMin,
            int cantidadMax
    ) {
        this.faseId = faseId;
        this.itemId = itemId;
        this.probabilidad = probabilidad;
        this.cantidadMin = cantidadMin;
        this.cantidadMax = cantidadMax;
    }
}
