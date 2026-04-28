package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.EnemigoDefContract;
import com.kazukidev.battleclickerrpg.data.model.EnemigoDefModel;

public class EnemigoDefDao {

    private final SQLiteDatabase db;

    public EnemigoDefDao(SQLiteDatabase db) {
        this.db = db;
    }

    public EnemigoDefModel getById(int id) {

        try (Cursor c = db.query(
                EnemigoDefContract.TABLE,
                null,
                EnemigoDefContract.COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        )) {

            if (!c.moveToFirst()) return null;

            return new EnemigoDefModel(
                    c.getInt(c.getColumnIndexOrThrow(EnemigoDefContract.COL_ID)),
                    c.getString(c.getColumnIndexOrThrow(EnemigoDefContract.COL_NOMBRE)),
                    c.getInt(c.getColumnIndexOrThrow(EnemigoDefContract.COL_NIVEL)),
                    c.getString(c.getColumnIndexOrThrow(EnemigoDefContract.COL_TIPO)),
                    c.getString(c.getColumnIndexOrThrow(EnemigoDefContract.COL_SPRITE_NAME)),
                    c.getString(c.getColumnIndexOrThrow(EnemigoDefContract.COL_SOUND_BASE)),
                    c.getString(c.getColumnIndexOrThrow(EnemigoDefContract.COL_TIPO_VELOCIDAD))
            );
        }
    }
}
