package com.kazukidev.battleclickerrpg.data.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kazukidev.battleclickerrpg.data.contract.OleadaContract;
import com.kazukidev.battleclickerrpg.data.contract.OleadaEnemigoContract;
import com.kazukidev.battleclickerrpg.data.model.OleadaEnemigoModel;
import com.kazukidev.battleclickerrpg.data.model.OleadaModel;

import java.util.ArrayList;
import java.util.List;

public class OleadaDao {

    private final SQLiteDatabase db;

    public OleadaDao(SQLiteDatabase db) {
        this.db = db;
    }

    // ======================
    // OLEADAS POR FASE
    // ======================
    public List<OleadaModel> getOleadasPorFase(int faseId) {

        List<OleadaModel> resultado = new ArrayList<>();

        Cursor c = db.query(
                OleadaContract.TABLE,
                null,
                OleadaContract.COL_FASE_ID + "=?",
                new String[]{String.valueOf(faseId)},
                null,
                null,
                OleadaContract.COL_ORDEN + " ASC"
        );

        try {
            while (c.moveToNext()) {

                int oleadaId = c.getInt(
                        c.getColumnIndexOrThrow(OleadaContract.COL_ID)
                );

                int orden = c.getInt(
                        c.getColumnIndexOrThrow(OleadaContract.COL_ORDEN)
                );

                List<OleadaEnemigoModel> enemigos =
                        getEnemigosDeOleada(oleadaId);

                resultado.add(
                        new OleadaModel(
                                oleadaId,
                                orden,
                                enemigos
                        )
                );
            }
        } finally {
            c.close();
        }

        return resultado;
    }

    // ======================
    // ENEMIGOS DE UNA OLEADA
    // ======================
    private List<OleadaEnemigoModel> getEnemigosDeOleada(int oleadaId) {

        List<OleadaEnemigoModel> resultado = new ArrayList<>();

        Cursor c = db.query(
                OleadaEnemigoContract.TABLE,
                null,
                OleadaEnemigoContract.COL_OLEADA_ID + "=?",
                new String[]{String.valueOf(oleadaId)},
                null,
                null,
                null
        );

        try {
            while (c.moveToNext()) {

                int enemigoDefId = c.getInt(
                        c.getColumnIndexOrThrow(
                                OleadaEnemigoContract.COL_ENEMIGO_DEF_ID
                        )
                );

                int cantidad = c.getInt(
                        c.getColumnIndexOrThrow(
                                OleadaEnemigoContract.COL_CANTIDAD
                        )
                );

                resultado.add(
                        new OleadaEnemigoModel(
                                enemigoDefId,
                                cantidad
                        )
                );
            }
        } finally {
            c.close();
        }

        return resultado;
    }
}
