package com.kazukidev.battleclickerrpg.data.dao;


import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.EquipmentDefContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorEquipmentContract;
import com.kazukidev.battleclickerrpg.data.model.EquipmentDefModel;

import java.util.ArrayList;
import java.util.List;

public class JugadorEquipmentDao {

    private final SQLiteDatabase db;

    public JugadorEquipmentDao(SQLiteDatabase db) {
        this.db = db;
    }

    // ======================
    // ¿EL JUGADOR YA TIENE ESTE EQUIPO?
    // ======================
    public boolean tieneEquipment(int jugadorId, int equipmentId) {

        try (Cursor c = db.query(
                JugadorEquipmentContract.TABLE,
                null,
                JugadorEquipmentContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorEquipmentContract.COL_EQUIPMENT_ID + "=?",
                new String[]{
                        String.valueOf(jugadorId),
                        String.valueOf(equipmentId)
                },
                null, null, null
        )) {
            return c.moveToFirst();
        }
    }

    // ======================
    // AÑADIR EQUIPO AL INVENTARIO
    // ======================
    public void insert(int jugadorId, int equipmentId) {

        ContentValues cv = new ContentValues();
        cv.put(JugadorEquipmentContract.COL_JUGADOR_ID, jugadorId);
        cv.put(JugadorEquipmentContract.COL_EQUIPMENT_ID, equipmentId);

        db.insertWithOnConflict(
                JugadorEquipmentContract.TABLE,
                null,
                cv,
                SQLiteDatabase.CONFLICT_IGNORE
        );
    }

    public List<EquipmentDefModel> getEquipamientoDeJugador(int jugadorId) {

        List<EquipmentDefModel> result = new ArrayList<>();

        EquipmentDefDao equipmentDefDao = new EquipmentDefDao(db);

        try (Cursor c = db.query(
                JugadorEquipmentContract.TABLE,
                new String[]{JugadorEquipmentContract.COL_EQUIPMENT_ID},
                JugadorEquipmentContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null, null
        )) {

            while (c.moveToNext()) {
                int equipmentId = c.getInt(
                        c.getColumnIndexOrThrow(JugadorEquipmentContract.COL_EQUIPMENT_ID)
                );

                EquipmentDefModel def = equipmentDefDao.getById(equipmentId);
                if (def != null) {
                    result.add(def);
                }
            }
        }

        return result;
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
