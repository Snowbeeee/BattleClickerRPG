package com.kazukidev.battleclickerrpg.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.HabilidadDefContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorHabilidadContract;
import com.kazukidev.battleclickerrpg.data.model.HabilidadDefModel;
import com.kazukidev.battleclickerrpg.data.model.JugadorHabilidadModel;

import java.util.ArrayList;
import java.util.List;

public class JugadorHabilidadDao {

    private final SQLiteDatabase db;


    public JugadorHabilidadDao(SQLiteDatabase db) {
        this.db = db;
    }

    public List<JugadorHabilidadModel> getHabilidadesJugador(int jugadorId) {
        List<JugadorHabilidadModel> habilidades = new ArrayList<>();

        Cursor c = db.query(
                JugadorHabilidadContract.TABLE,
                null,
                JugadorHabilidadContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null,
                null,
                null
        );

        while (c.moveToNext()) {
            int jugadorid = c.getInt(
                    c.getColumnIndexOrThrow(JugadorHabilidadContract.COL_JUGADOR_ID)
            );
            int habilidadid = c.getInt(
                    c.getColumnIndexOrThrow(JugadorHabilidadContract.COL_HABILIDAD_ID)
            );
            int nivel = c.getInt(
                    c.getColumnIndexOrThrow(JugadorHabilidadContract.COL_NIVEL)
            );

            habilidades.add(new JugadorHabilidadModel(
                    jugadorid,
                    habilidadid,
                    nivel
            ));
        }

        c.close();

        return habilidades;
    }

    public List<HabilidadDefModel> getHabilidadesModelDeJugador(int jugadorId) {

        List<HabilidadDefModel> result = new ArrayList<>();

        HabilidadDefDao habilidadDefDao = new HabilidadDefDao(db);

        try (Cursor c = db.query(
                JugadorHabilidadContract.TABLE,
                new String[]{JugadorHabilidadContract.COL_HABILIDAD_ID},
                JugadorHabilidadContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null, null
        )) {

            while (c.moveToNext()) {
                int habilidadId = c.getInt(
                        c.getColumnIndexOrThrow(JugadorHabilidadContract.COL_HABILIDAD_ID)
                );

                HabilidadDefModel def = habilidadDefDao.getById(habilidadId);
                if (def != null) {
                    result.add(def);
                }
            }
        }

        return result;
    }

    public void addHabilidad(int jugadorId, int habilidadId) {
        ContentValues cv = new ContentValues();
        cv.put(JugadorHabilidadContract.COL_JUGADOR_ID, jugadorId);
        cv.put(JugadorHabilidadContract.COL_HABILIDAD_ID, habilidadId);
        cv.put(JugadorHabilidadContract.COL_NIVEL, 1);
        db.insert(JugadorHabilidadContract.TABLE, null, cv);
    }

    public boolean tieneHabilidad(int jugadorId, int habilidadId) {
        try (Cursor c = db.query(
                JugadorHabilidadContract.TABLE,
                null,
                JugadorHabilidadContract.COL_JUGADOR_ID + "=? AND " +
                        JugadorHabilidadContract.COL_HABILIDAD_ID + "=?",
                new String[]{String.valueOf(jugadorId), String.valueOf(habilidadId)},
                null, null, null
        )) {
            return c.moveToFirst();
        }
    }

