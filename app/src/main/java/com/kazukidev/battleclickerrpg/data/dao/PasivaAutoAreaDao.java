package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.PasivaAutoAreaContract;
import com.kazukidev.battleclickerrpg.data.contract.VenenoNivelContract;

public class PasivaAutoAreaDao {
    private final SQLiteDatabase db;

    public PasivaAutoAreaDao(SQLiteDatabase db) {
        this.db = db;
    }

    public int getCosteSiguienteNivel(int nivelActual) {
        int coste = -1;
        try (Cursor c = db.query(
                PasivaAutoAreaContract.TABLE,
                new String[]{PasivaAutoAreaContract.COL_ORO_NEXT},
                PasivaAutoAreaContract.COL_NIVEL + "=?",
                new String[]{String.valueOf(nivelActual)},
                null, null, null
        )) {
            if (c.moveToFirst()) {
                coste = c.getInt(c.getColumnIndexOrThrow(PasivaAutoAreaContract.COL_ORO_NEXT));
            }
        }
        return coste;
    }

    public int devolverOro(int nivelActual) {
        int oroRecuperado = 0;
        String[] columns = {PasivaAutoAreaContract.COL_ORO_NEXT};
        String selection = PasivaAutoAreaContract.COL_NIVEL + " <= ?";
        String[] selectionArgs = {String.valueOf(nivelActual)};

        try (Cursor c = db.query(PasivaAutoAreaContract.TABLE, columns, selection, selectionArgs, null, null, null)) {
            while (c.moveToNext()) {
                oroRecuperado += c.getInt(c.getColumnIndexOrThrow(PasivaAutoAreaContract.COL_ORO_NEXT));
            }
        }
        return oroRecuperado;
    }
}
