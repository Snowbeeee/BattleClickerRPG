package com.kazukidev.battleclickerrpg.core.manager;

import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.core.entity.Habilidad;
import com.kazukidev.battleclickerrpg.core.entity.Item;
import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.core.entity.Personaje;
import com.kazukidev.battleclickerrpg.core.services.HabilidadPersistenceService;
import com.kazukidev.battleclickerrpg.core.services.ItemPersistenceService;
import com.kazukidev.battleclickerrpg.core.services.LevelService;
import com.kazukidev.battleclickerrpg.DTO.RewardResult;
import com.kazukidev.battleclickerrpg.core.services.RewardService;
import com.kazukidev.battleclickerrpg.core.system.CombatListener;


import java.util.List;


public class GameManager implements CombatListener {

    // ======================
    // SINGLETON
    // ======================
    private static GameManager instance;

    public static GameManager getInstance() {
        if (instance == null) instance = new GameManager();
        return instance;
    }

    // ======================
    // ESTADO
    // ======================
    private CombatSession currentCombat;
    private CombatListener externalListener;
    private int faseIdActual = -1;

    private boolean venimosDeCombate = false;

    public void setVenimosDeCombate(boolean venimos){
        this.venimosDeCombate = venimos;
    }

    public boolean venimosDeCombate() {
        return venimosDeCombate;
    }

    public void resetVenimosDeCombate() {
        venimosDeCombate = false;
    }

    public CombatListener getActiveCombatListener() { return externalListener; }

    // ======================
    // SERVICIOS
    // ======================
    private RewardService rewardService;
    private LevelService levelService;
    private ItemPersistenceService itemPersistenceService;
    private HabilidadPersistenceService habilidadPersistenceService;

    // ======================
    // RECOMPENSAS
    // ======================
    private RewardResult pendingRewards;

    // ======================
    // INIT
    // ======================
    public void initServices(
            RewardService rewardService,
            LevelService levelService,
            ItemPersistenceService itemPersistenceService,
            HabilidadPersistenceService habilidadPersistenceService
    ) {
        this.rewardService = rewardService;
        this.levelService = levelService;
        this.itemPersistenceService = itemPersistenceService;
        this.habilidadPersistenceService = habilidadPersistenceService;
    }

    // ======================
    // FLUJO DE COMBATE
    // ======================
    public void startCombat(
            CombatConfig config,
            int faseId,
            CombatListener listener
    ) {
        this.externalListener = listener;
        this.faseIdActual = faseId;
        this.pendingRewards = null;

        config.jugador.getItems().limpiarConsumidos();

        currentCombat = new CombatSession(config, this);
        currentCombat.start();
    }

    public CombatSession getCurrentCombat() {
        return currentCombat;
    }

    public int getFaseActual() {
        return faseIdActual;
    }

    public RewardResult getPendingRewards() {
        return pendingRewards;
    }

    public int getExpParaSiguienteNivel(Jugador jugador) {
        if (levelService == null) return 0;
        return levelService.getExpParaNivel(jugador.getNivel());
    }

    // ======================
    // COMBAT LISTENER
    // ======================
    @Override
    public void onOleadaStarted(List<Enemigo> enemigos) {
        if (externalListener != null)
            externalListener.onOleadaStarted(enemigos);
    }

    @Override
    public void onCombatWon() {

        if (currentCombat == null || rewardService == null) return;

        // CALCULAR RECOMPENSAS (NO aplicar)
        pendingRewards = rewardService.calcularRecompensasFase(
                faseIdActual,
                currentCombat.getJugador()
        );

        // Notificar a la UI
        if (externalListener != null)
            externalListener.onCombatWon();
    }

    @Override
    public void onCombatLost() {
        pendingRewards = null;

        if (externalListener != null)
            externalListener.onCombatLost();
    }

    // ======================
    // CONFIRMACIÓN (TRAS POPUP)
    // ======================
    public void confirmarVictoria() {
        venimosDeCombate = true;

        if (currentCombat == null || pendingRewards == null) return;

        Jugador jugador = currentCombat.getJugador();

        // ======================
        // APLICAR RECOMPENSAS
        // ======================
        rewardService.aplicarRewardResult(jugador, pendingRewards);

        // ======================
        // GUARDAR ITEMS USADOS POR TIPO (SOLO SI GANA)
        // ======================
        if (itemPersistenceService != null) {
            itemPersistenceService.persistirConsumos(jugador);
        }

        // ======================
        // GUARDAR HABILIDADES USADAS (SOLO SI GANA)
        // ======================
        if (habilidadPersistenceService != null) {
            habilidadPersistenceService.persistirUsos(jugador);
        }

        // ======================
        // PROGRESO DE NIVEL
        // ======================
        if (levelService != null) {
            levelService.procesarVictoriaFase(jugador, faseIdActual);
        }


        // ======================
        // LIMPIEZA
        // ======================
        limpiarEstadoCombate();
    }


    public void confirmarDerrota() {
        venimosDeCombate = true;
        limpiarEstadoCombate();
    }

    private void limpiarEstadoCombate() {
        pendingRewards = null;
        currentCombat = null;
        faseIdActual = -1;
    }

    // ======================
    // EVENTOS DE COMBATE
    // ======================
    @Override
    public void onDamageDealt(Enemigo objetivo, int cantidad, boolean critico) {
        if (externalListener != null)
            externalListener.onDamageDealt(objetivo, cantidad, critico);
    }

    @Override
    public void onEvaded(Enemigo objetivo) {
        if (externalListener != null)
            externalListener.onEvaded(objetivo);
    }

    @Override
    public void onDebuffApplied(Enemigo objetivo, String nombreDebuff) {
        if (externalListener != null)
            externalListener.onDebuffApplied(objetivo, nombreDebuff);
    }

    @Override
    public void onHabilidadUsada(Habilidad habilidad, List<Enemigo> objetivos) {
        if (externalListener != null)
            externalListener.onHabilidadUsada(habilidad, objetivos);
    }

    @Override
    public void onDamageDealtSkill(Enemigo objetivo, int cantidad) {
        if (externalListener != null)
            externalListener.onDamageDealtSkill(objetivo, cantidad);
    }

    @Override
    public void onItemUsado(Item item, List<Personaje> objetivos) {

        if (externalListener != null) {
            externalListener.onItemUsado(item, objetivos);
        }
    }



    public void onAppPaused() {
        if (currentCombat != null) {
            currentCombat.pause();
        }
    }

    public void onAppResumed() {
        if (currentCombat != null &&
                currentCombat.getState() == CombatState.EN_COMBATE) {
            currentCombat.resume();
        }
    }

    @Override
    public void onEnemyAttack(Enemigo enemigo) {
        if (externalListener != null) {
            externalListener.onEnemyAttack(enemigo);
        }
    }

    @Override
    public void onEnemyDied(Enemigo enemigo) {
        if (externalListener != null) {
            externalListener.onEnemyDied(enemigo);
        }
    }

    @Override
    public void onDamageDealtDebuff(
            Enemigo objetivo,
            int cantidad,
            String nombreDebuff
    ) {
        if (externalListener != null) {
            externalListener.onDamageDealtDebuff(
                    objetivo,
                    cantidad,
                    nombreDebuff
            );
        }
    }

    public void endCombat() {
        if (currentCombat != null) {
            currentCombat.stop();
            currentCombat = null;
        }
        externalListener = null;
        limpiarEstadoCombate();
    }

}
