package com.kazukidev.battleclickerrpg.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.core.component.EquipmentSlot;
import com.kazukidev.battleclickerrpg.data.contract.JugadorEquipmentEquipadoContract;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class JugadorEquipmentEquipadoDao {

    private final SQLiteDatabase db;

    public JugadorEquipmentEquipadoDao(SQLiteDatabase db) {
        this.db = db;
    }

    // slot -> equipmentId
    public Map<EquipmentSlot, Integer> getEquipado(int jugadorId) {

        Map<EquipmentSlot, Integer> result = new EnumMap<>(EquipmentSlot.class);

        try (Cursor c = db.query(
                JugadorEquipmentEquipadoContract.TABLE,
                null,
                JugadorEquipmentEquipadoContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null, null
        )) {
            while (c.moveToNext()) {

                String slotStr = c.getString(
                        c.getColumnIndexOrThrow(
                                JugadorEquipmentEquipadoContract.COL_SLOT
                        )
                );

                EquipmentSlot slot = EquipmentSlot.valueOf(slotStr);

                int eqId = c.getInt(
                        c.getColumnIndexOrThrow(
                                JugadorEquipmentEquipadoContract.COL_EQUIPMENT_ID
                        )
                );

                result.put(slot, eqId);
            }
        }

        return result;
    }

    public void equipar(int jugadorId, String slotDestino, int equipamientoId) {

        db.beginTransaction();
        try {
            // 1️⃣ Quitar la habilidad de ESTE jugador si ya estaba equipada
            ContentValues clear = new ContentValues();
            clear.putNull(JugadorEquipmentEquipadoContract.COL_EQUIPMENT_ID);

            db.update(
                    JugadorEquipmentEquipadoContract.TABLE,
                    clear,
                    JugadorEquipmentEquipadoContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorEquipmentEquipadoContract.COL_EQUIPMENT_ID + "=?",
                    new String[]{
                            String.valueOf(jugadorId),
                            String.valueOf(equipamientoId)
                    }
            );

            // 2️⃣ Equipar la habilidad en el slot destino de ESTE jugador
            ContentValues set = new ContentValues();
            set.put(JugadorEquipmentEquipadoContract.COL_EQUIPMENT_ID, equipamientoId);

            db.update(
                    JugadorEquipmentEquipadoContract.TABLE,
                    set,
                    JugadorEquipmentEquipadoContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorEquipmentEquipadoContract.COL_SLOT + "=?",
                    new String[]{
                            String.valueOf(jugadorId),
                            String.valueOf(slotDestino)
                    }
            );

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void desequipar(int jugadorId, int equipamientoId) {
        ContentValues cv = new ContentValues();
        cv.putNull(JugadorEquipmentEquipadoContract.COL_EQUIPMENT_ID);

        db.update(
                JugadorEquipmentEquipadoContract.TABLE,
                cv,
                JugadorEquipmentEquipadoContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorEquipmentEquipadoContract.COL_EQUIPMENT_ID + "=?",
                new String[]{
                        String.valueOf(jugadorId),
                        String.valueOf(equipamientoId)
                }
        );
    }

    public Integer getEquipamientoIdEnSlot(int jugadorId, String slot) {
        try (Cursor c = db.query(
                JugadorEquipmentEquipadoContract.TABLE,
                new String[]{JugadorEquipmentEquipadoContract.COL_EQUIPMENT_ID},
                JugadorEquipmentEquipadoContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorEquipmentEquipadoContract.COL_SLOT + "=?",
                new String[]{String.valueOf(jugadorId), slot},
                null, null, null
        )) {
            if (c.moveToFirst()) {
                return c.getInt(0);
            }
        }
        return null;
    }

    public Map<String, Integer> getEquipadas(int jugadorId) {
        Map<String, Integer> result = new HashMap<>();

        try (Cursor c = db.query(
                JugadorEquipmentEquipadoContract.TABLE,
                null,
                JugadorEquipmentEquipadoContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null,
                JugadorEquipmentEquipadoContract.COL_SLOT
        )) {
            while (c.moveToNext()) {
                String slot = c.getString(
                        c.getColumnIndexOrThrow(JugadorEquipmentEquipadoContract.COL_SLOT));
                int habilidadId = c.getInt(
                        c.getColumnIndexOrThrow(JugadorEquipmentEquipadoContract.COL_EQUIPMENT_ID));
                result.put(slot, habilidadId);
            }
        }
        return result;
    }





}
