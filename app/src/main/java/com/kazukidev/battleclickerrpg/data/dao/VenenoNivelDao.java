package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.VenenoNivelContract;

import java.util.ArrayList;
import java.util.List;

public class VenenoNivelDao {

    private final SQLiteDatabase db;

    public VenenoNivelDao(SQLiteDatabase db) {
        this.db = db;
    }

    public int getValorPorNivel(int nivel) {
        int valor = 0;
        try (Cursor c = db.query(
                VenenoNivelContract.TABLE,
                new String[]{VenenoNivelContract.COL_VALOR},
                VenenoNivelContract.COL_NIVEL + "=?",
                new String[]{String.valueOf(nivel)},
                null, null, null
        )) {
            if (c.moveToFirst()) {
                valor = c.getInt(c.getColumnIndexOrThrow(VenenoNivelContract.COL_VALOR));
            }
        }
        return valor;
    }

    public int getCosteSiguienteNivel(int nivelActual) {
        int coste = -1;
        try (Cursor c = db.query(
                VenenoNivelContract.TABLE,
                new String[]{VenenoNivelContract.COL_ORO_NEXT},
                VenenoNivelContract.COL_NIVEL + "=?",
                new String[]{String.valueOf(nivelActual)},
                null, null, null
        )) {
            if (c.moveToFirst()) {
                coste = c.getInt(c.getColumnIndexOrThrow(VenenoNivelContract.COL_ORO_NEXT));
            }
        }
        return coste;
    }

    public List<Integer> getAllOroNext() {
        List<Integer> costes = new ArrayList<>();
        try (Cursor c = db.query(
                VenenoNivelContract.TABLE,
                new String[]{VenenoNivelContract.COL_ORO_NEXT},
                null, null, null, null,
                VenenoNivelContract.COL_NIVEL + " ASC"
        )) {
            while (c.moveToNext()) {
                costes.add(c.getInt(c.getColumnIndexOrThrow(VenenoNivelContract.COL_ORO_NEXT)));
            }
        }
        return costes;
    }

    public int getCosteTotalParaNiveles(int nivelDesde, int cantidadNiveles) {
        if (cantidadNiveles <= 0) return 0;
        int costeTotal = 0;
        String[] columns = {VenenoNivelContract.COL_ORO_NEXT};
        String selection = VenenoNivelContract.COL_NIVEL + " >= ? AND " + VenenoNivelContract.COL_NIVEL + " < ?";
        String[] selectionArgs = {String.valueOf(nivelDesde), String.valueOf(nivelDesde + cantidadNiveles)};

        try (Cursor c = db.query(VenenoNivelContract.TABLE, columns, selection, selectionArgs, null, null, null)) {
            while (c.moveToNext()) {
                costeTotal += c.getInt(c.getColumnIndexOrThrow(VenenoNivelContract.COL_ORO_NEXT));
            }
        }
        return costeTotal;
    }

    public int calculateMaxLevels(int nivelActual, int oroDisponible, int nivelJugador) {
        int levelsCanAfford = 0;
        int tempOro = oroDisponible;
        int maxLevelInDb = Math.min(50, nivelJugador); // Asumiendo que el máx nivel en la tabla es 50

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
        String[] columns = {VenenoNivelContract.COL_ORO_NEXT};
        String selection = VenenoNivelContract.COL_NIVEL + " < ?";
        String[] selectionArgs = {String.valueOf(nivelActual)};

        try (Cursor c = db.query(VenenoNivelContract.TABLE, columns, selection, selectionArgs, null, null, null)) {
            while (c.moveToNext()) {
                oroRecuperado += c.getInt(c.getColumnIndexOrThrow(VenenoNivelContract.COL_ORO_NEXT));
            }
        }
        return oroRecuperado;
    }
}
