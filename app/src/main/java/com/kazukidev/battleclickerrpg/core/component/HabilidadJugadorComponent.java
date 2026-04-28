package com.kazukidev.battleclickerrpg.core.component;

import com.kazukidev.battleclickerrpg.core.entity.Habilidad;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HabilidadJugadorComponent {

    private final List<Habilidad> habilidades = new ArrayList<>();

    public HabilidadJugadorComponent() {
    }

    public HabilidadJugadorComponent(List<Habilidad> habilidadesIniciales) {
        if (habilidadesIniciales != null) {
            habilidades.addAll(habilidadesIniciales);
        }
    }

    // ======================
    // GESTIÓN DE HABILIDADES
    // ======================

    public void addHabilidad(Habilidad habilidad) {
        habilidades.add(habilidad);
    }

    public void removeHabilidad(Habilidad habilidad) {
        habilidades.remove(habilidad);
    }

    public List<Habilidad> getHabilidades() {
        return habilidades;
    }

    public boolean tieneHabilidades() {
        return !habilidades.isEmpty();
    }




    private final Map<Integer, Integer> habilidadesUsadas = new HashMap<>();

    public void registrarUso(int habilidadId) {
        habilidadesUsadas.merge(habilidadId, 1, Integer::sum);
    }

    public Map<Integer, Integer> getHabilidadesUsadas() {
        return habilidadesUsadas;
    }

    public void limpiarHabilidadesUsadas() {
        habilidadesUsadas.clear();
    }

}
