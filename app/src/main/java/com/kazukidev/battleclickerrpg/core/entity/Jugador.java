package com.kazukidev.battleclickerrpg.core.entity;

import com.kazukidev.battleclickerrpg.core.component.EquipmentComponent;
import com.kazukidev.battleclickerrpg.core.component.HabilidadJugadorComponent;
import com.kazukidev.battleclickerrpg.core.component.ItemJugadorComponent;
import com.kazukidev.battleclickerrpg.core.component.PasivasJugadorComponent;
import com.kazukidev.battleclickerrpg.core.component.StatsComponent;

public class Jugador extends Personaje {
    private final int id;
    private int nivel;
    private int experiencia;
    private int oro;
    private int faseDesbloqueada;

    private final HabilidadJugadorComponent habilidades;
    private final ItemJugadorComponent items;
    private final EquipmentComponent equipment;
    private final PasivasJugadorComponent pasivas;

    public Jugador(
            int id,
            StatsComponent stats,
            HabilidadJugadorComponent habilidades,
            ItemJugadorComponent items,
            EquipmentComponent equipment,
            PasivasJugadorComponent pasivas,
            int nivel,
            int experiencia,
            int oro,
            int faseDesbloqueada

    ) {
        super(stats);
        this.id = id;
        this.habilidades = habilidades;
        this.items = items;
        this.equipment = equipment;
        this.pasivas = pasivas;
        this.nivel = nivel;
        this.experiencia = experiencia;
        this.oro = oro;
        this.faseDesbloqueada = faseDesbloqueada;
    }

    // ======================
    // EXP / NIVEL (solo estado)
    // ======================
    public void addExperiencia(int cantidad) {
        experiencia += cantidad;
    }

    public void subirNivel() {
        nivel++;
    }

    // ======================
    // GETTERS
    // ======================
    public int getId() {
        return id;
    }

    public int getNivel() {
        return nivel;
    }

    public int getExperiencia() {
        return experiencia;
    }

    public void setExperiencia(int exp) {
        this.experiencia = exp;
    }

    public HabilidadJugadorComponent getHabilidades() {
        return habilidades;
    }

    public ItemJugadorComponent getItems() {
        return items;
    }

    public EquipmentComponent getEquipment() {
        return equipment;
    }

    public void addOro(int cantidad) {
        oro += cantidad;
    }

    public int getOro() {
        return oro;
    }

    public int getFaseDesbloqueada() {
        return faseDesbloqueada;
    }

    public void setFaseDesbloqueada(int faseDesbloqueada) {
        this.faseDesbloqueada = faseDesbloqueada;
    }

    public PasivasJugadorComponent getPasivas() {
        return pasivas;
    }
}

