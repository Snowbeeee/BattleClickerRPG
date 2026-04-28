package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorHabilidadUsadaContract {

    private JugadorHabilidadUsadaContract() {}

    public static final String TABLE = "jugador_habilidad_usada";

    public static final String COL_JUGADOR_ID = "jugador_id";
    public static final String COL_HABILIDAD_ID = "habilidad_id";
    public static final String COL_TOTAL_USOS = "total_usos";

    public static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE + " (" +
                    COL_JUGADOR_ID + " INTEGER NOT NULL, " +
                    COL_HABILIDAD_ID + " INTEGER NOT NULL, " +
                    COL_TOTAL_USOS + " INTEGER NOT NULL DEFAULT 0, " +
                    "PRIMARY KEY (" + COL_JUGADOR_ID + ", " + COL_HABILIDAD_ID + ")" +
                    ")";
}

