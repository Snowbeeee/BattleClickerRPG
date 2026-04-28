package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.EnemigoHabilidadContract;

import java.util.ArrayList;
import java.util.List;

public class EnemigoHabilidadDao {

    private final SQLiteDatabase db;

    public EnemigoHabilidadDao(SQLiteDatabase db) {
        this.db = db;
    }

    public List<Integer> getHabilidadIdsByEnemigo(int enemigoId) {
        List<Integer> ids = new ArrayList<>();

        Cursor c = db.query(
                EnemigoHabilidadContract.TABLE,
                null,
                EnemigoHabilidadContract.COL_ENEMIGO_ID + "=?",
                new String[]{String.valueOf(enemigoId)},
                null, null, null
        );

        while (c.moveToNext()) {
            ids.add(
                    c.getInt(
                            c.getColumnIndexOrThrow(
                                    EnemigoHabilidadContract.COL_HABILIDAD_ID
                            )
                    )
            );
        }

        return ids;
    }
}
