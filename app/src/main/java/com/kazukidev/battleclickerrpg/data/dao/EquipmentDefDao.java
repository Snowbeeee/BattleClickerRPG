package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.EquipmentDefContract;
import com.kazukidev.battleclickerrpg.data.model.EquipmentDefModel;

public class EquipmentDefDao {

    private final SQLiteDatabase db;

    public EquipmentDefDao(SQLiteDatabase db) {
        this.db = db;
    }

    public EquipmentDefModel getById(int id) {

        try (Cursor c = db.query(
                EquipmentDefContract.TABLE,
                null,
                EquipmentDefContract.COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        )) {

            if (!c.moveToFirst()) return null;

            return new EquipmentDefModel(
                    c.getInt(c.getColumnIndexOrThrow(EquipmentDefContract.COL_ID)),
                    c.getString(c.getColumnIndexOrThrow(EquipmentDefContract.COL_NOMBRE)),
                    c.getString(c.getColumnIndexOrThrow(EquipmentDefContract.COL_SLOT)),
                    c.getString(c.getColumnIndexOrThrow(EquipmentDefContract.COL_ICON_KEY)),
                    c.getInt(c.getColumnIndexOrThrow(EquipmentDefContract.COL_VIDA_MAX)),
                    c.getInt(c.getColumnIndexOrThrow(EquipmentDefContract.COL_MANA_MAX)),
                    c.getInt(c.getColumnIndexOrThrow(EquipmentDefContract.COL_ATAQUE)),
                    c.getInt(c.getColumnIndexOrThrow(EquipmentDefContract.COL_DEFENSA)),
                    c.getInt(c.getColumnIndexOrThrow(EquipmentDefContract.COL_VEL_ATAQUE_MS)),
                    c.getFloat(c.getColumnIndexOrThrow(EquipmentDefContract.COL_CRITICO)),
                    c.getFloat(c.getColumnIndexOrThrow(EquipmentDefContract.COL_DANIO_CRITICO)),
                    c.getFloat(c.getColumnIndexOrThrow(EquipmentDefContract.COL_PUNTERIA)),
                    c.getFloat(c.getColumnIndexOrThrow(EquipmentDefContract.COL_ESQUIVA)),
                    c.getFloat(c.getColumnIndexOrThrow(EquipmentDefContract.COL_VIDA_REGEN)),
                    c.getFloat(c.getColumnIndexOrThrow(EquipmentDefContract.COL_MANA_REGEN))
            );
        }
    }
}
