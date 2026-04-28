package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorEquipmentEquipadoContract {

    private JugadorEquipmentEquipadoContract() {}

    public static final String TABLE = "jugador_equipment_equipado";

    public static final String COL_JUGADOR_ID = "jugador_id";
    public static final String COL_SLOT = "slot"; // ARMA, PECHERA, etc
    public static final String COL_EQUIPMENT_ID = "equipment_id";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_JUGADOR_ID + " INTEGER NOT NULL, " +
                    COL_SLOT + " TEXT NOT NULL, " +
                    COL_EQUIPMENT_ID + " INTEGER, " +
                    "PRIMARY KEY (" + COL_JUGADOR_ID + ", " + COL_SLOT + ")" +
                    ")";
}
