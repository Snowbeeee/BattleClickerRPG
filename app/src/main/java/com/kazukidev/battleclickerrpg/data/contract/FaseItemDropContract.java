package com.kazukidev.battleclickerrpg.data.contract;

public final class FaseItemDropContract {

    private FaseItemDropContract() {}

    public static final String TABLE = "fase_item_drop";

    public static final String COL_FASE_ID = "fase_id";
    public static final String COL_ITEM_ID = "item_id";
    public static final String COL_PROBABILIDAD = "probabilidad";
    public static final String COL_CANT_MIN = "cantidad_min";
    public static final String COL_CANT_MAX = "cantidad_max";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_FASE_ID + " INTEGER NOT NULL, " +
                    COL_ITEM_ID + " INTEGER NOT NULL, " +
                    COL_PROBABILIDAD + " REAL NOT NULL, " +
                    COL_CANT_MIN + " INTEGER NOT NULL, " +
                    COL_CANT_MAX + " INTEGER NOT NULL" +
                    ")";
}
