package com.kazukidev.battleclickerrpg.data.contract;

public final class JugadorContract {

    private JugadorContract() {}

    public static final String TABLE = "jugador";

    public static final String COL_ID = "id";
    public static final String COL_NIVEL = "nivel";
    public static final String COL_ORO = "oro";
    public static final String COL_EXP_ACTUAL = "exp_actual";
    public static final String COL_FASE_DESBLOQUEADA = "fase_desbloqueada";

    public static final String COL_TOTAL_CLICKS = "clicks_totales";
    public static final String COL_MUERTES_TOTALES = "muertes_totales";
    public static final String COL_INTENTOS_TOTALES = "intentos_totales";
    public static final String COL_TIEMPO_JUGADO = "tiempo_total_ms";
    public static final String COL_MEJOR_TIEMPO_BOSS_10 = "mejor_tiempo_boss10";
    public static final String COL_MEJOR_TIEMPO_BOSS_20 = "mejor_tiempo_boss20";
    public static final String COL_MEJOR_TIEMPO_BOSS_30 = "mejor_tiempo_boss30";
    public static final String COL_MEJOR_TIEMPO_BOSS_40 = "mejor_tiempo_boss40";
    public static final String COL_MEJOR_TIEMPO_BOSS_50 = "mejor_tiempo_boss50";




    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY, " +
                    COL_NIVEL + " INTEGER NOT NULL, " +
                    COL_ORO + " INTEGER NOT NULL, " +
                    COL_EXP_ACTUAL + " INTEGER NOT NULL, " +
                    COL_FASE_DESBLOQUEADA + " INTEGER NOT NULL DEFAULT 1, " +
                    COL_TOTAL_CLICKS + " INTEGER NOT NULL DEFAULT 0, " +
                    COL_MUERTES_TOTALES + " INTEGER NOT NULL DEFAULT 0, " +
                    COL_INTENTOS_TOTALES + " INTEGER NOT NULL DEFAULT 0, " +
                    COL_TIEMPO_JUGADO + " INTEGER NOT NULL DEFAULT 0, " +
                    COL_MEJOR_TIEMPO_BOSS_10 + " INTEGER NOT NULL DEFAULT 0, " +
                    COL_MEJOR_TIEMPO_BOSS_20 + " INTEGER NOT NULL DEFAULT 0, " +
                    COL_MEJOR_TIEMPO_BOSS_30 + " INTEGER NOT NULL DEFAULT 0, " +
                    COL_MEJOR_TIEMPO_BOSS_40 + " INTEGER NOT NULL DEFAULT 0, " +
                    COL_MEJOR_TIEMPO_BOSS_50 + " INTEGER NOT NULL DEFAULT 0" +
                    ")";
}
