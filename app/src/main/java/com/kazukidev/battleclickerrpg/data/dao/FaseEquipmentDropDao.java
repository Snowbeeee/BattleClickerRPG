package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.FaseEquipmentDropContract;
import com.kazukidev.battleclickerrpg.data.model.FaseEquipmentDropModel;

import java.util.ArrayList;
import java.util.List;

public class FaseEquipmentDropDao {

    private final SQLiteDatabase db;

    public FaseEquipmentDropDao(SQLiteDatabase db) {
        this.db = db;
    }

    public List<FaseEquipmentDropModel> getByFase(int faseId) {

        List<FaseEquipmentDropModel> list = new ArrayList<>();

        try (Cursor c = db.query(
                FaseEquipmentDropContract.TABLE,
                null,
                FaseEquipmentDropContract.COL_FASE_ID + "=?",
                new String[]{String.valueOf(faseId)},
                null, null, null
        )) {
            while (c.moveToNext()) {
                list.add(new FaseEquipmentDropModel(
                        faseId,
                        c.getInt(c.getColumnIndexOrThrow(FaseEquipmentDropContract.COL_EQUIPMENT_ID)),
                        c.getFloat(c.getColumnIndexOrThrow(FaseEquipmentDropContract.COL_PROBABILIDAD))
                ));
            }
        }
        return list;
    }
}
