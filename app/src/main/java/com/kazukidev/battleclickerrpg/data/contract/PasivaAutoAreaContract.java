package com.kazukidev.battleclickerrpg.data.contract;

public class PasivaAutoAreaContract {
    public static final String TABLE = "pasiva_auto_area";
    public static final String COL_NIVEL = "nivel";
    public static final String COL_VALOR = "valor";
    public static final String COL_ORO_NEXT = "oro_next";
    public static final String COL_ICON_KEY = "icon_key";

    public static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE +
            " (" + COL_NIVEL + " INTEGER PRIMARY KEY, " +
            COL_VALOR + " REAL NOT NULL, " +
            COL_ORO_NEXT + " INTEGER NOT NULL," +
            COL_ICON_KEY + " TEXT NOT NULL)";
}
