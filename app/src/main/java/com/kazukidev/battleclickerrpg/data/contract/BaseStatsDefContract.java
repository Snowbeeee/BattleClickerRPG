package com.kazukidev.battleclickerrpg.data.contract;

public final class BaseStatsDefContract {

    private BaseStatsDefContract() {}

    public static final String TABLE = "baseStats_def";
    public static final String COL_CRITICO = "critico";
    public static final String COL_DANIO_CRITICO = "danio_critico";
    public static final String COL_PUNTERIA = "punteria";
    public static final String COL_ESQUIVA = "esquiva";

    public static final String COL_VIDA_REGEN = "vida_regen";
    public static final String COL_MANA_REGEN = "mana_regen";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_CRITICO + " REAL NOT NULL, " +
                    COL_DANIO_CRITICO + " REAL NOT NULL, " +
                    COL_PUNTERIA + " REAL NOT NULL, " +
                    COL_ESQUIVA + " REAL NOT NULL, " +

                    COL_VIDA_REGEN + " REAL NOT NULL, " +
                    COL_MANA_REGEN + " REAL NOT NULL" +
                    ")";
}
