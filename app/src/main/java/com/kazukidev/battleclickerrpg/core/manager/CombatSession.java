package com.kazukidev.battleclickerrpg.core.manager;

import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.core.system.CombatListener;
import com.kazukidev.battleclickerrpg.core.system.CombateSystem;
import com.kazukidev.battleclickerrpg.core.system.TickSystem;

import java.util.List;
import java.util.Queue;
import java.util.Random;

public class CombatSession {
    private final Random rng = new Random();
    private final Jugador jugador;

    // OLEADAS
    private final Queue<List<Enemigo>> oleadas;
    private List<Enemigo> enemigosActuales;

    private Enemigo enemigoSeleccionado;

    private CombateSystem combateSystem;
    private final TickSystem tickSystem;

    private CombatState state = CombatState.INICIANDO;
    private final CombatListener listener;


    // ======================
    // CONSTRUCTOR
    // ======================
    public CombatSession(CombatConfig config, CombatListener listener) {
        this.jugador = config.jugador;
        this.oleadas = config.oleadas;
        this.listener = listener;

        this.tickSystem = new TickSystem(
                () -> update()
        );
    }

    // ======================
    // CICLO DE VIDA
    // ======================
    public void start() {
        state = CombatState.EN_COMBATE;
        avanzarOleada();
        tickSystem.start();
    }

    private void update() {
        if (state != CombatState.EN_COMBATE) return;
        if (combateSystem == null) return;

        combateSystem.onTick();

        if (jugador.estaMuerto()) {
            perderCombate();
            return;
        }

        // OLEADA COMPLETADA
        if (todosEnemigosMuertos()) {
            avanzarOleada();
        }
    }


    // ======================
    // OLEADAS
    // ======================
    private void avanzarOleada() {
        enemigoSeleccionado = null;

        // NO QUEDAN OLEADAS → VICTORIA
        if (oleadas.isEmpty()) {
            ganarCombate();
            return;
        }

        enemigosActuales = oleadas.poll();
        for (Enemigo e : enemigosActuales) {
            int maxTicks = (int) Math.ceil(e.getVelAtaqueMs() / 100f);
            int randomStart = rng.nextInt(Math.max(1, maxTicks));
            e.setAttackTickCounter(randomStart);
        }

        combateSystem = new CombateSystem(
                jugador,
                enemigosActuales,
                GameManager.getInstance().getActiveCombatListener()
        );

        listener.onOleadaStarted(enemigosActuales);
    }

    // ======================
    // FINES DE COMBATE
    // ======================
    private void ganarCombate() {
        if (state == CombatState.FINALIZADO) return;

        state = CombatState.FINALIZADO;
        tickSystem.stop();
        tickSystem.shutdown();
        listener.onCombatWon();
    }

    private void perderCombate() {
        if (state == CombatState.FINALIZADO) return;

        state = CombatState.FINALIZADO;
        tickSystem.stop();
        tickSystem.shutdown();
        listener.onCombatLost();
    }

    // ======================
    // HELPERS
    // ======================
    private boolean todosEnemigosMuertos() {
        if (enemigosActuales == null) return true;

        for (Enemigo e : enemigosActuales) {
            if (!e.estaMuerto()) return false;
        }
        return true;
    }

    // ======================
    // GETTERS
    // ======================
    public Jugador getJugador() {
        return jugador;
    }

    public List<Enemigo> getEnemigos() {
        return enemigosActuales;
    }

    public CombateSystem getCombateSystem() {
        return combateSystem;
    }

    public CombatState getState() {
        return state;
    }

    // ======================
    // SELECCIÓN DE OBJETIVO
    // ======================

    public Enemigo getEnemigoSeleccionado() {
        if (enemigoSeleccionado != null && enemigoSeleccionado.estaMuerto()) {
            enemigoSeleccionado = null;
        }
        return enemigoSeleccionado;
    }

    public void pause() {
        tickSystem.pause();
    }

    public void resume() {
        if (state != CombatState.EN_COMBATE) return;
        tickSystem.start();
    }

    public void stop() {
        state = CombatState.FINALIZADO;

        tickSystem.stop();
        tickSystem.shutdown();

        combateSystem = null;
    }
}
