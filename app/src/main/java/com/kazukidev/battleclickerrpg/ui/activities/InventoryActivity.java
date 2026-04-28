package com.kazukidev.battleclickerrpg.ui.activities;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.content.Intent;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.core.manager.GameExtras;
import com.kazukidev.battleclickerrpg.data.AjustesManager;
import com.kazukidev.battleclickerrpg.data.dao.JugadorEquipmentDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorEquipmentEquipadoDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorHabilidadDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorHabilidadEquipadaDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorItemDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorItemEquipadoDao;
import com.kazukidev.battleclickerrpg.data.model.EquipmentDefModel;
import com.kazukidev.battleclickerrpg.data.model.HabilidadDefModel;
import com.kazukidev.battleclickerrpg.data.model.ItemDefModel;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;
import com.kazukidev.battleclickerrpg.ui.adapter.InventarioMenuAdapter;
import com.kazukidev.battleclickerrpg.ui.adapter.OnInventarioItemClickListener;

import java.util.List;
import java.util.Map;

public class InventoryActivity extends BaseActivity {

    // ----------------DAO--------------------------
    private JugadorEquipmentDao jugadorEquipmentDao;
    private JugadorItemDao jugadorItemDao;
    private JugadorHabilidadDao jugadorHabilidadDao;
    private JugadorEquipmentEquipadoDao jugadorEquipmentEquipadoDao;
    private JugadorItemEquipadoDao jugadorItemEquipadoDao;
    private JugadorHabilidadEquipadaDao jugadorHabilidadEquipadaDao;

    // ----------------LISTAS--------------------------

    private List<EquipmentDefModel> listaEquipamiento;
    private List<ItemDefModel> listaItems;
    private List<HabilidadDefModel> listaHabilidades;

