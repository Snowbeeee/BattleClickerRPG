package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.FaseExpContract;
import com.kazukidev.battleclickerrpg.data.model.FaseExpModel;

public class FaseExpDao {

    private final SQLiteDatabase db;

    public FaseExpDao(SQLiteDatabase db) {
        this.db = db;
    }

    public FaseExpModel getByFase(int faseId) {

        try (Cursor c = db.query(
                FaseExpContract.TABLE,
                null,
                FaseExpContract.COL_FASE_ID + "=?",
                new String[]{String.valueOf(faseId)},
                null, null, null
        )) {

            if (!c.moveToFirst()) return null;

            return new FaseExpModel(
                    faseId,
                    c.getInt(c.getColumnIndexOrThrow(FaseExpContract.COL_EXP)),
                    c.getInt(c.getColumnIndexOrThrow(FaseExpContract.COL_ORO))
            );
        }
    }

    public int getExpForFase(int faseId) {
        try (Cursor c = db.query(
                FaseExpContract.TABLE,
                null,
                FaseExpContract.COL_FASE_ID + "=?",
                new String[]{String.valueOf(faseId)},
                null, null, null
        )) {
            if (!c.moveToFirst()) return 0;
            return c.getInt(c.getColumnIndexOrThrow("exp"));
        }
    }
}
