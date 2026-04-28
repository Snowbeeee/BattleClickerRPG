package com.kazukidev.battleclickerrpg.core.stats;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ModifierStats {

    private final List<StatModifier> modifiers = new ArrayList<>();

    // ======================
    // AÑADIR MODIFICADOR
    // ======================
    public void addModifier(StatModifier modifier) {
        modifiers.add(modifier);
    }

    // ======================
    // TICK
    // ======================
    public void onTick() {
        Iterator<StatModifier> it = modifiers.iterator();
        while (it.hasNext()) {
            StatModifier mod = it.next();
            mod.onTick();

            if (mod.isExpired()) {
                it.remove();
            }
        }
    }

    // ======================
    // GETTERS
    // ======================
    public List<StatModifier> getModifiers() {
        return modifiers;
    }
}
