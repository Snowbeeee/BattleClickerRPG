package com.kazukidev.battleclickerrpg.core.component;

import com.kazukidev.battleclickerrpg.core.entity.Habilidad;

import java.util.List;

public class HabilidadEnemigoComponent {

    private final List<Habilidad> habilidades;

    public HabilidadEnemigoComponent(List<Habilidad> habilidades) {
        this.habilidades = habilidades;
    }

    public List<Habilidad> getHabilidades() {
        return habilidades;
    }

    public boolean tieneHabilidades() {
        return habilidades != null && !habilidades.isEmpty();
    }
}
