package com.kazukidev.battleclickerrpg.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.JugadorHabilidadEquipadaContract;

import java.util.HashMap;
import java.util.Map;

public class JugadorHabilidadEquipadaDao {

    private final SQLiteDatabase db;

    public JugadorHabilidadEquipadaDao(SQLiteDatabase db) {
        this.db = db;
    }

    public void equipar(int jugadorId, int slotDestino, int habilidadId) {

        db.beginTransaction();
        try {
            // 1️⃣ Quitar la habilidad de ESTE jugador si ya estaba equipada
            ContentValues clear = new ContentValues();
            clear.putNull(JugadorHabilidadEquipadaContract.COL_HABILIDAD_ID);

            db.update(
                    JugadorHabilidadEquipadaContract.TABLE,
                    clear,
                    JugadorHabilidadEquipadaContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorHabilidadEquipadaContract.COL_HABILIDAD_ID + "=?",
                    new String[]{
                            String.valueOf(jugadorId),
                            String.valueOf(habilidadId)
                    }
            );

            // 2️⃣ Equipar la habilidad en el slot destino de ESTE jugador
            ContentValues set = new ContentValues();
            set.put(JugadorHabilidadEquipadaContract.COL_HABILIDAD_ID, habilidadId);

            db.update(
                    JugadorHabilidadEquipadaContract.TABLE,
                    set,
                    JugadorHabilidadEquipadaContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorHabilidadEquipadaContract.COL_SLOT + "=?",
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

    public void desequipar(int jugadorId, int habilidadId) {
        ContentValues cv = new ContentValues();
        cv.putNull(JugadorHabilidadEquipadaContract.COL_HABILIDAD_ID);

        db.update(
                JugadorHabilidadEquipadaContract.TABLE,
                cv,
                JugadorHabilidadEquipadaContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorHabilidadEquipadaContract.COL_HABILIDAD_ID + "=?",
                new String[]{
                        String.valueOf(jugadorId),
                        String.valueOf(habilidadId)
                }
        );
    }

    public Integer getHabilidadIdEnSlot(int jugadorId, String slot) {
        try (Cursor c = db.query(
                JugadorHabilidadEquipadaContract.TABLE,
                new String[]{JugadorHabilidadEquipadaContract.COL_HABILIDAD_ID},
                JugadorHabilidadEquipadaContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorHabilidadEquipadaContract.COL_SLOT + "=?",
                new String[]{String.valueOf(jugadorId), slot},
                null, null, null
        )) {
            if (c.moveToFirst()) {
                return c.getInt(0);
            }
        }
        return null;
    }

    public Map<Integer, Integer> getEquipadas(int jugadorId) {
        Map<Integer, Integer> result = new HashMap<>();

        try (Cursor c = db.query(
                JugadorHabilidadEquipadaContract.TABLE,
                null,
                JugadorHabilidadEquipadaContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null,
                JugadorHabilidadEquipadaContract.COL_SLOT
        )) {
            while (c.moveToNext()) {
                int slot = c.getInt(
                        c.getColumnIndexOrThrow(JugadorHabilidadEquipadaContract.COL_SLOT));
                int habilidadId = c.getInt(
                        c.getColumnIndexOrThrow(JugadorHabilidadEquipadaContract.COL_HABILIDAD_ID));
                result.put(slot, habilidadId);
            }
        }
        return result;
    }


}
