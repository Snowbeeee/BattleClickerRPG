package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.HabilidadDefContract;
import com.kazukidev.battleclickerrpg.data.model.HabilidadDefModel;

import java.util.ArrayList;
import java.util.List;

public class HabilidadDefDao {

    private final SQLiteDatabase db;

    public HabilidadDefDao(SQLiteDatabase db) {
        this.db = db;
    }

    public HabilidadDefModel getById(int id) {
        try (Cursor c = db.query(
                HabilidadDefContract.TABLE,
                null,
                HabilidadDefContract.COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        )) {
            if (!c.moveToFirst()) return null;
            return map(c);
        }
    }

    public List<HabilidadDefModel> getAll() {
        List<HabilidadDefModel> list = new ArrayList<>();

        try (Cursor c = db.query(
                HabilidadDefContract.TABLE,
                null,
                null, null, null, null, null
        )) {
            while (c.moveToNext()) {
                list.add(map(c));
            }
        }
        return list;
    }

    private HabilidadDefModel map(Cursor c) {
        return new HabilidadDefModel(
                c.getInt(c.getColumnIndexOrThrow(HabilidadDefContract.COL_ID)),
                c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_NOMBRE)),
                c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_TIPO)),
                c.getLong(c.getColumnIndexOrThrow(HabilidadDefContract.COL_DURACION_MS)),
                c.getLong(c.getColumnIndexOrThrow(HabilidadDefContract.COL_COOLDOWN_MS)),
                c.getInt(c.getColumnIndexOrThrow(HabilidadDefContract.COL_ES_AREA)) == 1,
                c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_ANIM_KEY)),
                c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_SOUND_KEY)),
                c.getInt(c.getColumnIndexOrThrow(HabilidadDefContract.COL_MANA_COST)),
                c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_ICON_KEY)),
                c.getInt(c.getColumnIndexOrThrow(HabilidadDefContract.COL_PRECIO))
        );
    }
}

