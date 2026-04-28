package com.kazukidev.battleclickerrpg.core.services;

import com.kazukidev.battleclickerrpg.DTO.EquipmentRewardDTO;
import com.kazukidev.battleclickerrpg.DTO.ItemRewardDTO;
import com.kazukidev.battleclickerrpg.DTO.RewardResult;
import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.data.dao.*;
import com.kazukidev.battleclickerrpg.data.model.EquipmentDefModel;
import com.kazukidev.battleclickerrpg.data.model.FaseExpModel;
import com.kazukidev.battleclickerrpg.data.model.ItemDefModel;

import java.util.Random;

public class RewardService {

    private final ItemDefDao itemDefDao;
    private final EquipmentDefDao equipmentDefDao;
    private final FaseExpDao faseExpDao;
    private final FaseItemDropDao itemDropDao;
    private final FaseEquipmentDropDao equipmentDropDao;
    private final JugadorItemDao jugadorItemDao;
    private final JugadorEquipmentDao jugadorEquipmentDao;
    private final LevelService levelService;

    private final Random rng = new Random();

    public RewardService(
            FaseExpDao faseExpDao,
            FaseItemDropDao itemDropDao,
            FaseEquipmentDropDao equipmentDropDao,
            JugadorItemDao jugadorItemDao,
            JugadorEquipmentDao jugadorEquipmentDao,
            ItemDefDao itemDefDao,
            EquipmentDefDao equipmentDefDao,
            LevelService levelService
    ) {
        this.faseExpDao = faseExpDao;
        this.itemDropDao = itemDropDao;
        this.equipmentDropDao = equipmentDropDao;
        this.jugadorItemDao = jugadorItemDao;
        this.jugadorEquipmentDao = jugadorEquipmentDao;
        this.itemDefDao = itemDefDao;
        this.equipmentDefDao = equipmentDefDao;
        this.levelService = levelService;
    }

    public RewardResult calcularRecompensasFase(int faseId, Jugador jugador) {

        RewardResult result = new RewardResult();

        // EXP y ORO
        FaseExpModel reward = faseExpDao.getByFase(faseId);

        double expNueva;

        if(faseId < jugador.getFaseDesbloqueada()){
            expNueva = reward.exp * 0.2;
        }
        else{
            expNueva = reward.exp;
        }

        result.exp = (int) expNueva;


        double oroNuevo;

        if(faseId < jugador.getFaseDesbloqueada()){
            oroNuevo = reward.oro * 0.4;
        }
        else{
            oroNuevo = reward.oro;
        }

        result.oro = (int) oroNuevo;

        // ITEMS
        for (var drop : itemDropDao.getByFase(faseId)) {

            if (rng.nextFloat() <= drop.probabilidad) {

                int cantidad = rng.nextInt(
                        drop.cantidadMax - drop.cantidadMin + 1
                ) + drop.cantidadMin;

                ItemDefModel def = itemDefDao.getById(drop.itemId);

                ItemRewardDTO dto = new ItemRewardDTO();
                dto.id = def.id;
                dto.nombre = def.nombre;
                dto.iconKey = def.iconKey;
                dto.cantidad = cantidad;

                result.items.add(dto);
            }
        }

        // EQUIPMENT
        for (var drop : equipmentDropDao.getByFase(faseId)) {

            if (jugadorEquipmentDao.tieneEquipment(jugador.getId(), drop.equipmentId))
                continue;

            if (rng.nextFloat() <= drop.probabilidad) {

                EquipmentDefModel def = equipmentDefDao.getById(drop.equipmentId);

                EquipmentRewardDTO dto = new EquipmentRewardDTO();
                dto.id = def.id;
                dto.nombre = def.nombre;
                dto.iconKey = def.iconKey;

                result.equipment.add(dto);
            }
        }

        return result;
    }


    public void aplicarRewardResult(Jugador jugador, RewardResult result) {

        levelService.ganarExperiencia(jugador, result.exp);
        levelService.getJugadorDao()
                .actualizarOro(jugador.getId(), result.oro);

        for (ItemRewardDTO item : result.items) {
            jugadorItemDao.addCantidad(
                    jugador.getId(),
                    item.id,
                    item.cantidad
            );
        }

        for (EquipmentRewardDTO eq : result.equipment) {
            jugadorEquipmentDao.insert(
                    jugador.getId(),
                    eq.id
            );
        }
    }
}
