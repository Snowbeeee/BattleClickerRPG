package com.kazukidev.battleclickerrpg.core.system;

import com.kazukidev.battleclickerrpg.core.entity.Personaje;

public class EfectoActivo {

    // ======================
    // CONFIG TICK
    // ======================
    private static final int TICK_MS = 100; // tick global

    // ======================
    // DATOS DEL EFECTO
    // ======================
    private final Personaje objetivo;
    private final int valorPorTick;
    private final long duracionMs;
    private final long intervaloTickMs;

    // ======================
    // ESTADO EN TICKS
    // ======================
    private final int duracionTicksMax;
    private final int intervaloTicks;
    private int ticksRestantes;
    private int ticksDesdeUltimaAplicacion = 0;

    // ======================
    // CONSTRUCTOR (NO CAMBIA)
    // ======================
    public EfectoActivo(
            Personaje objetivo,
            int valorPorTick,
            long duracionMs,
            long intervaloTickMs
    ) {
        this.objetivo = objetivo;
        this.valorPorTick = valorPorTick;
        this.duracionMs = duracionMs;
        this.intervaloTickMs = intervaloTickMs;

        // conversión ms → ticks (UNA VEZ)
        this.duracionTicksMax =
                (int) Math.ceil(duracionMs / (float) TICK_MS);

        this.intervaloTicks = Math.max(
                1,
                (int) Math.ceil(intervaloTickMs / (float) TICK_MS)
        );

        this.ticksRestantes = duracionTicksMax;
    }

    /**
     * @return daño aplicado este tick (0 si no hubo aplicación, -1 si terminó)
     */
    public int onTick() {

        if (ticksRestantes <= 0) {
            return -1; // efecto terminado
        }

        ticksRestantes--;
        ticksDesdeUltimaAplicacion++;

        if (ticksDesdeUltimaAplicacion >= intervaloTicks) {
            objetivo.recibirDanio(valorPorTick);
            ticksDesdeUltimaAplicacion = 0;
            return valorPorTick;
        }

        return 0;
    }

    public boolean isFinished() {
        return ticksRestantes <= 0;
    }

    public Personaje getObjetivo() {
        return objetivo;
    }
}
