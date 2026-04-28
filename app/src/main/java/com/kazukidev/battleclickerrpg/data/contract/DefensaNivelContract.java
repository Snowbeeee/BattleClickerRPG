package com.kazukidev.battleclickerrpg.data.contract;

public class DefensaNivelContract {
    private DefensaNivelContract() {}

    public static final String TABLE = "defensa_nivel";

    public static final String COL_NIVEL = "nivel";
    public static final String COL_VALOR = "valor";

    public static final String COL_ORO_NEXT = "oro_next";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_NIVEL + " INTEGER PRIMARY KEY, " +
                    COL_VALOR + " INTEGER, " +
                    COL_ORO_NEXT + " INTEGER)";
}
