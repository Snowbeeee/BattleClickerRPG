package com.kazukidev.battleclickerrpg.core.services;

import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.data.dao.JugadorDao;
import com.kazukidev.battleclickerrpg.data.dao.NivelDefDao;
import com.kazukidev.battleclickerrpg.data.model.NivelDefModel;

public class LevelService {

    private static final int NIVEL_MAX = 50;
    private final NivelDefDao nivelDao;
    private final JugadorDao jugadorDao;

    public LevelService(
            NivelDefDao nivelDao,
            JugadorDao jugadorDao
    ) {
        this.nivelDao = nivelDao;
        this.jugadorDao = jugadorDao;
    }

    public void ganarExperiencia(Jugador jugador, int cantidad) {

        jugador.addExperiencia(cantidad);

        while (true) {
            if (jugador.getNivel() >= NIVEL_MAX) {
                jugador.setExperiencia(0);
                break;
            }

            NivelDefModel nivelActual =
                    nivelDao.getByNivel(jugador.getNivel());

            if (nivelActual == null) break;

            if (jugador.getExperiencia() < nivelActual.expNecesaria)
                break;

            // SUBIR NIVEL
            jugador.setExperiencia(
                    jugador.getExperiencia() - nivelActual.expNecesaria
            );

            jugador.subirNivel();

            //aplicarStatsNivel(jugador);
        }

        // persistir estado
        jugadorDao.actualizarNivelYExp(
                jugador.getId(),
                jugador.getNivel(),
                jugador.getExperiencia()
        );
    }

    public int getExpParaNivel(int nivel) {
        NivelDefModel def = nivelDao.getByNivel(nivel);
        return def != null ? def.expNecesaria : 0;
    }

    public void procesarVictoriaFase(Jugador jugador, int faseJugada) {

        int faseDesbloqueada = jugador.getFaseDesbloqueada();

        // Solo si estaba jugando la última desbloqueada
        if (faseJugada == faseDesbloqueada) {

            // Persistir en BD
            jugadorDao.incrementarFaseDesbloqueada(jugador.getId());

            // Actualizar estado en memoria
            jugador.setFaseDesbloqueada(faseDesbloqueada + 1);
        }
    }

    public JugadorDao getJugadorDao() {
        return jugadorDao;
    }
}
