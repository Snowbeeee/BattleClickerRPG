package com.kazukidev.battleclickerrpg.core.factory;

import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.data.dao.OleadaDao;
import com.kazukidev.battleclickerrpg.data.model.OleadaEnemigoModel;
import com.kazukidev.battleclickerrpg.data.model.OleadaModel;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class EncounterFactory {

    private final OleadaDao oleadaDao;
    private final EnemigoFactory enemigoFactory;

    public EncounterFactory(OleadaDao oleadaDao,
                            EnemigoFactory enemigoFactory) {
        this.oleadaDao = oleadaDao;
        this.enemigoFactory = enemigoFactory;
    }

    public Queue<List<Enemigo>> crearEncuentroPorFase(int faseId) {

        List<OleadaModel> oleadas =
                oleadaDao.getOleadasPorFase(faseId);

        Queue<List<Enemigo>> resultado = new ArrayDeque<>();

        for (OleadaModel oleada : oleadas) {

            List<Enemigo> enemigosOleada = new ArrayList<>();

            for (OleadaEnemigoModel oem : oleada.enemigos) {
                for (int i = 0; i < oem.cantidad; i++) {
                    enemigosOleada.add(
                            enemigoFactory.createFromDef(oem.enemigoDefId)
                    );
                }
            }

            resultado.add(enemigosOleada);
        }

        return resultado;
    }
}

