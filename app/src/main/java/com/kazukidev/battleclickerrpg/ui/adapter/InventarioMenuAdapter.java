package com.kazukidev.battleclickerrpg.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.data.dao.JugadorHabilidadDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorItemDao; // 1. IMPORT NECESARIO
import com.kazukidev.battleclickerrpg.data.model.EquipmentDefModel;
import com.kazukidev.battleclickerrpg.data.model.HabilidadDefModel;
import com.kazukidev.battleclickerrpg.data.model.ItemDefModel;

import java.util.List;
import java.util.Map;

public class InventarioMenuAdapter extends RecyclerView.Adapter<InventarioMenuAdapter.ViewHolder> {

    private final String tipo;
    private final String tipo2;

    private final List<?> listaFiltrada;

    private final OnInventarioItemClickListener listener;

    private final Map<String, Integer> equipamientoEquipado;
    private final Map<Integer, Integer> itemsEquipados;
    private final Map<Integer, Integer> habilidadesEquipadas;

    private final int slotActual;

    private final JugadorHabilidadDao jugadorHabilidadDao;
    private final JugadorItemDao jugadorItemDao; // 2. VARIABLE DAO
    private final int jugadorId;

    public InventarioMenuAdapter(List<?> lista,
                                 String tipo,
                                 String tipo2,
                                 OnInventarioItemClickListener listener,
                                 int slotActual,
                                 Map<String, Integer> equipamientoEquipado,
                                 Map<Integer, Integer> itemsEquipados,
                                 Map<Integer, Integer> habilidadesEquipadas,
                                 JugadorHabilidadDao jugadorHabilidadDao,
                                 JugadorItemDao jugadorItemDao, // 3. PARAMETRO CONSTRUCTOR
                                 int jugadorId) {

        this.tipo = tipo;
        this.tipo2 = tipo2;
        this.listener = listener;
        this.slotActual = slotActual;
        this.equipamientoEquipado = equipamientoEquipado;
        this.itemsEquipados = itemsEquipados;
        this.habilidadesEquipadas = habilidadesEquipadas;
        this.jugadorHabilidadDao = jugadorHabilidadDao;
        this.jugadorItemDao = jugadorItemDao; // 4. ASIGNACION
        this.jugadorId = jugadorId;

        if ("equipamiento".equals(tipo) && tipo2 != null) {
            this.listaFiltrada = filtrarEquipamientoPorSlot(lista, tipo2);
        } else {
            this.listaFiltrada = lista;
        }
    }

