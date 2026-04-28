package com.kazukidev.battleclickerrpg.core.services;

import android.util.Log;

import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.data.dao.JugadorHabilidadUsadaDao;
import com.kazukidev.battleclickerrpg.ui.adapter.UsoElemento;

import java.util.List;
import java.util.Map;

public class HabilidadPersistenceService {

    private final JugadorHabilidadUsadaDao habilidadUsadaDao;

    public HabilidadPersistenceService(JugadorHabilidadUsadaDao habilidadUsadaDao) {
        this.habilidadUsadaDao = habilidadUsadaDao;
    }

    public void persistirUsos(Jugador jugador) {

        Map<Integer, Integer> usados =
                jugador.getHabilidades().getHabilidadesUsadas();

        if (usados.isEmpty()) return;

        for (Map.Entry<Integer, Integer> e : usados.entrySet()) {
            habilidadUsadaDao.sumarUsoHabilidad(
                    jugador.getId(),
                    e.getKey(),
                    e.getValue()
            );
        }

        // ================================================================================
        // ================ DEBUG HABILIDADES USADAS EN LA BD =============================
        List<UsoElemento> totalEnBd =
                habilidadUsadaDao.getHabilidadesUsadas(jugador.getId());

        for (UsoElemento h : totalEnBd) {
            Log.d(
                    "HABILIDADES",
                    "Habilidad: " + h.nombre +
                            " | animKey: " + h.iconKey +
                            " | usos: " + h.cantidad
            );
        }

        // ================================================================================

        jugador.getHabilidades().limpiarHabilidadesUsadas();
    }
}
