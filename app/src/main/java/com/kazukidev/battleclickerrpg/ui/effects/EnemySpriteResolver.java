package com.kazukidev.battleclickerrpg.ui.effects;

import com.kazukidev.battleclickerrpg.core.entity.Enemigo;

public class EnemySpriteResolver {

    public static String resolve(Enemigo enemigo) {

        String base = enemigo.getSpriteName(); // ya SIN extensión

        switch (enemigo.getVisualState()) {
            case ATTACK:
                return base + "_a";
            case HIT:
                return base + "_r";
            case DEAD:
                return base + "_d";
            default:
                return base;
        }
    }
}