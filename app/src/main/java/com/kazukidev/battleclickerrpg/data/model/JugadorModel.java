package com.kazukidev.battleclickerrpg.data.model;

public class JugadorModel {

    public final int id;
    public final int nivel;
    public final int oro;
    public final int expActual;
    public final int faseDesbloqueada;

    public final int intentosTotales;
    public final int muertesTotales;
    public final int clicksTotales;

    public final Long mejorBoss10;
    public final Long mejorBoss20;
    public final Long mejorBoss30;
    public final Long mejorBoss40;
    public final Long mejorBoss50;

    public final long tiempoTotalMs;

    public JugadorModel(
            int id,
            int nivel,
            int oro,
            int expActual,
            int faseDesbloqueada,

            int intentosTotales,
            int muertesTotales,
            int clicksTotales,

            Long mejorBoss10,
            Long mejorBoss20,
            Long mejorBoss30,
            Long mejorBoss40,
            Long mejorBoss50,

            long tiempoTotalMs
    ) {
        this.id = id;
        this.nivel = nivel;
        this.oro = oro;
        this.expActual = expActual;
        this.faseDesbloqueada = faseDesbloqueada;

        this.intentosTotales = intentosTotales;
        this.muertesTotales = muertesTotales;
        this.clicksTotales = clicksTotales;

        this.mejorBoss10 = mejorBoss10;
        this.mejorBoss20 = mejorBoss20;
        this.mejorBoss30 = mejorBoss30;
        this.mejorBoss40 = mejorBoss40;
        this.mejorBoss50 = mejorBoss50;

        this.tiempoTotalMs = tiempoTotalMs;
    }
}
