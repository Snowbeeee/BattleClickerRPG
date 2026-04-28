package com.kazukidev.battleclickerrpg.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.ItemDefContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorItemContract;
import com.kazukidev.battleclickerrpg.data.model.ItemDefModel;

import java.util.ArrayList;
import java.util.List;

public class JugadorItemDao {

    private final SQLiteDatabase db;

    public JugadorItemDao(SQLiteDatabase db) {
        this.db = db;
    }

    public int getCantidad(int jugadorId, int itemId) {

        try (Cursor c = db.query(
                JugadorItemContract.TABLE,
                new String[]{JugadorItemContract.COL_CANTIDAD},
                JugadorItemContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorItemContract.COL_ITEM_ID + "=?",
                new String[]{
                        String.valueOf(jugadorId),
                        String.valueOf(itemId)
                },
                null, null, null
        )) {

            if (!c.moveToFirst()) return 0;
            return c.getInt(0);
        }
    }

    public void consumirUno(int jugadorId, int itemId) {

        int cantidad = getCantidad(jugadorId, itemId);
        if (cantidad <= 0) return;

        if (cantidad == 1) {
            db.delete(
                    JugadorItemContract.TABLE,
                    JugadorItemContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorItemContract.COL_ITEM_ID + "=?",
                    new String[]{
                            String.valueOf(jugadorId),
                            String.valueOf(itemId)
                    }
            );
        } else {
            db.execSQL(
                    "UPDATE " + JugadorItemContract.TABLE +
                            " SET " + JugadorItemContract.COL_CANTIDAD + "=? " +
                            "WHERE " + JugadorItemContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorItemContract.COL_ITEM_ID + "=?",
                    new Object[]{
                            cantidad - 1,
                            jugadorId,
                            itemId
                    }
            );
        }
    }

    public void addCantidad(int jugadorId, int itemId, int cantidad) {

        if (cantidad <= 0) return;

        int actual = getCantidad(jugadorId, itemId);

        if (actual == 0) {
            // No existe → insertar
            db.execSQL(
                    "INSERT INTO " + JugadorItemContract.TABLE +
                            " (" +
                            JugadorItemContract.COL_JUGADOR_ID + ", " +
                            JugadorItemContract.COL_ITEM_ID + ", " +
                            JugadorItemContract.COL_CANTIDAD +
                            ") VALUES (?, ?, ?)",
                    new Object[]{
                            jugadorId,
                            itemId,
                            cantidad
                    }
            );
        } else {
            // Ya existe → sumar
            db.execSQL(
                    "UPDATE " + JugadorItemContract.TABLE +
                            " SET " + JugadorItemContract.COL_CANTIDAD + "=? " +
                            "WHERE " + JugadorItemContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorItemContract.COL_ITEM_ID + "=?",
                    new Object[]{
                            actual + cantidad,
                            jugadorId,
                            itemId
                    }
            );
        }
    }

    public void consumirCantidad(int jugadorId, int itemId, int cantidad) {

        int actual = getCantidad(jugadorId, itemId);
        int restante = actual - cantidad;

        if (restante <= 0) {
            // borrar item
            db.delete(
                    JugadorItemContract.TABLE,
                    JugadorItemContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorItemContract.COL_ITEM_ID + "=?",
                    new String[]{
                            String.valueOf(jugadorId),
                            String.valueOf(itemId)
                    }
            );
        } else {
            ContentValues cv = new ContentValues();
            cv.put(JugadorItemContract.COL_CANTIDAD, restante);

            db.update(
                    JugadorItemContract.TABLE,
                    cv,
                    JugadorItemContract.COL_JUGADOR_ID + "=? AND " +
                            JugadorItemContract.COL_ITEM_ID + "=?",
                    new String[]{
                            String.valueOf(jugadorId),
                            String.valueOf(itemId)
                    }
            );
        }
    }

    public List<ItemDefModel> getConsumiblesDeJugador(int jugadorId) {

        List<ItemDefModel> result = new ArrayList<>();

        ItemDefDao itemDefDao = new ItemDefDao(db);

        try (Cursor c = db.query(
                JugadorItemContract.TABLE,
                new String[]{JugadorItemContract.COL_ITEM_ID},
                JugadorItemContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null, null
        )) {

            while (c.moveToNext()) {
                int itemId = c.getInt(
                        c.getColumnIndexOrThrow(JugadorItemContract.COL_ITEM_ID)
                );

                ItemDefModel def = itemDefDao.getById(itemId);
                if (def != null) {
                    result.add(def);
                }
            }
        }

        return result;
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


}
