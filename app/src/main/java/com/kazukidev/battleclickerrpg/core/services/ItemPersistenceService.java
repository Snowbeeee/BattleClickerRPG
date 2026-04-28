package com.kazukidev.battleclickerrpg.core.services;

import android.util.Log;

import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.data.dao.JugadorItemDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorItemEquipadoDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorItemUsadoDao;
import com.kazukidev.battleclickerrpg.ui.adapter.UsoElemento;

import java.util.List;
import java.util.Map;

public class ItemPersistenceService {

    private final JugadorItemDao jugadorItemDao;
    private final JugadorItemEquipadoDao jugadorItemEquipadoDao;
    private final JugadorItemUsadoDao jugadorItemUsadoDao;

    public ItemPersistenceService(
            JugadorItemDao jugadorItemDao,
            JugadorItemEquipadoDao jugadorItemEquipadoDao,
            JugadorItemUsadoDao jugadorItemUsadoDao
    ) {
        this.jugadorItemDao = jugadorItemDao;
        this.jugadorItemEquipadoDao = jugadorItemEquipadoDao;
        this.jugadorItemUsadoDao = jugadorItemUsadoDao;
    }

    /**
     * Se llama SOLO cuando el jugador gana el combate
     */
    public void persistirConsumos(Jugador jugador) {

        Map<Integer, Integer> consumidos = jugador.getItems().getConsumidos();

        if (consumidos.isEmpty()) return;

        for (Map.Entry<Integer, Integer> entry : consumidos.entrySet()) {

            int itemId = entry.getKey();
            int cantidadUsada = entry.getValue();

            // 1️⃣ Restar del inventario
            jugadorItemDao.consumirCantidad(
                    jugador.getId(),
                    itemId,
                    cantidadUsada
            );

            // 2️⃣ Guardar estadística (USO TOTAL)
            jugadorItemUsadoDao.sumarUsoItem(
                    jugador.getId(),
                    itemId,
                    cantidadUsada
            );

            // 3️⃣ Desequipar si se agotó
            if (jugadorItemDao.getCantidad(jugador.getId(), itemId) <= 0) {
                jugadorItemEquipadoDao.desequiparItem(
                        jugador.getId(),
                        itemId
                );
            }
        }

        // 4️⃣ Limpiar buffer temporal
        jugador.getItems().limpiarConsumidos();
        // ================================================================================
        // =================== DEBUG ITEMS USADOS EN LA BD ================================
        List<UsoElemento> usados =
                jugadorItemUsadoDao.getObjetosUsados(jugador.getId());

        for (UsoElemento u : usados) {
            Log.d(
                    "ITEMS_BD",
                    "Item: " + u.nombre +
                            " | iconKey: " + u.iconKey +
                            " | cantidad: " + u.cantidad
            );
        }
        // ================================================================================
    }
}
