package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.EnemigoStatsContract;
import com.kazukidev.battleclickerrpg.data.model.EnemigoStatsModel;

public class EnemigoStatsDao {

    private final SQLiteDatabase db;

    public EnemigoStatsDao(SQLiteDatabase db) {
        this.db = db;
    }

    public EnemigoStatsModel getByEnemigoId(int enemigoId) {

        Cursor c = db.query(
                EnemigoStatsContract.TABLE,
                null,
                EnemigoStatsContract.COL_ENEMIGO_ID + "=?",
                new String[]{String.valueOf(enemigoId)},
                null, null, null
        );

        if (!c.moveToFirst()) {
            c.close();
            throw new RuntimeException("Stats de enemigo no encontrados");
        }

        EnemigoStatsModel model = new EnemigoStatsModel(
                c.getInt(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_VIDA_MAX)),
                c.getInt(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_MANA_MAX)),
                c.getInt(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_ATAQUE)),
                c.getInt(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_DEFENSA)),
                c.getInt(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_VEL_ATAQUE)),
                c.getFloat(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_CRITICO)),
                c.getFloat(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_DANIO_CRITICO)),
                c.getFloat(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_PUNTERIA)),
                c.getFloat(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_ESQUIVA)),
                c.getFloat(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_VIDA_REGEN)),
                c.getFloat(c.getColumnIndexOrThrow(EnemigoStatsContract.COL_MANA_REGEN))
        );

        c.close();
        return model;
    }
}
