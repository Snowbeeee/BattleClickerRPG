package com.kazukidev.battleclickerrpg.data.contract;

public final class EnemigoDefContract {

    private EnemigoDefContract() {}

    public static final String TABLE = "enemigo_def";

    public static final String COL_ID = "id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_NIVEL = "nivel";
    public static final String COL_TIPO = "tipo";
    public static final String COL_SOUND_BASE = "sound_base";
    public static final String COL_TIPO_VELOCIDAD= "tipo_velocidad";

    public static final String COL_SPRITE_NAME = "sprite_name";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY, " +
                    COL_NOMBRE + " TEXT, " +
                    COL_NIVEL + " INTEGER, " +
                    COL_TIPO + " TEXT" +
                    COL_SPRITE_NAME + " TEXT + " +
                    COL_SOUND_BASE + " TEXT + " +
                    COL_TIPO_VELOCIDAD + " TEXT)";
}
