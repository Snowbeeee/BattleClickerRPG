package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.model.NivelDefModel;

public class NivelDefDao {

    private final SQLiteDatabase db;

    public NivelDefDao(SQLiteDatabase db) {
        this.db = db;
    }

    public NivelDefModel getByNivel(int nivel) {

        try (Cursor c = db.query(
                "nivel_def",
                null,
                "nivel=?",
                new String[]{String.valueOf(nivel)},
                null, null, null
        )) {

            if (!c.moveToFirst()) return null;

            return new NivelDefModel(
                    c.getInt(c.getColumnIndexOrThrow("nivel")),
                    c.getInt(c.getColumnIndexOrThrow("exp_necesaria")),
                    c.getInt(c.getColumnIndexOrThrow("vida_max")),
                    c.getInt(c.getColumnIndexOrThrow("mana_max"))
            );
        }
    }


}