    private int jugadorId;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(AjustesManager.aplicarIdioma(newBase));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEquipamientoEnSlots();
        cargarHabilidadesEnSlots();
        cargarItemsEnSlots();
        hideSystemUI();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AjustesManager.aplicarIdioma(this);
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_inventory);
        hideSystemUI();

        jugadorId = getIntent().getIntExtra(GameExtras.EXTRA_JUGADOR_ID, -1);

        // ===== BOTÓN VER ESTADÍSTICAS =====
        ImageButton btnVerStats = findViewById(R.id.btnVerStats);
        btnVerStats.setOnClickListener(v -> {
            SoundManager.play("clickm");

            Intent intent = new Intent(InventoryActivity.this, PlayerStatsActivity.class);
            intent.putExtra(GameExtras.EXTRA_JUGADOR_ID, jugadorId);
            startActivity(intent);

            overridePendingTransition(0, 0);
        });
        // =================================

        inicializarDao();
        inicializarListas();

        // Cargar Slots Iniciales
        cargarEquipamientoEnSlots();
        cargarHabilidadesEnSlots();
        cargarItemsEnSlots();

        // Configurar Nombres e Iconos base
        setupSlotUI(R.id.layoutSlotWeapon, R.string.inv_slot_arma, listaEquipamiento, "equipamiento", "arma", -1);
        setupSlotUI(R.id.layoutSlotChest, R.string.inv_slot_pechera, listaEquipamiento, "equipamiento", "pechera", -1);
        setupSlotUI(R.id.layoutSlotRing, R.string.inv_slot_anillo, listaEquipamiento, "equipamiento", "anillo", -1);
        setupSlotUI(R.id.layoutSlotPants, R.string.inv_slot_pantalon, listaEquipamiento, "equipamiento", "pantalon", -1);

        setupSlotUI(R.id.layoutSlotSkill1, R.string.inv_slot_skill_1, listaHabilidades, "habilidad", null, 1);
        setupSlotUI(R.id.layoutSlotSkill2, R.string.inv_slot_skill_2, listaHabilidades, "habilidad", null, 2);

        setupSlotUI(R.id.layoutSlotItem1, R.string.inv_slot_item_1, listaItems, "item", null, 1);
        setupSlotUI(R.id.layoutSlotItem2, R.string.inv_slot_item_2, listaItems, "item", null, 2);

        Button btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(v -> {
            SoundManager.play("clickm");
            finish();
        });
    }



    private void inicializarDao(){
        GameDatabase dbHelper = new GameDatabase(this);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        jugadorEquipmentDao = new JugadorEquipmentDao(db);
        jugadorItemDao = new JugadorItemDao(db);
        jugadorHabilidadDao = new JugadorHabilidadDao(db);
        jugadorEquipmentEquipadoDao = new JugadorEquipmentEquipadoDao(db);
        jugadorItemEquipadoDao = new JugadorItemEquipadoDao(db);
        jugadorHabilidadEquipadaDao = new JugadorHabilidadEquipadaDao(db);
    }

    private void inicializarListas(){
        listaEquipamiento = jugadorEquipmentDao.getEquipamientoDeJugador(jugadorId);
        listaItems = jugadorItemDao.getConsumiblesDeJugador(jugadorId);
        listaHabilidades = jugadorHabilidadDao.getHabilidadesModelDeJugador(jugadorId);
    }

    private void setupSlotUI(int includeId, int stringResId, List<?> lista, String tipo, String tipo2, int slot) {
        View includedLayout = findViewById(includeId);
        TextView lblSlot = includedLayout.findViewById(R.id.lblSlot);
        lblSlot.setText(getString(stringResId));

        ImageButton btn = includedLayout.findViewById(R.id.imgSlot);
        includedLayout.setOnClickListener(v -> {
            SoundManager.play("maximizar");
            openBottomSheet(lista, tipo, tipo2, slot);});
        btn.setOnClickListener(v -> {
            SoundManager.play("maximizar");
            openBottomSheet(lista, tipo, tipo2, slot);
        });
    }

    private void openBottomSheet(List<?> lista, String tipo, String tipo2, int slot) {
        // 1. Preparar datos de equipamiento actual
        Map<Integer, Integer> habilidadesEquipadas = jugadorHabilidadEquipadaDao.getEquipadas(jugadorId);
        Map<Integer, Integer> itemsEquipados = jugadorItemEquipadoDao.getEquipadas(jugadorId);
        Map<String, Integer> equipamientoEquipado = jugadorEquipmentEquipadoDao.getEquipadas(jugadorId);

        // 2. Crear el Dialog
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_inventory, null);
        dialog.setContentView(view);

        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                hideSystemUI(dialog.getWindow());
            }
        });

        dialog.setOnDismissListener(d -> {
            hideSystemUI();
            SoundManager.play("minimizar");
        });

        RecyclerView recycler = view.findViewById(R.id.recycler);

        // ====================================================================================
        // LÓGICA DE COLUMNAS AVANZADA (MÓVIL vs TABLET vs HORIZONTAL)
        // ====================================================================================

        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        float screenWidthDp = displayMetrics.widthPixels / displayMetrics.density;
        boolean isLandscape = getResources().getConfiguration().orientation
                == android.content.res.Configuration.ORIENTATION_LANDSCAPE;

        int anchoTarjetaDeseado;
        if (screenWidthDp >= 600) {
            anchoTarjetaDeseado = 220;
        } else if (isLandscape) {
            anchoTarjetaDeseado = 170;
        } else {
            anchoTarjetaDeseado = 110;
        }

        int numColumnas = calculateNoOfColumns(this, anchoTarjetaDeseado);
        recycler.setLayoutManager(new GridLayoutManager(this, numColumnas));
        // ====================================================================================

        // 3. Configurar Adaptador
        InventarioMenuAdapter adapter = new InventarioMenuAdapter(
                lista, tipo, tipo2,
                new OnInventarioItemClickListener() {
                    @Override
                    public void onItemClick(Object item, String tipoClick) {
                        switch (tipoClick) {
                            case "equipamiento":
                                equiparEquipo((EquipmentDefModel) item, ((EquipmentDefModel) item).slot);
                                cargarEquipamientoEnSlots();
                                break;

                            case "item":
                                gestionarEquipamientoItem((ItemDefModel) item, slot);
                                cargarItemsEnSlots();
                                break;

                            case "habilidad":
                                gestionarEquipamientoHabilidad((HabilidadDefModel) item, slot);
                                cargarHabilidadesEnSlots();
                                break;
                        }
                        dialog.dismiss();
                    }

                    @Override
                    public void onRemoveClick(Object item, String tipoClick) {
                        switch (tipoClick) {
                            case "equipamiento":
                                desequiparEquipo((EquipmentDefModel) item);
                                cargarEquipamientoEnSlots();
                                break;
                            case "item":
                                desequiparItem((ItemDefModel) item);
                                cargarItemsEnSlots();
                                break;
                            case "habilidad":
                                desequiparHabilidad((HabilidadDefModel) item);
                                cargarHabilidadesEnSlots();
                                break;
                        }
                        dialog.dismiss();
                    }
                },
                slot,
                equipamientoEquipado,
                itemsEquipados,
                habilidadesEquipadas,
                jugadorHabilidadDao,
                jugadorItemDao,
                jugadorId
        );

        recycler.setAdapter(adapter);
        dialog.show();



        // 4. Expandir el BottomSheet al abrirse
        View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
            int halfHeight = getResources().getDisplayMetrics().heightPixels / 2;
            behavior.setPeekHeight(halfHeight);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    // ==========================================
    //  LÓGICA DE INTERCAMBIO (SWAP)
    // ==========================================

    private void gestionarEquipamientoItem(ItemDefModel nuevoItem, int slotDestino) {
        int slotOrigen = -1;
        Map<Integer, Integer> equipados = jugadorItemEquipadoDao.getEquipadas(jugadorId);

        for (Map.Entry<Integer, Integer> entry : equipados.entrySet()) {
            if (entry.getValue() == nuevoItem.id) {
                slotOrigen = entry.getKey();
                break;
            }
        }

        if (slotOrigen != -1 && slotOrigen != slotDestino) {
            Integer itemEnDestinoId = equipados.get(slotDestino);
            jugadorItemEquipadoDao.desequipar(jugadorId, nuevoItem.id);

            if (itemEnDestinoId != null) {
                jugadorItemEquipadoDao.desequipar(jugadorId, itemEnDestinoId);
            }

            equiparItem(nuevoItem, slotDestino);

            if (itemEnDestinoId != null) {
                ItemDefModel itemViejo = jugadorItemDao.getById(itemEnDestinoId);
                if (itemViejo != null) {
                    equiparItem(itemViejo, slotOrigen);
                }
            }
        } else {
            equiparItem(nuevoItem, slotDestino);
        }
    }

    private void gestionarEquipamientoHabilidad(HabilidadDefModel nuevaHabilidad, int slotDestino) {
        int slotOrigen = -1;
        Map<Integer, Integer> equipadas = jugadorHabilidadEquipadaDao.getEquipadas(jugadorId);

        for (Map.Entry<Integer, Integer> entry : equipadas.entrySet()) {
            if (entry.getValue() == nuevaHabilidad.id) {
                slotOrigen = entry.getKey();
                break;
            }
        }

        if (slotOrigen != -1 && slotOrigen != slotDestino) {
            Integer habilidadEnDestinoId = equipadas.get(slotDestino);
            jugadorHabilidadEquipadaDao.desequipar(jugadorId, nuevaHabilidad.id);

            if (habilidadEnDestinoId != null) {
                jugadorHabilidadEquipadaDao.desequipar(jugadorId, habilidadEnDestinoId);
            }

            equiparHabilidad(nuevaHabilidad, slotDestino);

            if (habilidadEnDestinoId != null) {
                HabilidadDefModel habilidadVieja = jugadorHabilidadDao.getById(habilidadEnDestinoId);
                if (habilidadVieja != null) {
                    equiparHabilidad(habilidadVieja, slotOrigen);
                }
            }
        } else {
            equiparHabilidad(nuevaHabilidad, slotDestino);
        }
    }

    private void equiparEquipo(EquipmentDefModel e, String slot) { jugadorEquipmentEquipadoDao.equipar(jugadorId,slot,e.id); }
    private void equiparItem(ItemDefModel i, int slot) { jugadorItemEquipadoDao.equipar(jugadorId,slot,i.id); }
    private void equiparHabilidad(HabilidadDefModel h, int slot) { jugadorHabilidadEquipadaDao.equipar(jugadorId, slot, h.id); }
    private void desequiparEquipo(EquipmentDefModel e){ jugadorEquipmentEquipadoDao.desequipar(jugadorId,e.id); }
    private void desequiparItem(ItemDefModel i) { jugadorItemEquipadoDao.desequipar(jugadorId, i.id); }
    private void desequiparHabilidad(HabilidadDefModel h) { jugadorHabilidadEquipadaDao.desequipar(jugadorId, h.id); }

    // ==========================================
    //  CARGA DE DATOS E ICONOS
    // ==========================================

    private void cargarEquipamientoEnSlots() {
        actualizarIconoSlot(R.id.layoutSlotWeapon, jugadorEquipmentEquipadoDao.getEquipamientoIdEnSlot(jugadorId, "ARMA"), "equip");
        actualizarIconoSlot(R.id.layoutSlotChest, jugadorEquipmentEquipadoDao.getEquipamientoIdEnSlot(jugadorId, "PECHERA"), "equip");
        actualizarIconoSlot(R.id.layoutSlotRing, jugadorEquipmentEquipadoDao.getEquipamientoIdEnSlot(jugadorId, "ANILLO"), "equip");
        actualizarIconoSlot(R.id.layoutSlotPants, jugadorEquipmentEquipadoDao.getEquipamientoIdEnSlot(jugadorId, "PANTALON"), "equip");
    }

    private void cargarHabilidadesEnSlots() {
        actualizarIconoSlot(R.id.layoutSlotSkill1, jugadorHabilidadEquipadaDao.getHabilidadIdEnSlot(jugadorId, "1"), "skill");
        actualizarIconoSlot(R.id.layoutSlotSkill2, jugadorHabilidadEquipadaDao.getHabilidadIdEnSlot(jugadorId, "2"), "skill");
    }

    private void cargarItemsEnSlots() {
        actualizarIconoSlot(R.id.layoutSlotItem1, jugadorItemEquipadoDao.getItemIdEnSlot(jugadorId, "1"), "item");
        actualizarIconoSlot(R.id.layoutSlotItem2, jugadorItemEquipadoDao.getItemIdEnSlot(jugadorId, "2"), "item");
    }

    private void actualizarIconoSlot(int includeId, Integer objectId, String tipo) {
        View includedLayout = findViewById(includeId);
        ImageButton btn = includedLayout.findViewById(R.id.imgSlot);
        TextView lblCantidad = includedLayout.findViewById(R.id.lblCantidadSlot);

        // 1. IMPORTANTE: Ocultar SIEMPRE al principio para limpiar el estado anterior
        lblCantidad.setVisibility(View.GONE);

        if (objectId == null) {
            btn.setImageResource(R.drawable.ic_placeholder);
            // Ya lo hemos ocultado arriba, así que aquí no hace falta hacer nada más
            return;
        }

        String iconKey = null;
        int cantidad = 0;

        switch (tipo) {
            case "equip":
                EquipmentDefModel e = jugadorEquipmentDao.getById(objectId);
                if (e != null) iconKey = e.iconKey;
                break;
            case "skill":
                HabilidadDefModel h = jugadorHabilidadDao.getById(objectId);
                if (h != null) iconKey = h.iconKey;
                break;
            case "item":
                ItemDefModel i = jugadorItemDao.getById(objectId);
                if (i != null) {
                    iconKey = i.iconKey;
                    cantidad = jugadorItemDao.getCantidad(jugadorId, objectId);

                    // Solo si encontramos el item real, mostramos el texto
                    lblCantidad.setText("x" + cantidad);
                    lblCantidad.setVisibility(View.VISIBLE);
                }
                break;
        }

        setIcon(btn, iconKey);
    }

    private void setIcon(ImageButton btn, String iconKey) {
        if (iconKey == null) {
            btn.setImageResource(R.drawable.ic_placeholder);
            return;
        }
        int resId = getResources().getIdentifier(iconKey, "drawable", getPackageName());
        btn.setImageResource(resId != 0 ? resId : R.drawable.ic_placeholder);
    }

    // ==========================================
    //  NUEVO MÉTODO PARA CALCULAR COLUMNAS
    // ==========================================
    public int calculateNoOfColumns(Context context, float columnWidthDp) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        float screenWidthDp = displayMetrics.widthPixels / displayMetrics.density;
        int noOfColumns = (int) (screenWidthDp / columnWidthDp);
        return Math.max(noOfColumns, 2);
    }

    private void hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            // Compatibilidad antigua
            View decorView = getWindow().getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }
    }


}