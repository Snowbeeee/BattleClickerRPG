package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;

import com.kazukidev.battleclickerrpg.data.contract.JugadorHabilidadUsadaContract;
import com.kazukidev.battleclickerrpg.ui.adapter.UsoElemento;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JugadorHabilidadUsadaDao {

    private final SQLiteDatabase db;

    public JugadorHabilidadUsadaDao(SQLiteDatabase db) {
        this.db = db;
        db.execSQL(JugadorHabilidadUsadaContract.CREATE_TABLE);
    }

    public void sumarUsoHabilidad(int jugadorId, int habilidadId, int cantidad) {

        SQLiteStatement stmt = db.compileStatement(
                "UPDATE " + JugadorHabilidadUsadaContract.TABLE +
                        " SET " + JugadorHabilidadUsadaContract.COL_TOTAL_USOS +
                        " = " + JugadorHabilidadUsadaContract.COL_TOTAL_USOS + " + ? " +
                        "WHERE " + JugadorHabilidadUsadaContract.COL_JUGADOR_ID + " = ? " +
                        "AND " + JugadorHabilidadUsadaContract.COL_HABILIDAD_ID + " = ?"
        );

        stmt.bindLong(1, cantidad);
        stmt.bindLong(2, jugadorId);
        stmt.bindLong(3, habilidadId);

        int filas = stmt.executeUpdateDelete();

        if (filas == 0) {
            db.execSQL(
                    "INSERT INTO " + JugadorHabilidadUsadaContract.TABLE +
                            " (" +
                            JugadorHabilidadUsadaContract.COL_JUGADOR_ID + ", " +
                            JugadorHabilidadUsadaContract.COL_HABILIDAD_ID + ", " +
                            JugadorHabilidadUsadaContract.COL_TOTAL_USOS +
                            ") VALUES (?, ?, ?)",
                    new Object[]{jugadorId, habilidadId, cantidad}
            );
        }
    }

    public List<UsoElemento> getHabilidadesUsadas(int jugadorId) {

        List<UsoElemento> resultado = new ArrayList<>();

        Cursor c = db.rawQuery(
                "SELECT h.nombre, h.anim_key, u.total_usos " +
                        "FROM jugador_habilidad_usada u " +
                        "JOIN habilidad_def h ON h.id = u.habilidad_id " +
                        "WHERE u.jugador_id = ? " +
                        "ORDER BY u.total_usos DESC",
                new String[]{String.valueOf(jugadorId)}
        );

        while (c.moveToNext()) {
            resultado.add(new UsoElemento(
                    c.getString(0), // nombre
                    c.getString(1), // animKey
                    c.getInt(2)     // cantidad
            ));
        }

        c.close();
        return resultado;
    }

}
