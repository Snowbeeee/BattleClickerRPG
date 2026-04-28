package com.kazukidev.battleclickerrpg.data.dao;


import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.model.FaseModel;
import com.kazukidev.battleclickerrpg.data.contract.FaseContract;


public class FaseDao {

    private final SQLiteDatabase db;

    public FaseDao(SQLiteDatabase db) {
        this.db = db;
    }

    public FaseModel getFaseById(int faseId) {

        Cursor c = db.query(
                FaseContract.TABLE,
                null,
                FaseContract.COL_ID + " = ?",
                new String[]{String.valueOf(faseId)},
                null,
                null,
                null
        );

        try {
            if (c.moveToFirst()) {
                int id = c.getInt(c.getColumnIndexOrThrow(FaseContract.COL_ID));
                String nombre = c.getString(c.getColumnIndexOrThrow(FaseContract.COL_NOMBRE));
                String fondo = c.getString(c.getColumnIndexOrThrow(FaseContract.COL_FONDO));
                String musica = c.getString(c.getColumnIndexOrThrow(FaseContract.COL_MUSICA));

                return new FaseModel(id, nombre, fondo, musica);
            }
            return null;
        } finally {
            c.close();
        }
    }
}
