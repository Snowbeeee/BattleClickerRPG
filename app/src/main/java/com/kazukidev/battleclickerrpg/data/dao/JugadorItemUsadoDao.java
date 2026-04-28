package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;

import com.kazukidev.battleclickerrpg.data.contract.JugadorItemUsadoContract;
import com.kazukidev.battleclickerrpg.ui.adapter.UsoElemento;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JugadorItemUsadoDao {

    private final SQLiteDatabase db;

    public JugadorItemUsadoDao(SQLiteDatabase db) {
        this.db = db;
        db.execSQL(JugadorItemUsadoContract.CREATE_TABLE);
    }

    public void sumarUsoItem(int jugadorId, int itemId, int cantidad) {

        SQLiteStatement stmt = db.compileStatement(
                "UPDATE " + JugadorItemUsadoContract.TABLE +
                        " SET " + JugadorItemUsadoContract.COL_TOTAL_USADOS +
                        " = " + JugadorItemUsadoContract.COL_TOTAL_USADOS + " + ? " +
                        "WHERE " + JugadorItemUsadoContract.COL_JUGADOR_ID + " = ? " +
                        "AND " + JugadorItemUsadoContract.COL_ITEM_ID + " = ?"
        );

        stmt.bindLong(1, cantidad);
        stmt.bindLong(2, jugadorId);
        stmt.bindLong(3, itemId);

        int filas = stmt.executeUpdateDelete();

        // Si no existía → insertamos
        if (filas == 0) {
            db.execSQL(
                    "INSERT INTO " + JugadorItemUsadoContract.TABLE +
                            " (" +
                            JugadorItemUsadoContract.COL_JUGADOR_ID + ", " +
                            JugadorItemUsadoContract.COL_ITEM_ID + ", " +
                            JugadorItemUsadoContract.COL_TOTAL_USADOS +
                            ") VALUES (?, ?, ?)",
                    new Object[]{jugadorId, itemId, cantidad}
            );
        }
    }




    public List<UsoElemento> getObjetosUsados(int jugadorId) {

        List<UsoElemento> resultado = new ArrayList<>();

        Cursor c = db.rawQuery(
                "SELECT d.nombre, d.icon_key, u.total_usados " +
                        "FROM jugador_item_usado u " +
                        "JOIN item_def d ON d.id = u.item_id " +
                        "WHERE u.jugador_id = ? " +
                        "ORDER BY u.total_usados DESC",
                new String[]{String.valueOf(jugadorId)}
        );

        while (c.moveToNext()) {
            resultado.add(new UsoElemento(
                    c.getString(0), // nombre
                    c.getString(1), // iconKey
                    c.getInt(2)     // cantidad
            ));
        }

        c.close();
        return resultado;
    }


}
