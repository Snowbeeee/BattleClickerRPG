package com.kazukidev.battleclickerrpg.core.factory;


import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.core.entity.Habilidad;
import com.kazukidev.battleclickerrpg.data.dao.EnemigoDefDao;
import com.kazukidev.battleclickerrpg.data.dao.EnemigoStatsDao;
import com.kazukidev.battleclickerrpg.data.model.EnemigoDefModel;
import com.kazukidev.battleclickerrpg.data.model.EnemigoStatsModel;

import java.util.List;
public class EnemigoFactory {

    private final EnemigoDefDao defDao;
    private final EnemigoStatsDao statsDao;

    public EnemigoFactory(
            EnemigoDefDao defDao,
            EnemigoStatsDao statsDao
    ) {
        this.defDao = defDao;
        this.statsDao = statsDao;
    }

    public Enemigo createFromDef(int enemigoDefId) {

        EnemigoDefModel def =
                defDao.getById(enemigoDefId);

        EnemigoStatsModel stats =
                statsDao.getByEnemigoId(enemigoDefId);

        return create(def, stats, List.of());
    }

    public Enemigo create(
            EnemigoDefModel def,
            EnemigoStatsModel stats,
            List<Habilidad> habilidades
    ) {
        return EnemigoFactoryHelper.build(def, stats, habilidades);
    }
}