package com.kazukidev.battleclickerrpg.core.factory;

import com.kazukidev.battleclickerrpg.core.component.EquipmentComponent;
import com.kazukidev.battleclickerrpg.core.component.HabilidadEnemigoComponent;
import com.kazukidev.battleclickerrpg.core.component.StatsComponent;
import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.core.entity.Habilidad;
import com.kazukidev.battleclickerrpg.core.stats.BaseStats;
import com.kazukidev.battleclickerrpg.data.model.EnemigoDefModel;
import com.kazukidev.battleclickerrpg.data.model.EnemigoStatsModel;

import java.util.ArrayList;
import java.util.List;

public class EnemigoFactoryHelper {

    public static Enemigo build(
            EnemigoDefModel def,
            EnemigoStatsModel stats,
            List<Habilidad> habilidades
    ) {
        // ======================
        // BASE STATS
        // ======================
        BaseStats baseStats = new BaseStats(
                stats.vidaMax,
                stats.manaMax,
                stats.ataque,
                stats.defensa,
                stats.velAtaqueMs,
                stats.critico,
                stats.danioCritico,
                stats.punteria,
                stats.esquiva,
                stats.vidaRegen,
                stats.manaRegen
        );

        // ======================
        // STATS COMPONENT
        // ======================
        StatsComponent statsComponent =
                new StatsComponent(baseStats, new EquipmentComponent());

        // ======================
        // HABILIDADES
        // ======================
        HabilidadEnemigoComponent habilidadComponent =
                new HabilidadEnemigoComponent(
                        habilidades != null
                                ? habilidades
                                : new ArrayList<>()
                );

        // ======================
        // ENEMIGO FINAL
        // ======================
        return new Enemigo(
                def.nombre,
                def.spriteName,
                def.tipo,
                def.soundBase,
                statsComponent,
                habilidadComponent,
                Enemigo.AttackSpeedType.fromString(def.tipoVelocidad)
        );
    }
}
