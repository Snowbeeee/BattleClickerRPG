package com.kazukidev.battleclickerrpg.data.contract;

public final class EnemigoStatsContract {

    private EnemigoStatsContract() {}

    public static final String TABLE = "enemigo_stats";

    // ======================
    // KEYS
    // ======================
    public static final String COL_ENEMIGO_ID = "enemigo_id";

    // ======================
    // STATS BASE
    // ======================
    public static final String COL_VIDA_MAX = "vida_max";
    public static final String COL_MANA_MAX = "mana_max";
    public static final String COL_ATAQUE = "ataque";
    public static final String COL_DEFENSA = "defensa";
    public static final String COL_VEL_ATAQUE = "vel_ataque_ms";

    // ======================
    // STATS AVANZADAS
    // ======================
    public static final String COL_CRITICO = "critico";
    public static final String COL_DANIO_CRITICO = "danio_critico";
    public static final String COL_PUNTERIA = "punteria";
    public static final String COL_ESQUIVA = "esquiva";

    public static final String COL_VIDA_REGEN = "vida_regen";
    public static final String COL_MANA_REGEN = "mana_regen";

    // ======================
    // CREATE TABLE
    // ======================
    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ENEMIGO_ID + " INTEGER PRIMARY KEY, " +

                    COL_VIDA_MAX + " INTEGER NOT NULL, " +
                    COL_MANA_MAX + " INTEGER NOT NULL, " +
                    COL_ATAQUE + " INTEGER NOT NULL, " +
                    COL_DEFENSA + " INTEGER NOT NULL, " +
                    COL_VEL_ATAQUE + " INTEGER NOT NULL, " +

                    COL_CRITICO + " REAL NOT NULL, " +
                    COL_DANIO_CRITICO + " REAL NOT NULL, " +
                    COL_PUNTERIA + " REAL NOT NULL, " +
                    COL_ESQUIVA + " REAL NOT NULL, " +

                    COL_VIDA_REGEN + " REAL NOT NULL, " +
                    COL_MANA_REGEN + " REAL NOT NULL" +
                    ")";
}
