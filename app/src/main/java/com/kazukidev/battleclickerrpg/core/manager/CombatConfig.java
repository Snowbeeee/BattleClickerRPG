package com.kazukidev.battleclickerrpg.core.manager;

import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.core.entity.Jugador;

import java.util.List;
import java.util.Queue;

public class CombatConfig {

    public final Jugador jugador;
    public final Queue<List<Enemigo>> oleadas;


    public CombatConfig(Jugador jugador, Queue<List<Enemigo>> oleadas) {
        this.jugador = jugador;
        this.oleadas = oleadas;

    }
}
