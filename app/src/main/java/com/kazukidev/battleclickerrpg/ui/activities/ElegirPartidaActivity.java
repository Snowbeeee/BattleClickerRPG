package com.kazukidev.battleclickerrpg.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.core.manager.GameExtras;
import com.kazukidev.battleclickerrpg.data.AjustesManager;
import com.kazukidev.battleclickerrpg.data.dao.JugadorDao;
import com.kazukidev.battleclickerrpg.data.model.JugadorModel;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;

import java.util.List;
import java.util.Locale;

public class ElegirPartidaActivity extends BaseActivity {

    private LinearLayout slotsContainer;
    private JugadorDao jugadorDao;
    private String currentLanguageCode;

    // Variable para detectar tablet
    private boolean esTablet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_elegir_partida);
        hideSystemUI();

        // 1. DETECCIÓN DE TABLET (A pelo)
        esTablet = getResources().getConfiguration().smallestScreenWidthDp >= 600;

        // 2. TÍTULO PRINCIPAL RESPONSIVE
        TextView txtTituloPantalla = findViewById(R.id.txtTituloPantalla);
        if (txtTituloPantalla != null) {
            // Si es tablet 48sp, si es móvil 28sp (Más grande que antes)
            float sizeTitulo = esTablet ? 48 : 28;
            txtTituloPantalla.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeTitulo);
        }

        currentLanguageCode = getResources().getConfiguration().locale.getLanguage();
        slotsContainer = findViewById(R.id.slotsContainer);

        GameDatabase db = new GameDatabase(this);
        jugadorDao = new JugadorDao(db.getWritableDatabase());
    }

    @Override
    protected void onResume() {
        super.onResume();
        String systemLanguage = Locale.getDefault().getLanguage();
        if (!currentLanguageCode.equals(systemLanguage)) {
            recreate();
            return;
        }
        cargarPartidas();
    }

    private void cargarPartidas() {
        slotsContainer.removeAllViews();
        List<JugadorModel> partidas = jugadorDao.obtenerTodasLasPartidas();

        // ----------------------------------------------------
        // CONFIGURACIÓN VISUAL (Responsive)
        // ----------------------------------------------------

        float sizeTituloSlot = esTablet ? 28 : 20;
        float sizeInfoSlot = esTablet ? 20 : 14;
        float sizeVacio = esTablet ? 18 : 14;

        int sizeIconoGrande = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, esTablet ? 56 : 40, getResources().getDisplayMetrics());
        int paddingSlot = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, esTablet ? 48 : 30, getResources().getDisplayMetrics());

        for (int i = 0; i < 4; i++) {
            View slotView = LayoutInflater.from(this).inflate(R.layout.item_partida_slot, slotsContainer, false);

            TextView txtTitulo = slotView.findViewById(R.id.txtTitulo);
            TextView txtInfo = slotView.findViewById(R.id.txtInfo);
            LinearLayout containerIconos = slotView.findViewById(R.id.containerIconos);
            ImageButton btnBorrar = slotView.findViewById(R.id.btnBorrar);
            ImageView imgAvatar = slotView.findViewById(R.id.imgAvatar);
            ConstraintLayout rootSlot = slotView.findViewById(R.id.rootSlot);
            CardView cardIcono = slotView.findViewById(R.id.cardIcono);

            // Tamaños responsive
            txtTitulo.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeTituloSlot);
            txtInfo.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeInfoSlot);

            cardIcono.getLayoutParams().width = sizeIconoGrande;
            cardIcono.getLayoutParams().height = sizeIconoGrande;
            btnBorrar.getLayoutParams().width = sizeIconoGrande;
            btnBorrar.getLayoutParams().height = sizeIconoGrande;

            if (i < partidas.size()) {
                // ==========================
                // SLOT OCUPADO
                // ==========================
                JugadorModel p = partidas.get(i);

                rootSlot.setBackgroundResource(R.drawable.bg_card_rpg_ocupado);
                rootSlot.setPadding(paddingSlot, paddingSlot, paddingSlot, paddingSlot);

                imgAvatar.setImageResource(android.R.drawable.ic_menu_save);
                imgAvatar.setColorFilter(Color.parseColor("#FFB74D"));

                txtTitulo.setText(getString(R.string.activity_elegir_partida_slot_numero, (i + 1)));

                // ===== LÓGICA DE JUEGO COMPLETADO + COLOR DORADO =====
                int MAX_FASE = 50;
                String infoBasica;

                // Color Dorado para Completado
                int colorDorado = Color.parseColor("#FFD700");
                int colorBlanco = Color.WHITE; // O Color.parseColor("#FFFFFF")

                if (p.faseDesbloqueada > MAX_FASE) {
                    // CASO: COMPLETADO (Fase 51+)
                    infoBasica = getString(R.string.activity_elegir_partida_info_completada, p.nivel, p.oro);

                    // CAMBIO: Título y texto en DORADO
                    txtInfo.setTextColor(colorDorado);
                    txtTitulo.setTextColor(colorDorado);
                } else {
                    // CASO: NORMAL
                    infoBasica = getString(R.string.activity_elegir_partida_info_basica, p.nivel, p.oro, p.faseDesbloqueada);

                    // Restablecer a BLANCO (por si se recicla la vista o cambia el estado)
                    txtInfo.setTextColor(colorBlanco);
                    txtTitulo.setTextColor(colorBlanco);
                }

                txtInfo.setText(infoBasica);
                txtInfo.setVisibility(View.VISIBLE);
                // =====================================================

                if (containerIconos != null) {
                    containerIconos.removeAllViews();
                    JugadorDao.ResumenVisual resumen = jugadorDao.obtenerIconosResumen(p.id);

                    if (resumen.estaVacio()) {
                        TextView txtVacio = new TextView(this);
                        int resId = getResources().getIdentifier("activity_elegir_partida_sin_equipamiento", "string", getPackageName());
                        txtVacio.setText((resId != 0) ? getString(resId) : "Sin equipamiento");
                        txtVacio.setTextColor(Color.parseColor("#88FFFFFF"));
                        txtVacio.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeVacio);
                        containerIconos.addView(txtVacio);
                    } else {
                        boolean hayAnteriores = false;
                        if (!resumen.equipo.isEmpty()) {
                            agregarIconosAlContenedor(resumen.equipo, containerIconos);
                            hayAnteriores = true;
                        }
                        if (!resumen.habilidades.isEmpty()) {
                            if (hayAnteriores) agregarSeparador(containerIconos);
                            agregarIconosAlContenedor(resumen.habilidades, containerIconos);
                            hayAnteriores = true;
                        }
                        if (!resumen.items.isEmpty()) {
                            if (hayAnteriores) agregarSeparador(containerIconos);
                            agregarIconosAlContenedor(resumen.items, containerIconos);
                        }
                    }
                }

                btnBorrar.setVisibility(View.VISIBLE);
                btnBorrar.setOnClickListener(v -> {
                    bloquearInteraccion();
                    SoundManager.play("click");

                    AlertDialog dialog = new AlertDialog.Builder(ElegirPartidaActivity.this)
                            .setTitle(getString(R.string.activity_elegir_partida_dialogo_titulo))
                            .setMessage(getString(R.string.activity_elegir_partida_dialogo_mensaje))
                            .setPositiveButton(
                                    getString(R.string.activity_elegir_partida_boton_borrar),
                                    (d, which) -> {
                                        SoundManager.play("eliminar");
                                        jugadorDao.borrarPartida(p.id);
                                        cargarPartidas();
                                    }
                            )
                            .setNegativeButton(getString(R.string.activity_elegir_partida_boton_cancelar), null)
                            .create();

                    dialog.setOnShowListener(d -> hideSystemUI());
                    dialog.setOnDismissListener(d -> {
                        hideSystemUI();
                        desbloquearInteraccion();
                    });
                    dialog.show();
                });

                rootSlot.setOnClickListener(v ->  {
                    SoundManager.play("elegir");
                    irASeleccionNivel(p.id);
                });
                slotView.setAlpha(1.0f);

            } else {
                // ==========================
                // SLOT VACÍO
                // ==========================
                rootSlot.setBackgroundResource(R.drawable.bg_card_rpg_vacio);
                rootSlot.setPadding(paddingSlot, paddingSlot, paddingSlot, paddingSlot);

                imgAvatar.setImageResource(android.R.drawable.ic_input_add);
                imgAvatar.setColorFilter(Color.parseColor("#66FFFFFF"));

                txtTitulo.setText(getString(R.string.activity_elegir_partida_hueco_libre));
                // Aseguramos que el título de hueco libre sea blanco (o gris claro) y no se quede dorado
                txtTitulo.setTextColor(Color.WHITE);

                txtInfo.setText(getString(R.string.activity_elegir_partida_crear_nueva));
                txtInfo.setTextColor(Color.parseColor("#DDFFFFFF"));
                txtInfo.setVisibility(View.VISIBLE);

                if (containerIconos != null) containerIconos.removeAllViews();

                btnBorrar.setVisibility(View.INVISIBLE);
                rootSlot.setOnClickListener(v -> {
                    SoundManager.play("elegir");
                    long nuevoId = jugadorDao.crearNuevaPartida();
                    if (nuevoId != -1) irASeleccionNivel((int) nuevoId);
                });
                slotView.setAlpha(0.85f);
            }

            slotsContainer.addView(slotView);
        }
    }

    private void agregarIconosAlContenedor(List<String> iconos, LinearLayout container) {
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        int screenWidth = metrics.widthPixels;

        // Iconos items responsive
        int size;
        if (esTablet) {
            size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, metrics);
        } else {
            size = screenWidth / 14;
        }

        int margin = (int) (size * 0.15);

        for (String nombre : iconos) {
            ImageView img = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(0, 0, margin, 0);
            img.setLayoutParams(params);

            int resId = getResources().getIdentifier(nombre, "drawable", getPackageName());
            if (resId != 0) {
                img.setImageResource(resId);
            } else {
                img.setImageResource(android.R.drawable.ic_menu_help);
                img.setColorFilter(Color.GRAY);
            }
            container.addView(img);
        }
    }

    private void agregarSeparador(LinearLayout container) {
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();

        int baseSize;
        if (esTablet) {
            baseSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, metrics);
        } else {
            baseSize = metrics.widthPixels / 14;
        }

        View separador = new View(this);
        int anchoBarra = Math.max(2, (int)(baseSize * 0.05));
        int altoBarra = (int)(baseSize * 0.8);
        int margenLateral = (int)(baseSize * 0.4);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(anchoBarra, altoBarra);
        params.setMargins(margenLateral, 0, margenLateral, 0);
        params.gravity = android.view.Gravity.CENTER_VERTICAL;

        separador.setLayoutParams(params);
        separador.setBackgroundColor(Color.parseColor("#88FFB74D"));
        container.addView(separador);
    }

    private void irASeleccionNivel(int jugadorId) {
        bloquearInteraccion();
        Intent intent = new Intent(this, SeleccionarNivelActivity.class);
        intent.putExtra(GameExtras.EXTRA_JUGADOR_ID, jugadorId);
        startActivity(intent);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(AjustesManager.aplicarIdioma(newBase));
    }

    private void hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            View decorView = getWindow().getDecorView();
            decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }
}