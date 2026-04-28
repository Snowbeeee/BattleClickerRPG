package com.kazukidev.battleclickerrpg.core.component;

import com.kazukidev.battleclickerrpg.core.entity.Item;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class ItemJugadorComponent {

    private final Map<Integer, Item> itemsPorSlot = new HashMap<>();
    private final Map<Integer, Integer> consumidos = new HashMap<>();

    public void equiparItem(int slot, Item item) {
        itemsPorSlot.put(slot, item);
    }

    public Item getItemEnSlot(int slot) {
        return itemsPorSlot.get(slot);
    }

    public Collection<Item> getItems() {
        return itemsPorSlot.values();
    }

    public void registrarConsumo(int itemId, int cantidad) {
        consumidos.merge(itemId, cantidad, Integer::sum);
    }
    public Map<Integer, Integer> getConsumidos() {
        return consumidos;
    }

    public void limpiarConsumidos() {
        consumidos.clear();
    }
}
