package com.kazukidev.battleclickerrpg.ui.adapter;

public class UsoElemento {
    public String nombre;    // para traducción
    public String iconKey;   // item.iconKey o habilidad.animKey
    public int cantidad;

    public UsoElemento(String nombre, String iconKey, int cantidad) {
        this.nombre = nombre;
        this.iconKey = iconKey;
        this.cantidad = cantidad;
    }
}
