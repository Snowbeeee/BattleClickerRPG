package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorItemUsadoContract {

    private JugadorItemUsadoContract() {}

    public static final String TABLE = "jugador_item_usado";

    public static final String COL_JUGADOR_ID = "jugador_id";
    public static final String COL_ITEM_ID = "item_id";
    public static final String COL_TOTAL_USADOS = "total_usados";

    public static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE + " (" +
                    COL_JUGADOR_ID + " INTEGER NOT NULL, " +
                    COL_ITEM_ID + " INTEGER NOT NULL, " +
                    COL_TOTAL_USADOS + " INTEGER NOT NULL DEFAULT 0, " +
                    "PRIMARY KEY (" + COL_JUGADOR_ID + ", " + COL_ITEM_ID + ")" +
                    ")";
}
