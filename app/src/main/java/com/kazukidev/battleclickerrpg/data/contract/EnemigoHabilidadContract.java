package com.kazukidev.battleclickerrpg.data.contract;

public final class EnemigoHabilidadContract {

    private EnemigoHabilidadContract() {}

    public static final String TABLE = "enemigo_habilidad";

    public static final String COL_ID = "id";
    public static final String COL_ENEMIGO_ID = "enemigo_id";
    public static final String COL_HABILIDAD_ID = "habilidad_id";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_ENEMIGO_ID + " INTEGER, " +
                    COL_HABILIDAD_ID + " INTEGER)";
}
