package com.kazukidev.battleclickerrpg.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.JugadorStatNivelContract;
import com.kazukidev.battleclickerrpg.data.model.JugadorStatNivelModel;

public class JugadorStatNivelDao {
    private final SQLiteDatabase db;

    public JugadorStatNivelDao(SQLiteDatabase db) {
        this.db = db;
    }

    public JugadorStatNivelModel getNivelesJugador(int jugadorId) {
        Cursor c = db.query(JugadorStatNivelContract.TABLE, null,
                JugadorStatNivelContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)}, null, null, null);

        if (!c.moveToFirst()) {
            c.close();
            throw new RuntimeException("Jugador no encontrado: " + jugadorId);
        }

        int jugadorid = c.getInt(c.getColumnIndexOrThrow(JugadorStatNivelContract.COL_JUGADOR_ID));
        int ataquenivel = c.getInt(c.getColumnIndexOrThrow(JugadorStatNivelContract.COL_ATAQUE_NIVEL));
        int defensanivel = c.getInt(c.getColumnIndexOrThrow(JugadorStatNivelContract.COL_DEFENSA_NIVEL));
        int velocidadataquenivel = c.getInt(c.getColumnIndexOrThrow(JugadorStatNivelContract.COL_VEL_ATAQUE_NIVEL));



        return new JugadorStatNivelModel(
                jugadorid,
                ataquenivel,
                defensanivel,
                velocidadataquenivel
        );
    }

    public void actualizarNivelesJugador(int jugadorId, int ataqueNivel, int defensaNivel, int velocidadAtaqueNivel) {
        ContentValues cv = new ContentValues();
        cv.put(JugadorStatNivelContract.COL_JUGADOR_ID, jugadorId);
        cv.put(JugadorStatNivelContract.COL_ATAQUE_NIVEL, ataqueNivel);
        cv.put(JugadorStatNivelContract.COL_DEFENSA_NIVEL, defensaNivel);
        cv.put(JugadorStatNivelContract.COL_VEL_ATAQUE_NIVEL, velocidadAtaqueNivel);

        db.update(
                JugadorStatNivelContract.TABLE,
                cv,
                JugadorStatNivelContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)}
        );
    }
}
