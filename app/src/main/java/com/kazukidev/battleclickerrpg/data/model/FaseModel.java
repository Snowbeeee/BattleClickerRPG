package com.kazukidev.battleclickerrpg.data.model;


public class FaseModel {

    private final int id;
    private final String nombre;
    private final String fondo; // clave del drawable o nombre del fondo

    private final String musica;

    public FaseModel(int id, String nombre, String fondo, String musica) {
        this.id = id;
        this.nombre = nombre;
        this.fondo = fondo;
        this.musica = musica;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getFondo() {
        return fondo;
    }

    public String getMusica() {
        return musica;
    }
}
