package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorItemContract {

    private JugadorItemContract() {}

    public static final String TABLE = "jugador_item";

    public static final String COL_JUGADOR_ID = "jugador_id";
    public static final String COL_ITEM_ID = "item_id";
    public static final String COL_CANTIDAD = "cantidad";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_JUGADOR_ID + " INTEGER NOT NULL, " +
                    COL_ITEM_ID + " INTEGER NOT NULL, " +
                    COL_CANTIDAD + " INTEGER NOT NULL, " +
                    "PRIMARY KEY (" + COL_JUGADOR_ID + ", " + COL_ITEM_ID + ")" +
                    ")";
}