    public List<Integer> getIDHabilidadesJugador(int jugadorId) {
        List<Integer> ids = new ArrayList<>();

        try (Cursor c = db.query(
                JugadorHabilidadContract.TABLE,
                new String[]{JugadorHabilidadContract.COL_HABILIDAD_ID},
                JugadorHabilidadContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)},
                null, null, null
        )) {
            while (c.moveToNext()) {
                ids.add(c.getInt(0));
            }
        }
        return ids;
    }

    public int getValorHabilidadSegunNivel(int jugadorId, int habilidadId){
        BolaFuegoNivelDao bolaFuegoNivelDao = new BolaFuegoNivelDao(db);
        VenenoNivelDao venenoNivelDao = new VenenoNivelDao(db);
        CriticoNivelDao criticoNivelDao = new CriticoNivelDao(db);
        CuracionNivelDao curacionNivelDao = new CuracionNivelDao(db);

        if(tieneHabilidad(jugadorId, habilidadId)){
            int nivel = 0;

            try (Cursor c = db.query(
                    JugadorHabilidadContract.TABLE,
                    new String[]{JugadorHabilidadContract.COL_NIVEL},
                    JugadorHabilidadContract.COL_JUGADOR_ID + " = ? AND " +
                            JugadorHabilidadContract.COL_HABILIDAD_ID + " = ?",
                    new String[]{
                            String.valueOf(jugadorId),
                            String.valueOf(habilidadId)
                    },
                    null, null, null
            )) {
                if (c.moveToFirst()) {
                    nivel = c.getInt(0);
                }
            }

            int valor = 0;

            switch(habilidadId){
                case 1: //Bola de fuego
                    valor = bolaFuegoNivelDao.getValorPorNivel(nivel);
                    break;
                case 2: // Veneno
                    valor = venenoNivelDao.getValorPorNivel(nivel);
                    break;
                case 3: // Golpe critico
                    valor = criticoNivelDao.getValorPorNivel(nivel);
                    break;
                case 4: // Curacion menor
                    valor = curacionNivelDao.getValorPorNivel(nivel);
                    break;
            }

            return valor;
        }
        return 0;
    }

    public void actualizarHabilidadesJugador(int jugadorId, int bolaFuegoNivel, int venenoNivel, int criticoNivel, int curacionNivel){
        // Bola de Fuego (ID 1)
        if (tieneHabilidad(jugadorId, 1)) {
            ContentValues cv = new ContentValues();
            cv.put(JugadorHabilidadContract.COL_NIVEL, bolaFuegoNivel);
            db.update(JugadorHabilidadContract.TABLE, cv,
                    JugadorHabilidadContract.COL_JUGADOR_ID + " = ? AND " + JugadorHabilidadContract.COL_HABILIDAD_ID + " = ?",
                    new String[]{String.valueOf(jugadorId), "1"});
        }

        // Veneno (ID 2)
        if (tieneHabilidad(jugadorId, 2)) {
            ContentValues cv = new ContentValues();
            cv.put(JugadorHabilidadContract.COL_NIVEL, venenoNivel);
            db.update(JugadorHabilidadContract.TABLE, cv,
                    JugadorHabilidadContract.COL_JUGADOR_ID + " = ? AND " + JugadorHabilidadContract.COL_HABILIDAD_ID + " = ?",
                    new String[]{String.valueOf(jugadorId), "2"});
        }

        // Golpe Crítico (ID 3)
        if (tieneHabilidad(jugadorId, 3)) {
            ContentValues cv = new ContentValues();
            cv.put(JugadorHabilidadContract.COL_NIVEL, criticoNivel);
            db.update(JugadorHabilidadContract.TABLE, cv,
                    JugadorHabilidadContract.COL_JUGADOR_ID + " = ? AND " + JugadorHabilidadContract.COL_HABILIDAD_ID + " = ?",
                    new String[]{String.valueOf(jugadorId), "3"});
        }

        // Curación (ID 4)
        if (tieneHabilidad(jugadorId, 4)) {
            ContentValues cv = new ContentValues();
            cv.put(JugadorHabilidadContract.COL_NIVEL, curacionNivel);
            db.update(JugadorHabilidadContract.TABLE, cv,
                    JugadorHabilidadContract.COL_JUGADOR_ID + " = ? AND " + JugadorHabilidadContract.COL_HABILIDAD_ID + " = ?",
                    new String[]{String.valueOf(jugadorId), "4"});
        }
    }

    public HabilidadDefModel getById(int id) {

        try (Cursor c = db.query(
                HabilidadDefContract.TABLE,
                null,
                HabilidadDefContract.COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        )) {

            if (!c.moveToFirst()) return null;

            return new HabilidadDefModel(
                    c.getInt(c.getColumnIndexOrThrow(HabilidadDefContract.COL_ID)),
                    c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_NOMBRE)),
                    c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_TIPO)),
                    c.getLong(c.getColumnIndexOrThrow(HabilidadDefContract.COL_DURACION_MS)),
                    c.getLong(c.getColumnIndexOrThrow(HabilidadDefContract.COL_COOLDOWN_MS)),
                    c.getInt(c.getColumnIndexOrThrow(HabilidadDefContract.COL_ES_AREA)) == 1,
                    c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_ANIM_KEY)),
                    c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_SOUND_KEY)),
                    c.getInt(c.getColumnIndexOrThrow(HabilidadDefContract.COL_MANA_COST)),
                    c.getString(c.getColumnIndexOrThrow(HabilidadDefContract.COL_ICON_KEY)),
                    c.getInt(c.getColumnIndexOrThrow(HabilidadDefContract.COL_PRECIO))
            );
        }
    }
}
