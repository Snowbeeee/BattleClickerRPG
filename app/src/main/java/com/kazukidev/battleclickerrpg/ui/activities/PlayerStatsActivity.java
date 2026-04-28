package com.kazukidev.battleclickerrpg.ui.activities;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.core.component.EquipmentSlot;
import com.kazukidev.battleclickerrpg.core.component.PasivasJugadorComponent;
import com.kazukidev.battleclickerrpg.core.component.StatsComponent;
import com.kazukidev.battleclickerrpg.core.entity.Equipment;
import com.kazukidev.battleclickerrpg.core.entity.Habilidad;
import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.core.manager.GameExtras;
import com.kazukidev.battleclickerrpg.data.AjustesManager;
import com.kazukidev.battleclickerrpg.data.dao.JugadorDao;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;
import com.kazukidev.battleclickerrpg.ui.adapter.InventoryUtils;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PlayerStatsActivity extends BaseActivity {

    private View statsOverlay;
    private View statsPanel;
    private ImageButton btnCerrar;
    private LinearLayout containerStats;
    private Jugador jugador;
    private JugadorDao jugadorDao;
    private int jugadorId;

    private String currentLanguageCode;

    // 1. Configuración de idioma antes de crear la vista
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(AjustesManager.aplicarIdioma(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Guardamos el idioma actual
        currentLanguageCode = getResources().getConfiguration().locale.getLanguage();

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_player_stats_overlay);
        hideSystemUI();

        GameDatabase dbHelper = new GameDatabase(this);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        jugadorDao = new JugadorDao(db);

        jugadorId = getIntent().getIntExtra(GameExtras.EXTRA_JUGADOR_ID, -1);
        if (jugadorId == -1) {
            finish();
            return;
        }

        jugador = jugadorDao.buildJugador(jugadorId);

        bindViews();
        fillStats();

        btnCerrar.setOnClickListener(v -> {
            SoundManager.play("clickm");
            cerrar();
        });
        statsOverlay.setOnClickListener(v -> {
            SoundManager.play("clickm");
            cerrar();
        });
        mostrar();
    }

    // 2. Detectar si cambió el idioma al volver
    @Override
    protected void onResume() {
        super.onResume();
        String systemLanguage = Locale.getDefault().getLanguage();
        if (!currentLanguageCode.equals(systemLanguage)) {
            recreate();
        }
    }

    private void bindViews() {
        statsOverlay = findViewById(R.id.statsOverlay);
        statsPanel = findViewById(R.id.statsPanel);
        btnCerrar = findViewById(R.id.btnCerrarStats);
        containerStats = findViewById(R.id.containerStatsContent);
    }

    private void mostrar() {
        statsPanel.post(() -> {
            statsPanel.setTranslationY(-statsPanel.getHeight());
            statsPanel.animate()
                    .translationY(0)
                    .setDuration(180) // más rápido
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        });
    }

    private void cerrar() {
        statsPanel.animate()
                .translationY(-statsPanel.getHeight())
                .setDuration(150) // aún más rápida
                .withEndAction(() -> {
                    statsOverlay.setVisibility(View.GONE);
                    finish();
                    overridePendingTransition(0, 0);
                })
                .start();
    }

    private void fillStats() {
        containerStats.removeAllViews();

        StatsComponent s = jugador.getStats();
        JugadorDao.NivelesStats niveles = jugadorDao.obtenerNivelesDeStats(jugadorId);
        String nivelShort = getString(R.string.nivel_abreviado);

        // 1. NIVEL
        addSectionTitle(getString(R.string.seccion_nivel_jugador) + " " + jugador.getNivel());

        // 2. CABECERA
        View headerView = LayoutInflater.from(this).inflate(R.layout.item_stats_header, containerStats, false);
        containerStats.addView(headerView);

        // 3. ATRIBUTOS
        addStatRow(getString(R.string.estadistica_vida) + " (" + nivelShort + niveles.vida + ")", s.getBase().vidaMax, jugador.getEquipment().getTotalStats().vidaMax, s.getVidaMaxFinal());
        addStatRow(getString(R.string.estadistica_mana) + " (" + nivelShort + niveles.mana + ")", s.getBase().manaMax, jugador.getEquipment().getTotalStats().manaMax, s.getManaMaxFinal());
        addStatRow(getString(R.string.estadistica_ataque) + " (" + nivelShort + niveles.ataque + ")", s.getBase().ataque, jugador.getEquipment().getTotalStats().ataque, s.getAtaqueFinal());
        addStatRow(getString(R.string.estadistica_defensa) + " (" + nivelShort + niveles.defensa + ")", s.getBase().defensa, jugador.getEquipment().getTotalStats().defensa, s.getDefensaFinal());
        addStatRow(getString(R.string.estadistica_velocidad) + " (" + nivelShort + niveles.velocidad + ")", s.getBase().velAtaqueMs, jugador.getEquipment().getTotalStats().velAtaqueMs, s.getVelAtaqueMsFinal());

        addSpacer();

        // 4. DETALLES
        addStatRow(getString(R.string.estadistica_critico), s.getBase().porcentajeCritico * 100, jugador.getEquipment().getTotalStats().porcentajeCritico * 100, s.getCriticoFinal() * 100, "%.1f%%");
        addStatRow(getString(R.string.estadistica_dano_critico), s.getBase().danioCritico, jugador.getEquipment().getTotalStats().danioCritico, s.getDanioCriticoFinal(), "x%.1f");
        addStatRow(getString(R.string.estadistica_punteria), s.getBase().punteria * 100, jugador.getEquipment().getTotalStats().punteria * 100, s.getPunteriaFinal() * 100, "%.0f%%");
        addStatRow(getString(R.string.estadistica_esquiva), s.getBase().esquiva * 100, jugador.getEquipment().getTotalStats().esquiva * 100, s.getEsquivaFinal() * 100, "%.0f%%");
        addStatRow(getString(R.string.estadistica_reg_vida), s.getBase().vidaRegen, jugador.getEquipment().getTotalStats().vidaRegen, s.getVidaRegenFinal(), "%.1f /s");
        addStatRow(getString(R.string.estadistica_reg_mana), s.getBase().manaRegen, jugador.getEquipment().getTotalStats().manaRegen, s.getManaRegenFinal(), "%.1f /s");

        // 5. PASIVAS
        addSectionTitle(getString(R.string.seccion_pasivas));
        PasivasJugadorComponent p = jugador.getPasivas();
        addSimpleStat(getString(R.string.pasiva_auto_area), (int)(p.getAutoAreaMultiplier() * 100) + "%", null);
        addSimpleStat(getString(R.string.pasiva_doble_golpe), (int)(p.getDobleGolpeChance() * 100) + "%", null);
        addSimpleStat(getString(R.string.pasiva_red_cd), p.getCooldownReduction() + " s", null);
        addSimpleStat(getString(R.string.pasiva_red_mana), (int)(p.getManaReductionPercent() * 100) + "%", null);

        // 6. EQUIPAMIENTO
        addSectionTitle(getString(R.string.seccion_equipamiento));
        Map<EquipmentSlot, Equipment> equipados = jugador.getEquipment().getAllEquipped();
        for (EquipmentSlot slot : EquipmentSlot.values()) {

            // Traducimos el nombre del slot (ARMA, PECHERA...) usando tus strings antiguos
            String nombreSlot = getSlotNameTraducido(slot);

            if (equipados.containsKey(slot)) {
                Equipment eq = equipados.get(slot);
                // Traducimos el nombre del objeto (Ej: Filo del Brote -> Blade of Sprout)
                String nombreObjeto = InventoryUtils.getNombreTraducido(this, eq.nombre, "equipamiento");
                addSimpleStat(nombreSlot, nombreObjeto, eq.iconKey);
            } else {
                addSimpleStat(nombreSlot, getString(R.string.etiqueta_vacio), null);
            }
        }

        // 7. HABILIDADES
        addSectionTitle(getString(R.string.seccion_habilidades));
        List<Habilidad> skills = jugador.getHabilidades().getHabilidades();
        int maxSlots = 2;

        for (int i = 0; i < maxSlots; i++) {
            String nombreSlot = (i == 0) ? getString(R.string.etiqueta_primaria) : getString(R.string.etiqueta_secundaria);
            if (i < skills.size()) {
                Habilidad h = skills.get(i);
                // Traducimos el nombre de la habilidad
                String nombreHabilidad = InventoryUtils.getNombreTraducido(this, h.nombre, "habilidad");
                addSimpleStat(nombreSlot, nombreHabilidad, h.animKey);
            } else {
                addSimpleStat(nombreSlot, getString(R.string.etiqueta_vacio), null);
            }
        }

        addSpacer();
    }

    // MÉTODO HELPER PARA TRADUCIR EL SLOT
    private String getSlotNameTraducido(EquipmentSlot slot) {
        String internalName = slot.name().toUpperCase(); // Aseguramos mayúsculas

        // Usamos los strings que ya tenías (inv_slot_...) y forzamos mayúsculas
        if (internalName.contains("ARMA") || internalName.contains("WEAPON")) {
            return getString(R.string.inv_slot_arma).toUpperCase();
        }
        if (internalName.contains("PECHERA") || internalName.contains("CHEST") || internalName.contains("BODY")) {
            return getString(R.string.inv_slot_pechera).toUpperCase();
        }
        if (internalName.contains("PANTALON") || internalName.contains("LEGS") || internalName.contains("PANT")) {
            return getString(R.string.inv_slot_pantalon).toUpperCase();
        }
        if (internalName.contains("ANILLO") || internalName.contains("RING")) {
            return getString(R.string.inv_slot_anillo).toUpperCase();
        }

        // Fallback: devuelve el nombre original si no encuentra traducción
        return internalName;
    }

    // ======================
    // HELPERS UI
    // ======================

    private void addStatRow(String nombre, int base, int equipo, int total) {
        View v = LayoutInflater.from(this).inflate(R.layout.item_stat_row, containerStats, false);
        ((TextView) v.findViewById(R.id.txtNombre)).setText(nombre);
        ((TextView) v.findViewById(R.id.txtBase)).setText(String.valueOf(base));
        ((TextView) v.findViewById(R.id.txtFinal)).setText(String.valueOf(total));
        TextView txtEquipo = v.findViewById(R.id.txtEquipo);

        if (equipo > 0) {
            txtEquipo.setText("+" + equipo);
            txtEquipo.setTextColor(Color.parseColor("#81C784"));
        } else if (equipo < 0) {
            txtEquipo.setText(String.valueOf(equipo));
            txtEquipo.setTextColor(Color.parseColor("#81C784"));
        } else {
            txtEquipo.setText("-");
            txtEquipo.setTextColor(Color.parseColor("#757575"));
        }
        containerStats.addView(v);
    }

    private void addStatRow(String nombre, float base, float equipo, float total, String formato) {
        View v = LayoutInflater.from(this).inflate(R.layout.item_stat_row, containerStats, false);
        ((TextView) v.findViewById(R.id.txtNombre)).setText(nombre);
        ((TextView) v.findViewById(R.id.txtBase)).setText(String.format(formato, base));
        ((TextView) v.findViewById(R.id.txtFinal)).setText(String.format(formato, total));
        TextView txtEquipo = v.findViewById(R.id.txtEquipo);

        if (equipo > 0.001f) {
            String texto = formato.startsWith("x") ? "+" + String.format("%.1f", equipo) : "+" + String.format(formato, equipo);
            txtEquipo.setText(texto);
            txtEquipo.setTextColor(Color.parseColor("#81C784"));
        } else if (equipo < -0.001f) {
            String texto = formato.startsWith("x") ? String.format("%.1f", equipo) : String.format(formato, equipo);
            txtEquipo.setText(texto);
            txtEquipo.setTextColor(Color.parseColor("#81C784"));
        } else {
            txtEquipo.setText("-");
            txtEquipo.setTextColor(Color.parseColor("#757575"));
        }
        containerStats.addView(v);
    }

    private void addSectionTitle(String title) {
        View v = LayoutInflater.from(this).inflate(R.layout.item_stats_title, containerStats, false);
        TextView tv = v.findViewById(R.id.txtSectionTitle);
        tv.setText(title);
        containerStats.addView(v);
    }

    private void addSimpleStat(String etiqueta, String valor, String iconName) {
        View v = LayoutInflater.from(this).inflate(R.layout.item_simple_stat, containerStats, false);
        ((TextView) v.findViewById(R.id.txtNombre)).setText(etiqueta);
        TextView txtValor = v.findViewById(R.id.txtValor);
        txtValor.setText(valor);

        String textoVacio = getString(R.string.etiqueta_vacio);

        if (textoVacio.equals(valor)) {
            txtValor.setTextColor(Color.GRAY);
            txtValor.setTypeface(null, android.graphics.Typeface.ITALIC);
        } else {
            txtValor.setTextColor(Color.parseColor("#FFF8E1"));
            txtValor.setTypeface(null, android.graphics.Typeface.BOLD);
        }

        ImageView img = v.findViewById(R.id.imgIcono);
        if (iconName != null && !iconName.isEmpty()) {
            int resId = getResources().getIdentifier(iconName, "drawable", getPackageName());
            if (resId != 0) {
                img.setImageResource(resId);
                img.setVisibility(View.VISIBLE);
            }
        } else {
            img.setVisibility(View.GONE);
        }
        containerStats.addView(v);
    }

    private void addSpacer() {
        View v = new View(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int)(24 * getResources().getDisplayMetrics().density));
        v.setLayoutParams(params);
        containerStats.addView(v);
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
            View decorView = getWindow().getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }
    }
}