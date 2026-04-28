package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.ItemDefContract;
import com.kazukidev.battleclickerrpg.data.model.ItemDefModel;

import java.util.ArrayList;
import java.util.List;

public class ItemDefDao {

    private final SQLiteDatabase db;

    public ItemDefDao(SQLiteDatabase db) {
        this.db = db;
    }

    public ItemDefModel getById(int id) {
        try (Cursor c = db.query(
                ItemDefContract.TABLE,
                null,
                ItemDefContract.COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        )) {
            if (!c.moveToFirst()) return null;
            return map(c);
        }
    }

    public List<ItemDefModel> getAllItems() {
        List<ItemDefModel> items = new ArrayList<>();
        try (Cursor c = db.query(
                ItemDefContract.TABLE,
                null, null, null, null, null,
                ItemDefContract.COL_ID + " ASC"
        )) {
            while (c.moveToNext()) {
                items.add(map(c));
            }
        }
        return items;
    }

    private ItemDefModel map(Cursor c) {
        return new ItemDefModel(
                c.getInt(c.getColumnIndexOrThrow(ItemDefContract.COL_ID)),
                c.getString(c.getColumnIndexOrThrow(ItemDefContract.COL_NOMBRE)),
                c.getString(c.getColumnIndexOrThrow(ItemDefContract.COL_TIPO)),
                c.getInt(c.getColumnIndexOrThrow(ItemDefContract.COL_VALOR)),
                c.getInt(c.getColumnIndexOrThrow(ItemDefContract.COL_DURACION_MS)),
                c.getInt(c.getColumnIndexOrThrow(ItemDefContract.COL_COOLDOWN_MS)),
                c.getString(c.getColumnIndexOrThrow(ItemDefContract.COL_ICON_KEY)),
                c.getString(c.getColumnIndexOrThrow(ItemDefContract.COL_ANIM_KEY)),
                c.getString(c.getColumnIndexOrThrow(ItemDefContract.COL_SOUND_KEY)),
                c.getInt(c.getColumnIndexOrThrow(ItemDefContract.COL_PRECIO))
        );
    }
}
