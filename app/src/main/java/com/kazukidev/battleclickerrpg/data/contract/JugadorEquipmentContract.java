package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorEquipmentContract {

    private JugadorEquipmentContract() {}

    public static final String TABLE = "jugador_equipment";

    public static final String COL_JUGADOR_ID = "jugador_id";
    public static final String COL_EQUIPMENT_ID = "equipment_id";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_JUGADOR_ID + " INTEGER NOT NULL, " +
                    COL_EQUIPMENT_ID + " INTEGER NOT NULL, " +
                    "PRIMARY KEY (" + COL_JUGADOR_ID + ", " + COL_EQUIPMENT_ID + ")" +
                    ")";
}
