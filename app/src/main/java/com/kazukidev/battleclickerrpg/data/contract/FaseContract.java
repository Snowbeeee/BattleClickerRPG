package com.kazukidev.battleclickerrpg.data.contract;

public final class FaseContract {

    private FaseContract() {}

    public static final String TABLE = "fase";

    public static final String COL_ID = "id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_FONDO = "fondo";

    public static final String COL_MUSICA = "musica";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY, " +
                    COL_NOMBRE + " TEXT NOT NULL" +
                    COL_FONDO + " TEXT NOT NULL" +
                    COL_MUSICA + " TEXT NOT NULL" +
                    ")";
}