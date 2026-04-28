package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorHabilidadEquipadaContract {

    private JugadorHabilidadEquipadaContract() {}

    public static final String TABLE = "jugador_habilidad_equipada";

    public static final String COL_JUGADOR_ID = "jugador_id";
    public static final String COL_SLOT = "slot";
    public static final String COL_HABILIDAD_ID = "habilidad_id";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_JUGADOR_ID + " INTEGER NOT NULL, " +
                    COL_SLOT + " INTEGER NOT NULL CHECK (" + COL_SLOT + " IN (1,2)), " +
                    COL_HABILIDAD_ID + " INTEGER, " +
                    "PRIMARY KEY (" + COL_JUGADOR_ID + ", " + COL_SLOT + "), " +
                    "UNIQUE (" + COL_JUGADOR_ID + ", " + COL_HABILIDAD_ID + ")" +
                    ")";
}
