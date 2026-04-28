package com.kazukidev.battleclickerrpg.core.component;

import com.kazukidev.battleclickerrpg.core.entity.Equipment;
import com.kazukidev.battleclickerrpg.core.stats.EquipmentStats;

import java.util.EnumMap;
import java.util.Map;

public class EquipmentComponent {

    private final Map<EquipmentSlot, Equipment> equipped =
            new EnumMap<>(EquipmentSlot.class);

    private final EquipmentStats totalStats = new EquipmentStats();

    // ======================
    // EQUIPAR
    // ======================
    public void equip(EquipmentSlot slot, Equipment item) {
        if (item == null || slot == null) return;

        // Seguridad extra
        if (item.slot != slot) {
            throw new IllegalArgumentException(
                    "Intentando equipar " + item.slot + " en slot " + slot
            );
        }

        Equipment anterior = equipped.remove(slot);
        if (anterior != null) {
            removeStats(anterior.stats);
        }

        equipped.put(slot, item);
        addStats(item.stats);
    }

    // ======================
    // DESEQUIPAR
    // ======================
    public void unequip(EquipmentSlot slot) {
        Equipment actual = equipped.remove(slot);
        if (actual != null) {
            removeStats(actual.stats);
        }
    }

    // ======================
    // CONSULTAS
    // ======================
    public Equipment getEquipped(EquipmentSlot slot) {
        return equipped.get(slot);
    }

    public Map<EquipmentSlot, Equipment> getAllEquipped() {
        return equipped;
    }

    public EquipmentStats getTotalStats() {
        return totalStats;
    }

    // ======================
    // STATS INTERNOS
    // ======================
    private void addStats(EquipmentStats s) {
        totalStats.vidaMax += s.vidaMax;
        totalStats.manaMax += s.manaMax;
        totalStats.ataque += s.ataque;
        totalStats.defensa += s.defensa;
        totalStats.velAtaqueMs += s.velAtaqueMs;

        totalStats.porcentajeCritico += s.porcentajeCritico;
        totalStats.danioCritico += s.danioCritico;
        totalStats.punteria += s.punteria;
        totalStats.esquiva += s.esquiva;

        totalStats.vidaRegen += s.vidaRegen;
        totalStats.manaRegen += s.manaRegen;
    }

    private void removeStats(EquipmentStats s) {
        totalStats.vidaMax -= s.vidaMax;
        totalStats.manaMax -= s.manaMax;
        totalStats.ataque -= s.ataque;
        totalStats.defensa -= s.defensa;
        totalStats.velAtaqueMs -= s.velAtaqueMs;

        totalStats.porcentajeCritico -= s.porcentajeCritico;
        totalStats.danioCritico -= s.danioCritico;
        totalStats.punteria -= s.punteria;
        totalStats.esquiva -= s.esquiva;

        totalStats.vidaRegen -= s.vidaRegen;
        totalStats.manaRegen -= s.manaRegen;
    }
}
