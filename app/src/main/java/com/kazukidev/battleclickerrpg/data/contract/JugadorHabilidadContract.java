package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorHabilidadContract {

    private JugadorHabilidadContract() {}

    public static final String TABLE = "jugador_habilidad";

    public static final String COL_JUGADOR_ID = "jugador_id";
    public static final String COL_HABILIDAD_ID = "habilidad_id";

    public static final String COL_NIVEL = "nivel";


    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_JUGADOR_ID + " INTEGER NOT NULL, " +
                    COL_HABILIDAD_ID + " INTEGER NOT NULL, " +
                    COL_NIVEL + " INTEGER NOT NULL, " +
                    "PRIMARY KEY (" + COL_JUGADOR_ID + ", " + COL_HABILIDAD_ID + ")" +
                    ")";
}
