package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorPasivasContract {

    private JugadorPasivasContract() {}

    public static final String TABLE_NAME = "jugador_pasivas";

    public static final String COLUMN_JUGADOR_ID = "jugador_id";
    public static final String COLUMN_AUTO_AREA = "auto_area_nivel";
    public static final String COLUMN_DOBLE_GOLPE = "doble_golpe_nivel";
    public static final String COLUMN_REDUCCION_CD = "reduccion_cd_nivel";
    public static final String COLUMN_REDUCCION_MANA = "reduccion_mana_nivel";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    COLUMN_JUGADOR_ID + " INTEGER PRIMARY KEY, " +
                    COLUMN_AUTO_AREA + " INTEGER NOT NULL DEFAULT 0, " +
                    COLUMN_DOBLE_GOLPE + " INTEGER NOT NULL DEFAULT 0, " +
                    COLUMN_REDUCCION_CD + " INTEGER NOT NULL DEFAULT 0, " +
                    COLUMN_REDUCCION_MANA + " INTEGER NOT NULL DEFAULT 0)";
}