package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.DefensaNivelContract;

public class DefensaNivelDao {

    private final SQLiteDatabase db;

    public DefensaNivelDao(SQLiteDatabase db) {
        this.db = db;
    }

    public int getDefensaPorNivel(int nivel) {
        int valor = 0;
        try (Cursor c = db.query(
                DefensaNivelContract.TABLE,
                new String[]{DefensaNivelContract.COL_VALOR},
                DefensaNivelContract.COL_NIVEL + "=?",
                new String[]{String.valueOf(nivel)},
                null, null, null
        )) {
            if (c.moveToFirst()) {
                valor = c.getInt(c.getColumnIndexOrThrow(DefensaNivelContract.COL_VALOR));
            }
        }
        return valor;
    }

    public int getCosteSiguienteNivel(int nivelActual) {
        int coste = -1;
        try (Cursor c = db.query(
                DefensaNivelContract.TABLE,
                new String[]{DefensaNivelContract.COL_ORO_NEXT},
                DefensaNivelContract.COL_NIVEL + "=?",
                new String[]{String.valueOf(nivelActual)},
                null, null, null
        )) {
            if (c.moveToFirst()) {
                coste = c.getInt(c.getColumnIndexOrThrow(DefensaNivelContract.COL_ORO_NEXT));
            }
        }
        return coste;
    }

    public int getCosteTotalParaNiveles(int nivelDesde, int cantidadNiveles) {
        if (cantidadNiveles <= 0) return 0;
        int costeTotal = 0;
        String[] columns = {DefensaNivelContract.COL_ORO_NEXT};
        String selection = DefensaNivelContract.COL_NIVEL + " >= ? AND " + DefensaNivelContract.COL_NIVEL + " < ?";
        String[] selectionArgs = {String.valueOf(nivelDesde), String.valueOf(nivelDesde + cantidadNiveles)};

        try (Cursor c = db.query(DefensaNivelContract.TABLE, columns, selection, selectionArgs, null, null, null)) {
            while (c.moveToNext()) {
                costeTotal += c.getInt(c.getColumnIndexOrThrow(DefensaNivelContract.COL_ORO_NEXT));
            }
        }
        return costeTotal;
    }

    public int calculateMaxLevels(int nivelActual, int oroDisponible, int nivelJugador) {
        int levelsCanAfford = 0;
        int tempOro = oroDisponible;
        int maxLevelInDb = Math.min(50, nivelJugador);// Asumiendo que el máx nivel en la tabla es 50

        for (int i = nivelActual; i < maxLevelInDb; i++) {
            int costeSiguiente = getCosteSiguienteNivel(i);
            if (costeSiguiente != -1 && tempOro >= costeSiguiente) {
                tempOro -= costeSiguiente;
                levelsCanAfford++;
            } else {
                break;
            }
        }
        return levelsCanAfford;
    }

    public int devolverOro(int nivelActual) {
        int oroRecuperado = 0;
        String[] columns = {DefensaNivelContract.COL_ORO_NEXT};
        String selection = DefensaNivelContract.COL_NIVEL + " < ?";
        String[] selectionArgs = {String.valueOf(nivelActual)};

        try (Cursor c = db.query(DefensaNivelContract.TABLE, columns, selection, selectionArgs, null, null, null)) {
            while (c.moveToNext()) {
                oroRecuperado += c.getInt(c.getColumnIndexOrThrow(DefensaNivelContract.COL_ORO_NEXT));
            }
        }
        return oroRecuperado;
    }
}
