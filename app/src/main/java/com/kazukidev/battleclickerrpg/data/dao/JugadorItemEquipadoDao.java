package com.kazukidev.battleclickerrpg.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.JugadorItemEquipadoContract;

import java.util.HashMap;
import java.util.Map;

public class JugadorItemEquipadoDao {

    private final SQLiteDatabase db;

    public JugadorItemEquipadoDao(SQLiteDatabase db) {
        this.db = db;
    }

    // slot -> itemId
    public Map<Integer, Integer> getItemsEquipados(int jugadorId) {

        Map<Integer, Integer> result = new HashMap<>();

        try (Cursor c = db.query(
                JugadorItemEquipadoContract.TABLE,
                null,
                JugadorItemEquipadoContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null,
                JugadorItemEquipadoContract.COL_SLOT + " ASC"
        )) {
            while (c.moveToNext()) {
                int slot = c.getInt(
                        c.getColumnIndexOrThrow(JugadorItemEquipadoContract.COL_SLOT)
                );
                int itemId = c.getInt(
                        c.getColumnIndexOrThrow(JugadorItemEquipadoContract.COL_ITEM_ID)
                );
                result.put(slot, itemId);
            }
        }

        return result;
    }

    public void desequiparItem(int jugadorId, int itemId) {
        ContentValues cv = new ContentValues();
        cv.putNull(JugadorItemEquipadoContract.COL_ITEM_ID);

        db.update(
                JugadorItemEquipadoContract.TABLE,
                cv,
                JugadorItemEquipadoContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorItemEquipadoContract.COL_ITEM_ID + "=?",
                new String[]{
                        String.valueOf(jugadorId),
                        String.valueOf(itemId)
                }
        );
    }

    public void equipar(int jugadorId, int slotDestino, int itemId) {

        db.beginTransaction();
        try {
            // 1️⃣ Quitar la habilidad de ESTE jugador si ya estaba equipada
            ContentValues clear = new ContentValues();
            clear.putNull(JugadorItemEquipadoContract.COL_ITEM_ID);

            db.update(
                    JugadorItemEquipadoContract.TABLE,
                    clear,
                    JugadorItemEquipadoContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorItemEquipadoContract.COL_ITEM_ID + "=?",
                    new String[]{
                            String.valueOf(jugadorId),
                            String.valueOf(itemId)
                    }
            );

            // 2️⃣ Equipar la habilidad en el slot destino de ESTE jugador
            ContentValues set = new ContentValues();
            set.put(JugadorItemEquipadoContract.COL_ITEM_ID, itemId);

            db.update(
                    JugadorItemEquipadoContract.TABLE,
                    set,
                    JugadorItemEquipadoContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorItemEquipadoContract.COL_SLOT + "=?",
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



    public void desequipar(int jugadorId, int itemId) {
        ContentValues cv = new ContentValues();
        cv.putNull(JugadorItemEquipadoContract.COL_ITEM_ID);

        db.update(
                JugadorItemEquipadoContract.TABLE,
                cv,
                JugadorItemEquipadoContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorItemEquipadoContract.COL_ITEM_ID + "=?",
                new String[]{
                        String.valueOf(jugadorId),
                        String.valueOf(itemId)
                }
        );
    }

    public Integer getItemIdEnSlot(int jugadorId, String slot) {
        try (Cursor c = db.query(
                JugadorItemEquipadoContract.TABLE,
                new String[]{JugadorItemEquipadoContract.COL_ITEM_ID},
                JugadorItemEquipadoContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorItemEquipadoContract.COL_SLOT + "=?",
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
                JugadorItemEquipadoContract.TABLE,
                null,
                JugadorItemEquipadoContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null,
                JugadorItemEquipadoContract.COL_SLOT
        )) {
            while (c.moveToNext()) {
                int slot = c.getInt(
                        c.getColumnIndexOrThrow(JugadorItemEquipadoContract.COL_SLOT));
                int habilidadId = c.getInt(
                        c.getColumnIndexOrThrow(JugadorItemEquipadoContract.COL_ITEM_ID));
                result.put(slot, habilidadId);
            }
        }
        return result;
    }

}