    private List<EquipmentDefModel> filtrarEquipamientoPorSlot(List<?> lista, String tipo2) {
        List<EquipmentDefModel> result = new java.util.ArrayList<>();
        for (Object o : lista) {
            EquipmentDefModel e = (EquipmentDefModel) o;
            if (e.slot != null && e.slot.equalsIgnoreCase(tipo2)) {
                result.add(e);
            }
        }
        return result;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Context context = holder.itemView.getContext();

        // 5. LIMPIEZA INICIAL (Por seguridad visual)
        if (holder.txtCantidad != null) holder.txtCantidad.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            Object item = listaFiltrada.get(position);
            listener.onItemClick(item, tipo);
        });

        holder.btnRemove.setOnClickListener(v -> {
            Object item = listaFiltrada.get(position);
            listener.onRemoveClick(item, tipo);
        });

        switch (tipo) {
            case "equipamiento": {
                EquipmentDefModel e = (EquipmentDefModel) listaFiltrada.get(position);
                holder.name.setText(InventoryUtils.getNombreTraducido(context, e.nombre, "equipamiento"));
                holder.stats.setText(buildEquipmentStats(context, e));
                setIcon(holder.icon, e.iconKey);

                boolean estaEquipado = equipamientoEquipado.containsKey(e.slot)
                        && equipamientoEquipado.get(e.slot) == e.id;

                holder.btnRemove.setVisibility(estaEquipado ? View.VISIBLE : View.GONE);
                break;
            }

            case "item": {
                ItemDefModel i = (ItemDefModel) listaFiltrada.get(position);
                holder.name.setText(InventoryUtils.getNombreTraducido(context, i.nombre, "item"));
                holder.stats.setText(buildItemStats(context, i));
                setIcon(holder.icon, i.iconKey);

                Integer itemEnEsteSlot = itemsEquipados.get(slotActual);
                boolean estaEquipadoEnEsteSlot = itemEnEsteSlot != null && itemEnEsteSlot == i.id;

                holder.btnRemove.setVisibility(estaEquipadoEnEsteSlot ? View.VISIBLE : View.GONE);

                // 6. LOGICA DE CANTIDAD (SOLO AQUI)
                if (jugadorItemDao != null) {
                    int cantidad = jugadorItemDao.getCantidad(jugadorId, i.id);
                    holder.txtCantidad.setText("x" + cantidad);
                    holder.txtCantidad.setVisibility(View.VISIBLE);
                }
                break;
            }

            case "habilidad": {
                HabilidadDefModel h = (HabilidadDefModel) listaFiltrada.get(position);
                holder.name.setText(InventoryUtils.getNombreTraducido(context, h.nombre, "habilidad"));
                holder.stats.setText(buildHabilidadStats(context, h));
                setIcon(holder.icon, h.iconKey);

                Integer habilidadEnEsteSlot = habilidadesEquipadas.get(slotActual);
                boolean estaEquipadaEnEsteSlot = habilidadEnEsteSlot != null && habilidadEnEsteSlot == h.id;

                holder.btnRemove.setVisibility(estaEquipadaEnEsteSlot ? View.VISIBLE : View.GONE);
                break;
            }
        }
    }

    @Override
    public int getItemCount() {
        return listaFiltrada.size();
    }

    private void setIcon(ImageView imageView, String iconKey) {
        if (iconKey == null) {
            imageView.setImageResource(R.drawable.ic_placeholder);
            return;
        }
        int resId = imageView.getContext().getResources().getIdentifier(
                iconKey, "drawable", imageView.getContext().getPackageName());
        imageView.setImageResource(resId != 0 ? resId : R.drawable.ic_placeholder);
    }

    // --- MÉTODOS DE CONSTRUCCIÓN DE STATS ---

    private String buildEquipmentStats(Context context, EquipmentDefModel e) {
        StringBuilder sb = new StringBuilder();

        appendStat(sb, context, R.string.stat_vida_max, e.vidaMax);
        appendStat(sb, context, R.string.stat_mana_max, e.manaMax);
        appendStat(sb, context, R.string.stat_ataque, e.ataque);
        appendStat(sb, context, R.string.stat_defensa, e.defensa);
        appendStat(sb, context, R.string.stat_vel_ataque, e.velAtaque);
        appendStat(sb, context, R.string.stat_critico, e.critico);
        appendStat(sb, context, R.string.stat_danio_critico, e.danioCritico);
        appendStat(sb, context, R.string.stat_punteria, e.punteria);
        appendStat(sb, context, R.string.stat_esquiva, e.esquiva);
        appendStat(sb, context, R.string.stat_vida_regen, e.vidaRegen);
        appendStat(sb, context, R.string.stat_mana_regen, e.manaRegen);

        return sb.toString().trim();
    }

    private void appendStat(StringBuilder sb, Context context, int resId, float value) {
        if (value > 0) {
            String valorFormateado;
            if (value == (long) value) {
                valorFormateado = String.format("%d", (long) value);
            } else {
                valorFormateado = String.valueOf(value);
            }
            sb.append(context.getString(resId, valorFormateado)).append("\n");
        }
    }

    private String buildItemStats(Context context, ItemDefModel i) {
        int cooldownSegundos = i.cooldownMs / 1000;
        StringBuilder sb = new StringBuilder();


        if (i.valor > 0) {
            if(i.tipo.equals("ELIXIR_VIDA") || i.tipo.equals("BUFF_VELOCIDAD") ||
                    i.tipo.equals("BUFF_ATAQUE") || i.tipo.equals("BUFF_DEFENSA") ){
                sb.append(context.getString(R.string.item_attr_valor, String.valueOf(i.valor))).append("%").append("\n");
            } else{
                sb.append(context.getString(R.string.item_attr_valor, String.valueOf(i.valor))).append("\n");
            }

        }


        if (cooldownSegundos > 0) {
            sb.append(context.getString(R.string.stats_cooldown))
                    .append(": ")
                    .append(cooldownSegundos)
                    .append("s");
        }
        return sb.toString().trim();
    }

    private String buildHabilidadStats(Context context, HabilidadDefModel h) {
        long cooldownSegundos = h.cooldownMs / 1000;
        int valorCalculado = jugadorHabilidadDao.getValorHabilidadSegunNivel(jugadorId, h.id);

        StringBuilder sb = new StringBuilder();

        sb.append(context.getString(R.string.item_attr_valor, String.valueOf(valorCalculado))).append("\n");

        if (h.manaCost > 0) {
            sb.append(context.getString(R.string.stats_mana))
                    .append(": ")
                    .append(h.manaCost)
                    .append("\n");
        }

        if (cooldownSegundos > 0) {
            sb.append(context.getString(R.string.stats_cooldown))
                    .append(": ")
                    .append(cooldownSegundos)
                    .append("s");
        }

        return sb.toString().trim();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView name;
        TextView stats;
        ImageButton btnRemove;
        TextView txtCantidad; // 7. NUEVO CAMPO VIEW

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.icon);
            name = itemView.findViewById(R.id.name);
            stats = itemView.findViewById(R.id.stats);
            btnRemove = itemView.findViewById(R.id.btnRemove);
            txtCantidad = itemView.findViewById(R.id.txtCantidadCard); // 8. BINDING
        }
    }
}