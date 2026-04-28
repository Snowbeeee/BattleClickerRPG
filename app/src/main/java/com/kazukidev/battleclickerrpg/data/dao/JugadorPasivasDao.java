package com.kazukidev.battleclickerrpg.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.JugadorPasivasContract;
import com.kazukidev.battleclickerrpg.data.model.JugadorPasivasModel;

public class JugadorPasivasDao {

    private static final int NIVEL_MAX = 5;

    private final SQLiteDatabase db;

    public JugadorPasivasDao(SQLiteDatabase db) {
        this.db = db;
    }

    // ======================
    // CREAR PASIVAS (nivel 0)
    // ======================
    public void crearPasivasParaJugador(int jugadorId) {

        ContentValues values = new ContentValues();
        values.put(JugadorPasivasContract.COLUMN_JUGADOR_ID, jugadorId);
        values.put(JugadorPasivasContract.COLUMN_AUTO_AREA, 0);
        values.put(JugadorPasivasContract.COLUMN_DOBLE_GOLPE, 0);
        values.put(JugadorPasivasContract.COLUMN_REDUCCION_CD, 0);
        values.put(JugadorPasivasContract.COLUMN_REDUCCION_MANA, 0);

        db.insert(JugadorPasivasContract.TABLE_NAME, null, values);
    }

    // ======================
    // OBTENER PASIVAS
    // ======================
    public JugadorPasivasModel getPasivas(int jugadorId) {

        Cursor cursor = db.query(
                JugadorPasivasContract.TABLE_NAME,
                null,
                JugadorPasivasContract.COLUMN_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null, null
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            return null;
        }

        JugadorPasivasModel p = new JugadorPasivasModel(jugadorId);
        p.setAutoAreaNivel(cursor.getInt(cursor.getColumnIndexOrThrow(
                JugadorPasivasContract.COLUMN_AUTO_AREA)));
        p.setDobleGolpeNivel(cursor.getInt(cursor.getColumnIndexOrThrow(
                JugadorPasivasContract.COLUMN_DOBLE_GOLPE)));
        p.setReduccionCdNivel(cursor.getInt(cursor.getColumnIndexOrThrow(
                JugadorPasivasContract.COLUMN_REDUCCION_CD)));
        p.setReduccionManaNivel(cursor.getInt(cursor.getColumnIndexOrThrow(
                JugadorPasivasContract.COLUMN_REDUCCION_MANA)));

        cursor.close();
        return p;
    }



    // ======================
    // SUBIR NIVEL (+1)
    // ======================
    public boolean subirNivelPasiva(int jugadorId, String columnaPasiva, int nivel) {

        String sql =
                "UPDATE " + JugadorPasivasContract.TABLE_NAME +
                        " SET " + columnaPasiva + " = " + nivel +
                        " WHERE " + JugadorPasivasContract.COLUMN_JUGADOR_ID + " = " + jugadorId +
                        " AND " + columnaPasiva + " <= " + NIVEL_MAX;

        return db.compileStatement(sql)
                .executeUpdateDelete() >= 0;
    }
}
