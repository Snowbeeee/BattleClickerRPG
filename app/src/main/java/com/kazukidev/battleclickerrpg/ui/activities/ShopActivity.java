package com.kazukidev.battleclickerrpg.ui.activities;

import android.content.Context;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull; // Importante
import androidx.appcompat.app.AppCompatActivity;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.core.manager.GameExtras;
import com.kazukidev.battleclickerrpg.data.AjustesManager;
import com.kazukidev.battleclickerrpg.data.dao.HabilidadDefDao;
import com.kazukidev.battleclickerrpg.data.dao.ItemDefDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorHabilidadDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorItemDao;
import com.kazukidev.battleclickerrpg.data.model.HabilidadDefModel;
import com.kazukidev.battleclickerrpg.data.model.ItemDefModel;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShopActivity extends BaseActivity {

    private int jugadorId;
    private JugadorDao jugadorDao;
    private ItemDefDao itemDefDao;
    private HabilidadDefDao habilidadDefDao;
    private JugadorItemDao jugadorItemDao;
    private JugadorHabilidadDao jugadorHabilidadDao;

    // UI
    private TextView txtOro;
    private Button btnVolver;

    // UI Tabs
    private Button btnTabItems, btnTabSkills;
    private LinearLayout layoutSectionItems, layoutSectionSkills;

    // Estado
    private int oroActual;
    private int currentTab = 0; // 0 = Items, 1 = Skills (Para recordar tras girar)
    private Map<Integer, Integer> cantidadesItems = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AjustesManager.aplicarIdioma(this);
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_shop);
        hideSystemUI();

        GameDatabase dbHelper = new GameDatabase(this);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        jugadorDao = new JugadorDao(db);
        itemDefDao = new ItemDefDao(db);
        jugadorItemDao = new JugadorItemDao(db);
        habilidadDefDao = new HabilidadDefDao(db);
        jugadorHabilidadDao = new JugadorHabilidadDao(db);

        jugadorId = getIntent().getIntExtra(GameExtras.EXTRA_JUGADOR_ID, -1);
        if (jugadorId == -1) { finish(); return; }

        initializeViews();

        // -----------------------------------
        // RECUPERACIÓN DE ESTADO (ROTACIÓN)
        // -----------------------------------
        if (savedInstanceState != null) {
            // Recuperamos oro y pestaña para que sea fluido
            oroActual = savedInstanceState.getInt("ORO_ACTUAL");
            currentTab = savedInstanceState.getInt("TAB_INDEX");

            // Aunque recuperamos el oro, recargamos los items de la BD
            // para asegurar que las cantidades están actualizadas
            refreshItemQuantitiesOnly();
        } else {
            // Carga inicial completa desde BD
            loadInitialData();
        }
        // -------------------------------------------------------------

        setupTabs();
        populateShop();

        // Restaurar la pestaña visualmente
        showTab(currentTab);

        btnVolver.setOnClickListener(v -> {
            SoundManager.play("clickm");
            finish();
        });
    }

    // ==========================================
    // GUARDAR ESTADO (EVITAR RESET AL GIRAR)
    // ==========================================
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("ORO_ACTUAL", oroActual);
        outState.putInt("TAB_INDEX", currentTab);
    }
    // ====================================================================

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(AjustesManager.aplicarIdioma(newBase));
    }

    private void initializeViews() {
        txtOro = findViewById(R.id.txtOroActualTienda);
        btnVolver = findViewById(R.id.btnVolverTienda);
        btnTabItems = findViewById(R.id.btnTabItems);
        btnTabSkills = findViewById(R.id.btnTabSkills);
        layoutSectionItems = findViewById(R.id.layoutSectionItems);
        layoutSectionSkills = findViewById(R.id.layoutSectionSkills);
    }

    private void setupTabs() {
        btnTabItems.setOnClickListener(v -> {
            SoundManager.play("cambio");
            showTab(0);
        });
        btnTabSkills.setOnClickListener(v -> {
            SoundManager.play("cambio");
            showTab(1);
        });
    }

    private void showTab(int tabIndex) {
        this.currentTab = tabIndex; // Guardamos en variable para el onSaveInstanceState

        layoutSectionItems.setVisibility(tabIndex == 0 ? View.VISIBLE : View.GONE);
        layoutSectionSkills.setVisibility(tabIndex == 1 ? View.VISIBLE : View.GONE);

        int colorActivo = Color.parseColor("#FFB74D");
        int colorInactivo = Color.parseColor("#2C2C2C");
        int txtActivo = Color.WHITE;
        int txtInactivo = Color.parseColor("#AAAAAA");

        updateTabButton(btnTabItems, tabIndex == 0, colorActivo, colorInactivo, txtActivo, txtInactivo);
        updateTabButton(btnTabSkills, tabIndex == 1, colorActivo, colorInactivo, txtActivo, txtInactivo);
    }

    private void updateTabButton(Button btn, boolean isActive, int colActive, int colInactive, int txtActive, int txtInactive) {
        btn.setBackgroundTintList(ColorStateList.valueOf(isActive ? colActive : colInactive));
        btn.setTextColor(isActive ? txtActive : txtInactive);
    }

    private void loadInitialData() {
        oroActual = jugadorDao.getDatosJugador(jugadorId).oro;
        refreshItemQuantitiesOnly();
        updateOroUI();
    }

    // Método auxiliar para recargar solo el mapa de cantidades
    private void refreshItemQuantitiesOnly() {
        List<ItemDefModel> allItems = itemDefDao.getAllItems();
        cantidadesItems.clear();
        for(ItemDefModel item : allItems) {
            cantidadesItems.put(item.id, jugadorItemDao.getCantidad(jugadorId, item.id));
        }
    }

    private void populateShop() {
        layoutSectionItems.removeAllViews();
        layoutSectionSkills.removeAllViews();

        // 1. CARGAR OBJETOS (ITEMS)
        List<ItemDefModel> items = itemDefDao.getAllItems();
        for (ItemDefModel item : items) {
            View itemView = LayoutInflater.from(this).inflate(R.layout.shop_item_row, layoutSectionItems, false);

            ImageView imgIcon = itemView.findViewById(R.id.imgItemIcon);
            TextView txtNombre = itemView.findViewById(R.id.txtItemNombre);
            TextView txtCantidad = itemView.findViewById(R.id.txtItemCantidad);
            TextView txtPrecio = itemView.findViewById(R.id.txtItemPrecio);
            Button btnComprar = itemView.findViewById(R.id.btnComprarItem);

            int iconId = getResources().getIdentifier(item.iconKey, "drawable", getPackageName());
            if (iconId != 0) imgIcon.setImageResource(iconId);
            else imgIcon.setImageResource(R.drawable.ic_launcher_background);

            String nombreTraducido = getTraducido(this, "activity_elegir_partida_item_name_", item.id, item.nombre);
            txtNombre.setText(nombreTraducido);

            TextView txtDescripcion = itemView.findViewById(R.id.txtItemDescripcion);

            String descTraducida = getTraducido(
                    this,
                    "activity_elegir_partida_item_desc_",
                    item.id,
                    ""
            );
            txtDescripcion.setText(descTraducida);

            int cantidad = cantidadesItems.getOrDefault(item.id, 0);
            txtCantidad.setText(getString(R.string.shop_item_cantidad, cantidad));
            txtPrecio.setText(item.precio + " " + getString(R.string.moneda_oro_simbolo));

            btnComprar.setOnClickListener(v -> {
                SoundManager.play("elegir");
                comprarItem(item, txtCantidad);
            });
            layoutSectionItems.addView(itemView);
        }

        // 2. CARGAR HABILIDADES (SKILLS)
        List<HabilidadDefModel> habilidades = habilidadDefDao.getAll();
        for (HabilidadDefModel habilidad : habilidades) {
            View itemView = LayoutInflater.from(this).inflate(R.layout.shop_item_row, layoutSectionSkills, false);

            ImageView imgIcon = itemView.findViewById(R.id.imgItemIcon);
            TextView txtNombre = itemView.findViewById(R.id.txtItemNombre);
            TextView txtCantidad = itemView.findViewById(R.id.txtItemCantidad);
            TextView txtPrecio = itemView.findViewById(R.id.txtItemPrecio);
            Button btnComprar = itemView.findViewById(R.id.btnComprarItem);

            int iconId = getResources().getIdentifier(habilidad.iconKey, "drawable", getPackageName());
            if (iconId != 0) imgIcon.setImageResource(iconId);
            else imgIcon.setImageResource(R.drawable.ic_launcher_background);

            String nombreTraducido = getTraducido(this, "activity_elegir_partida_skill_name_", habilidad.id, habilidad.nombre);
            txtNombre.setText(nombreTraducido);

            TextView txtDescripcion = itemView.findViewById(R.id.txtItemDescripcion);

            String descTraducida = getTraducido(
                    this,
                    "activity_elegir_partida_skill_desc_",
                    habilidad.id,
                    ""
            );
            txtDescripcion.setText(descTraducida);

            txtCantidad.setVisibility(View.GONE);
            txtPrecio.setText(habilidad.precio + " " + getString(R.string.moneda_oro_simbolo));

            btnComprar.setOnClickListener(v -> {
                SoundManager.play("elegir");
                comprarHabilidad(habilidad, txtCantidad);
            });
            layoutSectionSkills.addView(itemView);
        }

        updateAllButtonStates();
        updateOroUI(); // Asegurar que el oro se ve bien al rotar
    }

    private void comprarHabilidad(HabilidadDefModel habilidad, TextView txtCantidad) {
        if (oroActual >= habilidad.precio) {
            oroActual -= habilidad.precio;
            jugadorDao.actualizarOro(jugadorId, -habilidad.precio);
            jugadorHabilidadDao.addHabilidad(jugadorId, habilidad.id);

            updateOroUI();
            Toast.makeText(this, getString(R.string.shop_msg_comprado), Toast.LENGTH_SHORT).show();
            updateAllButtonStates();
        }
    }

    private void comprarItem(ItemDefModel item, TextView txtCantidad) {
        if (oroActual >= item.precio) {
            oroActual -= item.precio;
            jugadorDao.actualizarOro(jugadorId, -item.precio);

            int nuevaCantidad = cantidadesItems.getOrDefault(item.id, 0) + 1;
            cantidadesItems.put(item.id, nuevaCantidad);
            jugadorItemDao.addCantidad(jugadorId, item.id, 1);

            updateOroUI();
            txtCantidad.setText(getString(R.string.shop_item_cantidad, nuevaCantidad));
            Toast.makeText(this, getString(R.string.shop_msg_comprado), Toast.LENGTH_SHORT).show();
            updateAllButtonStates();

        } else {
            Toast.makeText(this, getString(R.string.shop_msg_oro_insuficiente), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateOroUI() {
        txtOro.setText(getString(R.string.activity_shop_oro, oroActual));
    }

    private void updateAllButtonStates() {
        // 1. Revisar ITEMS
        List<ItemDefModel> items = itemDefDao.getAllItems();
        for (int i = 0; i < layoutSectionItems.getChildCount(); i++) {
            if (i >= items.size()) break;

            View itemView = layoutSectionItems.getChildAt(i);
            Button btnComprar = itemView.findViewById(R.id.btnComprarItem);
            TextView txtPrecio = itemView.findViewById(R.id.txtItemPrecio);

            int precioItem = items.get(i).precio;

            if (oroActual >= precioItem) {
                btnComprar.setEnabled(true); btnComprar.setAlpha(1.0f);
                txtPrecio.setTextColor(Color.parseColor("#FFB74D"));
            } else {
                btnComprar.setEnabled(false); btnComprar.setAlpha(0.5f);
                txtPrecio.setTextColor(Color.parseColor("#FF5252"));
            }
        }

        // 2. Revisar HABILIDADES
        List<HabilidadDefModel> habilidades = habilidadDefDao.getAll();
        for (int i = 0; i < layoutSectionSkills.getChildCount(); i++) {
            if (i >= habilidades.size()) break;

            View itemView = layoutSectionSkills.getChildAt(i);
            Button btnComprar = itemView.findViewById(R.id.btnComprarItem);
            TextView txtPrecio = itemView.findViewById(R.id.txtItemPrecio);

            int precioSkill = habilidades.get(i).precio;
            boolean tieneHabilidad = jugadorHabilidadDao.tieneHabilidad(jugadorId, habilidades.get(i).id);

            if(tieneHabilidad){
                btnComprar.setEnabled(false);
                btnComprar.setAlpha(0.5f);
                txtPrecio.setTextColor(Color.parseColor("#FFB74D"));

                int resId = this.getResources().getIdentifier("shop_msg_comprado", "string", this.getPackageName());
                if (resId != 0) txtPrecio.setText(this.getString(resId));
            } else {
                if (oroActual >= precioSkill) {
                    btnComprar.setEnabled(true); btnComprar.setAlpha(1.0f);
                    txtPrecio.setTextColor(Color.parseColor("#FFB74D"));
                } else {
                    btnComprar.setEnabled(false); btnComprar.setAlpha(0.5f);
                    txtPrecio.setTextColor(Color.parseColor("#FF5252"));
                }
            }
        }
    }

    private String getTraducido(Context context, String prefix, int id, String defaultName) {
        try {
            String key = prefix + id;
            int resId = context.getResources().getIdentifier(key, "string", context.getPackageName());
            if (resId != 0) return context.getString(resId);
        } catch (Exception e) { e.printStackTrace(); }
        return defaultName;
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