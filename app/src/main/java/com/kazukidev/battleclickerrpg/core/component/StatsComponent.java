package com.kazukidev.battleclickerrpg.core.component;

import com.kazukidev.battleclickerrpg.core.stats.*;

import java.util.List;

public class StatsComponent {

    private final BaseStats base;
    private final EquipmentComponent equipmentComponent;
    private final ModifierStats modifiers;
    private final Resources resources;

    public StatsComponent(BaseStats base, EquipmentComponent equipmentComponent) {
        this.base = base;
        this.equipmentComponent = equipmentComponent;
        this.modifiers = new ModifierStats();
        this.resources = new Resources(base.vidaMax + equipmentComponent.getTotalStats().vidaMax,
                base.manaMax + equipmentComponent.getTotalStats().manaMax);
    }

    public BaseStats getBase() {
        return base;
    }


    // ======================
    // UPDATE (buffs / debuffs)
    // ======================
    public void onTick() {
        modifiers.onTick();
        resources.onTick(this);
    }

    // ======================
    // CÁLCULO FINAL (INT)
    // ======================
    public int getVidaMaxFinal() {
        return calcularInt(base.vidaMax + equipmentComponent.getTotalStats().vidaMax, StatType.VIDA_MAX);
    }

    public int getManaMaxFinal(){
        return calcularInt(base.manaMax + equipmentComponent.getTotalStats().manaMax, StatType.MANA_MAX);
    }

    public int getAtaqueFinal() {
        return calcularInt(base.ataque + equipmentComponent.getTotalStats().ataque, StatType.ATAQUE);
    }

    public int getDefensaFinal() {
        return calcularInt(base.defensa + equipmentComponent.getTotalStats().defensa, StatType.DEFENSA);
    }

    public int getVelAtaqueMsFinal() {
        return calcularInt(base.velAtaqueMs + equipmentComponent.getTotalStats().velAtaqueMs, StatType.VEL_ATAQUE);
    }

    // ======================
    // CÁLCULO FINAL (FLOAT)
    // ======================
    public float getCriticoFinal() {
        return calcularFloat(base.porcentajeCritico + equipmentComponent.getTotalStats().porcentajeCritico, StatType.CRITICO);
    }

    public float getDanioCriticoFinal() {
        return calcularFloat(base.danioCritico + equipmentComponent.getTotalStats().danioCritico, StatType.DANIO_CRITICO);
    }

    public float getPunteriaFinal() {
        return calcularFloat(base.punteria + equipmentComponent.getTotalStats().punteria, StatType.PUNTERIA);
    }

    public float getEsquivaFinal() {
        return calcularFloat(base.esquiva + equipmentComponent.getTotalStats().esquiva, StatType.ESQUIVA);
    }

    // ======================
    // RECURSOS (vida / mana)
    // ======================
    public void recibirDanio(int dmg) {
        resources.recibirDanio(dmg);
    }

    public boolean estaMuerto() {
        return resources.estaMuerto();
    }

    public int getVidaActual() {
        return resources.getVidaActual();
    }

    public int getManaActual() {
        return resources.getManaActual();
    }

    // ======================
    // MODIFIERS
    // ======================
    public void addModifier(StatModifier modifier) {
        modifiers.addModifier(modifier);
    }

    // ======================
    // HELPERS INTERNOS
    // ======================
    private int calcularInt(int baseValue, StatType type) {

        // CASO ESPECIAL: VELOCIDAD DE ATAQUE (ms)
        if (type == StatType.VEL_ATAQUE) {
            float multiplier = 1f;

            for (StatModifier m : modifiers.getModifiers()) {
                if (m.stat == type && m.porcentaje) {
                    multiplier *= (1f + m.valor);
                }
            }

            int result = Math.round(baseValue * multiplier);

            // límite de seguridad (ej. mínimo 100 ms)
            return Math.max(100, result);
        }

        // RESTO DE STATS (normal)
        float extra = 0f;
        for (StatModifier m : modifiers.getModifiers()) {
            if (m.stat == type) {
                extra += m.porcentaje
                        ? baseValue * m.valor
                        : m.valor;
            }
        }
        return Math.max(0, Math.round(baseValue + extra));
    }

    private float calcularFloat(float baseValue, StatType type) {
        float extra = 0f;
        for (StatModifier m : modifiers.getModifiers()) {
            if (m.stat == type) {
                extra += m.porcentaje
                        ? baseValue * m.valor
                        : m.valor;
            }
        }
        return Math.max(0f, baseValue + extra);
    }

    public float getVidaRegenFinal() {
        return calcularFloat(
                base.vidaRegen + equipmentComponent.getTotalStats().vidaRegen,
                StatType.VIDA_REGEN
        );
    }

    public float getManaRegenFinal() {
        return calcularFloat(
                base.manaRegen + equipmentComponent.getTotalStats().manaRegen,
                StatType.MANA_REGEN
        );
    }

    // ======================
    // CURACIÓN
    // ======================
    public void curar(int cantidad) {
        resources.curar(cantidad, getVidaMaxFinal());
    }
    public void curarPorcentaje(int porcentaje) {
        resources.curarPorcentaje(porcentaje, getVidaMaxFinal());
    }

    // ======================
    // MANÁ
    // ======================
    public boolean tieneMana(int cantidad) {
        return resources.getManaActual() >= cantidad;
    }

    public boolean gastarMana(int cantidad) {
        if (!tieneMana(cantidad)) return false;
        resources.gastarMana(cantidad);
        return true;
    }

    public void recuperarMana(int cantidad) {
        resources.recuperarMana(cantidad, getManaMaxFinal());
    }

    public List<StatModifier> getActiveModifiers() {
        return modifiers.getModifiers();
    }

    public void applyEquipmentStats(EquipmentStats equipmentStats) {
        equipmentComponent.getTotalStats().clear();
        equipmentComponent.getTotalStats().vidaMax = equipmentStats.vidaMax;
        equipmentComponent.getTotalStats().manaMax = equipmentStats.manaMax;
        equipmentComponent.getTotalStats().ataque = equipmentStats.ataque;
        equipmentComponent.getTotalStats().defensa = equipmentStats.defensa;
        equipmentComponent.getTotalStats().velAtaqueMs = equipmentStats.velAtaqueMs;
        equipmentComponent.getTotalStats().porcentajeCritico = equipmentStats.porcentajeCritico;
        equipmentComponent.getTotalStats().danioCritico = equipmentStats.danioCritico;
        equipmentComponent.getTotalStats().punteria = equipmentStats.punteria;
        equipmentComponent.getTotalStats().esquiva = equipmentStats.esquiva;
        equipmentComponent.getTotalStats().vidaRegen = equipmentStats.vidaRegen;
        equipmentComponent.getTotalStats().manaRegen = equipmentStats.manaRegen;
    }

}
