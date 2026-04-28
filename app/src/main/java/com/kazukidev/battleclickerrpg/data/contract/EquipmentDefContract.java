package com.kazukidev.battleclickerrpg.data.contract;

public final class EquipmentDefContract {

    private EquipmentDefContract() {}

    public static final String TABLE = "equipment_def";

    public static final String COL_ID = "id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_SLOT = "slot"; // ARMA, PECHERA, PANTALON, ANILLO

    // Stats
    public static final String COL_VIDA_MAX = "vida_max";
    public static final String COL_MANA_MAX = "mana_max";
    public static final String COL_ATAQUE = "ataque";
    public static final String COL_DEFENSA = "defensa";
    public static final String COL_VEL_ATAQUE_MS = "vel_ataque_ms";
    public static final String COL_CRITICO = "critico";
    public static final String COL_DANIO_CRITICO = "danio_critico";
    public static final String COL_PUNTERIA = "punteria";
    public static final String COL_ESQUIVA = "esquiva";
    public static final String COL_VIDA_REGEN = "vida_regen";
    public static final String COL_MANA_REGEN = "mana_regen";
    public static final String COL_ICON_KEY = "icon_key";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY, " +
                    COL_NOMBRE + " TEXT NOT NULL, " +
                    COL_SLOT + " TEXT NOT NULL, " +
                    COL_VIDA_MAX + " INTEGER, " +
                    COL_MANA_MAX + " INTEGER, " +
                    COL_ATAQUE + " INTEGER, " +
                    COL_DEFENSA + " INTEGER, " +
                    COL_VEL_ATAQUE_MS + " INTEGER, " +
                    COL_CRITICO + " REAL, " +
                    COL_DANIO_CRITICO + " REAL, " +
                    COL_PUNTERIA + " REAL, " +
                    COL_ESQUIVA + " REAL, " +
                    COL_VIDA_REGEN + " REAL, " +
                    COL_MANA_REGEN + " REAL" +
                    COL_ICON_KEY + " TEXT" +
                    ")";
}
