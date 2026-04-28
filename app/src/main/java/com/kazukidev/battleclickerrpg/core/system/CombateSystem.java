package com.kazukidev.battleclickerrpg.core.system;

import android.util.Log;

import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.core.entity.Habilidad;
import com.kazukidev.battleclickerrpg.core.entity.Item;
import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.core.entity.Personaje;
import com.kazukidev.battleclickerrpg.core.manager.EnemyVisualState;
import com.kazukidev.battleclickerrpg.core.manager.GameManager;
import com.kazukidev.battleclickerrpg.core.stats.StatModifier;
import com.kazukidev.battleclickerrpg.core.stats.StatType;
import com.kazukidev.battleclickerrpg.audio.SoundManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class CombateSystem {
    private static class GolpeRetrasado {
        Enemigo objetivo;
        int delayMs;

        GolpeRetrasado(Enemigo objetivo, int delayMs) {
            this.objetivo = objetivo;
            this.delayMs = delayMs;
        }
    }
    private static final int DOUBLE_HIT_DELAY_MS = 120;
    private final List<GolpeRetrasado> golpesRetrasados = new ArrayList<>();
    private int autoAttackTicksPlayer = 0;

    private static final int TICK_MS = 100;
    private final List<EfectoActivo> efectosActivos = new ArrayList<>();
    private final Jugador jugador;
    private final List<Enemigo> enemigos;
    private final CombatListener listener;

    private Enemigo ultimoObjetivoAtacado;

    private final Random rng = new Random();

    // ======================
    // CONSTRUCTOR
    // ======================
    public CombateSystem(
            Jugador jugador,
            List<Enemigo> enemigos,
            CombatListener listener
    ) {
        this.jugador = jugador;
        this.enemigos = enemigos;
        this.listener = listener;
    }

    // ======================
    // UPDATE PRINCIPAL
    // ======================
    public void onTick() {
        if (listener == null) return;
        // ======================
        // TICK PERSONAJES
        // ======================
        jugador.onTick();

        for (Enemigo e : enemigos) {
            if (!e.estaMuerto()) {
                e.onTick();
            }
        }

        // ======================
        // EFECTOS ACTIVOS
        // ======================
        Iterator<EfectoActivo> it = efectosActivos.iterator();
        while (it.hasNext()) {
            EfectoActivo efecto = it.next();

            Personaje objetivo = efecto.getObjetivo();

            if (objetivo instanceof Enemigo && ((Enemigo) objetivo).estaMuerto()) {
                it.remove();
                continue;
            }

            int dmg = efecto.onTick();

            if (dmg == -1) {
                it.remove();
                continue;
            }

            if (dmg > 0 && objetivo instanceof Enemigo && listener != null) {
                listener.onDamageDealtDebuff(
                        (Enemigo) objetivo,
                        dmg,
                        "TIPODEBUF"
                );
            }
        }

        // ======================
        // COOLDOWNS
        // ======================
        for (Habilidad h : jugador.getHabilidades().getHabilidades()) {
            h.onTick();
        }

        for (Item i : jugador.getItems().getItems()) {
            i.onTick();
        }

        // ======================
        // AUTOATAQUE JUGADOR
        // ======================
        autoAttackTicksPlayer++;

        int velAtaqueTicksJugador =
                (int) Math.ceil(jugador.getVelAtaqueMs() / (float) TICK_MS);

        if (autoAttackTicksPlayer >= velAtaqueTicksJugador) {
            ejecutarAutoAtaqueJugador();
            SoundManager.play("sound_attack");
            autoAttackTicksPlayer = 0;
        }

        // ======================
        // ATAQUE ENEMIGOS (POR ENEMIGO)
        // ======================
        for (Enemigo enemigo : enemigos) {
            if (enemigo.estaMuerto()) continue;

            enemigo.tickAttack();

            if (enemigo.canAttack(TICK_MS)) {

                enemigo.resetAttackTick();

                if (enemigo.estaMuerto()) continue;

                enemigo.lockAnimation();

                enemigo.setVisualState(EnemyVisualState.ATTACK);
                if (listener != null) {
                    listener.onEnemyAttack(enemigo);
                }

                aplicarDanio(enemigo, jugador);
            }
        }

        Iterator<GolpeRetrasado> itGolpes = golpesRetrasados.iterator();
        while (itGolpes.hasNext()) {
            GolpeRetrasado g = itGolpes.next();
            g.delayMs -= TICK_MS;

            if (g.delayMs <= 0) {
                if (!g.objetivo.estaMuerto()) {
                    aplicarDanio(jugador, g.objetivo);
                }
                itGolpes.remove();
            }
        }
    }


    // ======================
    // AUTO ATAQUE
    // ======================
    private void ejecutarAutoAtaqueJugador() {
        Enemigo objetivo = getObjetivo();
        if (objetivo == null) return;

        // Golpe principal (100%)
        aplicarDanio(jugador, objetivo);

        // ======================
        // PASIVA: AUTO ATAQUE EN ÁREA
        // ======================
        float areaMult = jugador.getPasivas().getAutoAreaMultiplier();

        if (areaMult > 0f) {
            for (Enemigo e : enemigos) {
                if (e == objetivo || e.estaMuerto()) continue;

                aplicarDanioConMultiplicador(
                        jugador,
                        e,
                        areaMult,
                        true,   // puede critar
                        false   // no es skill
                );
            }
        }

        // ======================
        // PASIVA: DOBLE GOLPE
        // ======================
        float dobleChance = jugador.getPasivas().getDobleGolpeChance();
        if (rng.nextFloat() < dobleChance) {
            golpesRetrasados.add(
                    new GolpeRetrasado(objetivo, DOUBLE_HIT_DELAY_MS)
            );
        }
    }

    private void aplicarDanioConMultiplicador(
            Personaje atacante,
            Personaje defensor,
            float multiplicador,
            boolean puedeCritar,
            boolean esSkill
    ) {
        if (defensor.estaMuerto()) return;

        // ======================
        // ESQUIVA
        // ======================
        float esquiva = Math.min(0.9f, defensor.getStats().getEsquivaFinal());
        float punteria = atacante.getStats().getPunteriaFinal();

        float esquivaReal = esquiva * (1f - punteria);
        esquivaReal = Math.max(0.01f, Math.min(0.9f, esquivaReal));

        if (rng.nextFloat() < esquivaReal) {
            if (listener != null && defensor instanceof Enemigo) {
                listener.onEvaded((Enemigo) defensor);
            }
            return;
        }

        // ======================
        // DAÑO BASE CON MÍNIMO %
        // ======================
        int ataque = atacante.getAtaque();
        int defensa = defensor.getDefensa();

        int danioBaseCalculado = (int)(ataque * multiplicador) - defensa;

        // Mínimo = 10% del ataque
        int danioMinimo = Math.round(ataque * 0.10f);

        int danioBase = Math.max(danioMinimo, danioBaseCalculado);

        // ======================
        // VARIACIÓN
        // ======================
        float variacion = 0.9f + rng.nextFloat() * 0.2f;
        int danio = Math.round(danioBase * variacion);

        // ======================
        // CRÍTICO
        // ======================
        boolean critico = false;
        if (puedeCritar && rng.nextFloat() < atacante.getStats().getCriticoFinal()) {
            danio = Math.round(danio * atacante.getStats().getDanioCriticoFinal());
            critico = true;
        }

        // ======================
        // APLICAR DAÑO
        // ======================
        defensor.recibirDanio(danio);

        // ======================
        // EVENTOS
        // ======================
        if (listener != null && defensor instanceof Enemigo) {
            Enemigo enemigo = (Enemigo) defensor;

            if (enemigo.estaMuerto()) {
                enemigo.setVisualState(EnemyVisualState.DEAD);
                listener.onEnemyDied(enemigo);
            } else {
                if (esSkill) {
                    listener.onDamageDealtSkill(enemigo, danio);
                } else {
                    listener.onDamageDealt(enemigo, danio, critico);
                }

                if (!enemigo.isAnimationLocked()) {
                    enemigo.setVisualState(EnemyVisualState.HIT);
                }
            }
        }
    }




    // ======================
    // HABILIDADES
    // ======================
    private void aplicarDanioDirecto(Personaje atacante, Enemigo enemigo, int danio, boolean puedeCritar, boolean esSkill) {

        if (enemigo.estaMuerto()) return;

        boolean critico = false;

        if (puedeCritar) {
            if (rng.nextFloat() < atacante.getStats().getCriticoFinal()) {
                danio = Math.round(danio * atacante.getStats().getDanioCriticoFinal());
                critico = true;
            }
        }

        enemigo.recibirDanio(danio);

        if (listener != null) {
            if (enemigo.estaMuerto()) {
                enemigo.setVisualState(EnemyVisualState.DEAD);
                listener.onEnemyDied(enemigo);
            } else {
                if (esSkill) {
                    listener.onDamageDealtSkill(enemigo, danio);
                } else {
                    listener.onDamageDealt(enemigo, danio, critico);
                }
                enemigo.setVisualState(EnemyVisualState.HIT);
            }
        }
    }

    private void aplicarDanioHabilidad(Habilidad h) {
        if (h.esArea) {
            for (Enemigo e : enemigos) {
                if (e.estaMuerto()) continue;
                aplicarDanioDirecto(jugador, e, h.valor, false, true); // skills NO critan
            }
        } else {
            Enemigo obj = getObjetivo();
            if (obj != null && !obj.estaMuerto()) {
                aplicarDanioDirecto(jugador, obj, h.valor, false, true);
            }
        }
    }

    public void usarHabilidad(Habilidad habilidad) {

        // ======================
        // COOLDOWN
        // ======================
        if (habilidad.estaEnCooldown()) {
            return;
        }

        // ======================
        // PASIVA: REDUCCIÓN DE MANÁ
        // ======================
        float reduccionMana = jugador.getPasivas().getManaReductionPercent();

        int costeFinalMana = Math.max(
                1,
                Math.round(habilidad.manaCost * (1f - reduccionMana))
        );

        // SIN MANÁ → NO SE PUEDE USAR
        if (!jugador.getStats().tieneMana(costeFinalMana)) {
            return;
        }

        // GASTAR MANÁ
        jugador.getStats().gastarMana(costeFinalMana);

        // ======================
        // CALCULAR OBJETIVOS (UNA VEZ)
        // ======================
        List<Enemigo> objetivos = calcularObjetivos(habilidad);

        // ======================
        // APLICAR LÓGICA DE LA HABILIDAD
        // ======================
        switch (habilidad.tipo) {

            case "DAÑO":
                aplicarDanioHabilidad(habilidad);
                break;

            case "DEBUFF":
                aplicarDebuff(habilidad);
                break;

            case "CURACION":
                aplicarCuracion(habilidad);
                break;

            case "BUFF":
                aplicarBuffCriticoHabilidad(habilidad);
                break;
        }

        // ======================
        // PASIVA: REDUCCIÓN DE COOLDOWN
        // ======================
        int reduccionCdSegundos = jugador.getPasivas().getCooldownReduction();
        habilidad.activarConReduccion(reduccionCdSegundos);


        // ======================
        // REGISTRAR USO (TEMPORAL)
        // ======================
        jugador.getHabilidades().registrarUso(habilidad.id);
        // DEBUG
        Log.d("HABILIDADES",
                "Usadas: " + jugador.getHabilidades().getHabilidadesUsadas()
        );


        // ======================
        // EVENTO VISUAL / SONORO
        // ======================
        if (listener != null) {
            listener.onHabilidadUsada(habilidad, objetivos);
        }
    }

    private List<Enemigo> calcularObjetivos(Habilidad h) {
        List<Enemigo> objetivos = new ArrayList<>();

        if (h.esArea) {
            for (Enemigo e : enemigos) {
                if (!e.estaMuerto()) {
                    objetivos.add(e);
                }
            }
        } else {
            Enemigo obj = getObjetivo();
            if (obj != null) {
                objetivos.add(obj);
            }
        }

        return objetivos;
    }

    private void aplicarBuffDanio(Item item) {
        jugador.getStats().addModifier(
                new StatModifier(
                        StatType.ATAQUE,
                        item.valor / 100f,
                        true,
                        item.duracionMs
                )
        );
        System.out.println("[DEBUG] Ataque base: " + jugador.getStats().getBase().ataque);
        System.out.println("[DEBUG] Ataque final: " + jugador.getStats().getAtaqueFinal());
    }

    private void aplicarBuffDefensa(Item item) {
        jugador.getStats().addModifier(
                new StatModifier(
                        StatType.DEFENSA,
                        item.valor / 100f,
                        true,
                        item.duracionMs
                )
        );
    }

    private void aplicarBuffVelocidad(Item item) {
        jugador.getStats().addModifier(
                new StatModifier(
                        StatType.VEL_ATAQUE,
                        -item.valor / 100f,
                        true,
                        item.duracionMs
                )
        );
    }

    private void aplicarBuffCriticoHabilidad(Habilidad h) {
        jugador.getStats().addModifier(
                new StatModifier(
                        StatType.CRITICO,
                        h.valor / 100f,
                        false,
                        h.duracionMs
                )
        );
    }

    private void aplicarDebuff(Habilidad h) {
        long tickInterval = jugador.getVelAtaqueMs();

        if (h.esArea) {
            for (Enemigo e : enemigos) {
                if (e.estaMuerto()) continue;

                efectosActivos.add(
                        new EfectoActivo(
                                e,
                                h.valor,
                                h.duracionMs,
                                tickInterval
                        )
                );

                if (listener != null) {
                    listener.onDebuffApplied(e, h.nombre);
                }
            }
        } else {
            Enemigo obj = getObjetivo();
            if (obj != null) {
                efectosActivos.add(
                        new EfectoActivo(
                                obj,
                                h.valor,
                                h.duracionMs,
                                tickInterval
                        )
                );

                if (listener != null) {
                    listener.onDebuffApplied(obj, h.nombre);
                }
            }
        }
    }




    private void aplicarCuracion(Habilidad h) {
        jugador.getStats().curar(h.valor);
    }

    // ======================
    // ATAQUE MANUAL (CLICK)
    // ======================
    public void atacarEnemigo(Enemigo enemigo) {
        if (enemigo == null || enemigo.estaMuerto()) return;

        SoundManager.play("sound_attack");

        aplicarDanio(jugador, enemigo);

        ultimoObjetivoAtacado = enemigo;
    }

    // ======================
    // DAÑO REAL (CORE)
    // ======================
    private void aplicarDanio(Personaje atacante, Personaje defensor) {

        // ======================
        // ESQUIVA vs PUNTERÍA
        // ======================
        float esquiva = Math.min(0.9f, defensor.getStats().getEsquivaFinal());
        float punteria = atacante.getStats().getPunteriaFinal();

        float esquivaReal = esquiva * (1f - punteria);
        esquivaReal = Math.max(0.01f, Math.min(0.9f, esquivaReal));

        if (rng.nextFloat() < esquivaReal) {
            if (listener != null && defensor instanceof Enemigo) {
                listener.onEvaded((Enemigo) defensor);
            }
            return;
        }

        // ======================
        // DAÑO BASE CON MÍNIMO %
        // ======================
        int ataque = atacante.getAtaque();
        int defensa = defensor.getDefensa();

        int danioBaseCalculado = ataque - defensa;

        if (atacante instanceof Enemigo) {
            Enemigo enemigo = (Enemigo) atacante;
            danioBaseCalculado = Math.round(
                    danioBaseCalculado * enemigo.getAttackSpeedType().damageMultiplier
            );
        }

        // Mínimo = 10% del ataque
        int danioMinimo = Math.round(ataque * 0.10f);

        int danioBase = Math.max(danioMinimo, danioBaseCalculado);

        // ======================
        // VARIACIÓN ±10%
        // ======================
        float variacion = 0.9f + rng.nextFloat() * 0.2f; // [0.9 - 1.1]
        int danio = Math.round(danioBase * variacion);


        // ======================
        // CRÍTICO
        // ======================
        boolean critico = false;
        if (rng.nextFloat() < atacante.getStats().getCriticoFinal()) {
            danio = Math.round(danio * atacante.getStats().getDanioCriticoFinal());
            critico = true;
        }

        // ======================
        // APLICAR DAÑO
        // ======================
        defensor.recibirDanio(danio);

        // ======================
        // EVENTO VISUAL / UI
        // ======================
        if (listener != null && defensor instanceof Enemigo) {

            Enemigo enemigo = (Enemigo) defensor;

            if (enemigo.estaMuerto()) {
                enemigo.setVisualState(EnemyVisualState.DEAD);
                listener.onEnemyDied(enemigo);
            } else {
                listener.onDamageDealt(enemigo, danio, critico);
                if (enemigo.estaMuerto()) {
                    enemigo.setVisualState(EnemyVisualState.DEAD);
                    listener.onEnemyDied(enemigo);
                } else if (!enemigo.isAnimationLocked()) {
                    enemigo.setVisualState(EnemyVisualState.HIT);

                }
            }
        }
    }

    // ======================
    // HELPERS
    // ======================
    private Enemigo getObjetivo() {
        if (ultimoObjetivoAtacado != null && !ultimoObjetivoAtacado.estaMuerto()) {
            return ultimoObjetivoAtacado;
        }

        Enemigo seleccionado =
                GameManager.getInstance()
                        .getCurrentCombat()
                        .getEnemigoSeleccionado();

        if (seleccionado != null && !seleccionado.estaMuerto()) {
            return seleccionado;
        }

        for (Enemigo e : enemigos) {
            if (!e.estaMuerto()) return e;
        }
        return null;
    }

    private boolean todosEnemigosMuertos() {
        for (Enemigo e : enemigos) {
            if (!e.estaMuerto()) return false;
        }
        return true;
    }

    // ======================
    // ITEMS
    // ======================
    public void usarItem(Item item) {

        if (item == null) return;

        // ======================
        // CANTIDAD
        // ======================
        if (item.seHaAgotado()) return;

        // ======================
        // COOLDOWN
        // ======================
        if (item.estaEnCooldown()) return;

        List<Personaje> objetivos = new ArrayList<>();

        switch (item.tipo) {

            case "VIDA":
                jugador.getStats().curar(item.valor);
                objetivos.add(jugador);
                break;

            case "ELIXIR_VIDA":
                jugador.getStats().curarPorcentaje(item.valor);
                objetivos.add(jugador);
                break;

            case "MANA":
                jugador.getStats().recuperarMana(item.valor);
                objetivos.add(jugador);
                break;

            case "BUFF_VELOCIDAD":
                aplicarBuffVelocidad(item);
                objetivos.add(jugador);
                break;

            case "BUFF_ATAQUE":
                aplicarBuffDanio(item);
                objetivos.add(jugador);
                break;

            case "BUFF_DEFENSA":
                aplicarBuffDefensa(item);
                objetivos.add(jugador);
                break;
        }

        // ======================
        // CONSUMIR ITEM
        // ======================
        item.reducirCantidad(1);
        item.activarCooldown();

        jugador.getItems().registrarConsumo(item.id, 1);

        //=========================================================================
        //================== DEBUG ITEMS CONSUMIDOS ===============================
        Log.d(
                "ITEMS_CONSUMIDOS",
                "Consumidos actuales: " + jugador.getItems().getConsumidos()
        );
        //=========================================================================


        // ======================
        // EVENTO VISUAL / SONIDO
        // ======================
        if (listener != null) {
            listener.onItemUsado(item, objetivos);
        }
    }
}
