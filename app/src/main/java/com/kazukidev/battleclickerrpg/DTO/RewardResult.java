package com.kazukidev.battleclickerrpg.DTO;

import java.util.ArrayList;
import java.util.List;

public class RewardResult {

    public int exp;
    public int oro;

    public List<ItemRewardDTO> items = new ArrayList<>();
    public List<EquipmentRewardDTO> equipment = new ArrayList<>();

}