package com.kazukidev.battleclickerrpg.data.contract;

public final class FaseEquipmentDropContract {

    private FaseEquipmentDropContract() {}

    public static final String TABLE = "fase_equipment_drop";

    public static final String COL_FASE_ID = "fase_id";
    public static final String COL_EQUIPMENT_ID = "equipment_id";
    public static final String COL_PROBABILIDAD = "probabilidad";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_FASE_ID + " INTEGER NOT NULL, " +
                    COL_EQUIPMENT_ID + " INTEGER NOT NULL, " +
                    COL_PROBABILIDAD + " REAL NOT NULL" +
                    ")";
}
