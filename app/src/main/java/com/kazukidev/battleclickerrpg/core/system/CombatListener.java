package com.kazukidev.battleclickerrpg.core.system;

import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.core.entity.Habilidad;
import com.kazukidev.battleclickerrpg.core.entity.Item;
import com.kazukidev.battleclickerrpg.core.entity.Personaje;

import java.util.List;

public interface CombatListener {
    void onOleadaStarted(List<Enemigo> enemigos);

    void onCombatWon();     // todas las oleadas completadas
    void onCombatLost();    // jugador muerto

    void onDamageDealt(Enemigo enemigo, int damage, boolean critico);
    void onDamageDealtSkill(Enemigo enemigo, int damage);
    void onEvaded(Enemigo enemigo);

    void onDebuffApplied(Enemigo objetivo, String nombre);
    void onHabilidadUsada(
            Habilidad habilidad,
            List<Enemigo> objetivos
    );
    void onItemUsado(Item item, List<Personaje> objetivos);

    void onEnemyAttack(Enemigo e);
    void onEnemyDied(Enemigo e);

    void onDamageDealtDebuff(Enemigo objetivo, int cantidad, String debuffName);

}