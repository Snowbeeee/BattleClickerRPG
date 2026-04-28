package com.kazukidev.battleclickerrpg.data.contract;

public final class FaseExpContract {

    private FaseExpContract() {}

    public static final String TABLE = "fase_exp";

    public static final String COL_FASE_ID = "fase_id";
    public static final String COL_EXP = "exp";
    public static final String COL_ORO = "oro";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_FASE_ID + " INTEGER PRIMARY KEY, " +
                    COL_EXP + " INTEGER NOT NULL" +
                    COL_ORO + " INTEGER NOT NULL" +
                    ")";
}
