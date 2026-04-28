package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.FaseItemDropContract;
import com.kazukidev.battleclickerrpg.data.model.FaseItemDropModel;

import java.util.ArrayList;
import java.util.List;

public class FaseItemDropDao {

    private final SQLiteDatabase db;

    public FaseItemDropDao(SQLiteDatabase db) {
        this.db = db;
    }

    public List<FaseItemDropModel> getByFase(int faseId) {

        List<FaseItemDropModel> list = new ArrayList<>();

        try (Cursor c = db.query(
                FaseItemDropContract.TABLE,
                null,
                FaseItemDropContract.COL_FASE_ID + "=?",
                new String[]{String.valueOf(faseId)},
                null, null, null
        )) {
            while (c.moveToNext()) {
                list.add(new FaseItemDropModel(
                        faseId,
                        c.getInt(c.getColumnIndexOrThrow(FaseItemDropContract.COL_ITEM_ID)),
                        c.getFloat(c.getColumnIndexOrThrow(FaseItemDropContract.COL_PROBABILIDAD)),
                        c.getInt(c.getColumnIndexOrThrow(FaseItemDropContract.COL_CANT_MIN)),
                        c.getInt(c.getColumnIndexOrThrow(FaseItemDropContract.COL_CANT_MAX))
                ));
            }
        }
        return list;
    }
}
