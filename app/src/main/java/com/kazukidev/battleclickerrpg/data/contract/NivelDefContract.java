package com.kazukidev.battleclickerrpg.data.contract;

public class NivelDefContract {
    private NivelDefContract() {}

    public static final String TABLE = "nivel_def";

    public static final String COL_NIVEL = "nivel";
    public static final String COL_EXP_NECESARIA = "exp_necesaria";
    public static final String COL_VIDA_MAX = "vida_max";
    public static final String COL_MANA_MAX = "mana_max";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_NIVEL + " INTEGER PRIMARY KEY, " +
                    COL_EXP_NECESARIA + " INTEGER, " +
                    COL_VIDA_MAX + " INTEGER, " +
                    COL_MANA_MAX + " INTEGER)";
}
