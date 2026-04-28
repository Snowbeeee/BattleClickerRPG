package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorItemEquipadoContract {

    private JugadorItemEquipadoContract() {}

    public static final String TABLE = "jugador_item_equipado";

    public static final String COL_JUGADOR_ID = "jugador_id";
    public static final String COL_SLOT = "slot";
    public static final String COL_ITEM_ID = "item_id";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_JUGADOR_ID + " INTEGER NOT NULL, " +
                    COL_SLOT + " INTEGER NOT NULL, " +
                    COL_ITEM_ID + " INTEGER, " +
                    "PRIMARY KEY (" + COL_JUGADOR_ID + ", " + COL_SLOT + ")" +
                    ")";
}
