package com.kazukidev.battleclickerrpg.data.contract;

public final class HabilidadDefContract {

    private HabilidadDefContract() {}

    public static final String TABLE = "habilidad_def";

    public static final String COL_ID = "id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_TIPO = "tipo";
    public static final String COL_DURACION_MS = "duracion_ms";
    public static final String COL_COOLDOWN_MS = "cooldown_ms";
    public static final String COL_ES_AREA = "es_area";
    public static final String COL_ANIM_KEY = "anim_key";
    public static final String COL_SOUND_KEY = "sound_key";

    public static final String COL_MANA_COST = "mana_cost";
    public static final String COL_ICON_KEY = "icon_key";
    public static final String COL_PRECIO = "precio";


    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY, " +
                    COL_NOMBRE + " TEXT NOT NULL, " +
                    COL_TIPO + " TEXT NOT NULL, " +
                    COL_DURACION_MS + " INTEGER NOT NULL, " +
                    COL_COOLDOWN_MS + " INTEGER NOT NULL, " +
                    COL_ES_AREA + " INTEGER NOT NULL" +
                    COL_ANIM_KEY + " TEXT NOT NULL" +
                    COL_SOUND_KEY + " TEXT NOT NULL" +
                    COL_MANA_COST + " INTEGER NOT NULL" +
                    COL_ICON_KEY + " TEXT NOT NULL" +
                    COL_PRECIO + " INTEGER NOT NULL" +
                    ")";
}
