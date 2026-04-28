package com.kazukidev.battleclickerrpg.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.AnimationDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.MusicManager;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.core.manager.GameExtras;
import com.kazukidev.battleclickerrpg.core.manager.GameManager;
import com.kazukidev.battleclickerrpg.data.AjustesManager;
import com.kazukidev.battleclickerrpg.data.dao.JugadorDao;
import com.kazukidev.battleclickerrpg.data.dao.NivelDefDao;
import com.kazukidev.battleclickerrpg.data.model.JugadorModel;
import com.kazukidev.battleclickerrpg.data.model.NivelDefModel;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;
import com.kazukidev.battleclickerrpg.ui.dialog.MapaSecretoDialog;
import com.kazukidev.battleclickerrpg.ui.dialog.StatsFinalDialogFragment;
import com.kazukidev.battleclickerrpg.ui.views.MapaCandyView;

public class SeleccionarNivelActivity extends BaseActivity {
    private com.kazukidev.battleclickerrpg.ui.dialog.MapaSecretoDialog mapaSecretoDialog;
    private Handler slimeHandler;
    private Runnable slimeSoundRunnable;

    private TextView textNivel;
    private TextView textDinero;
    private ProgressBar barraExperiencia;
    private JugadorModel jugador;
    private int jugadorId;
    private MapaCandyView mapaNiveles;
    private NestedScrollView scrollContenedor;
    private View loadingOverlay;
    private String idiomaOriginal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        idiomaOriginal = AjustesManager.getIdioma(this);
        AjustesManager.aplicarIdioma(this);
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_elegir_nivel);
        hideSystemUI();

        jugadorId = getIntent().getIntExtra(GameExtras.EXTRA_JUGADOR_ID, -1);
        if (jugadorId == -1) {
            finish();
            return;
        }

        textNivel = findViewById(R.id.textNivel);
        textDinero = findViewById(R.id.textDinero);
        barraExperiencia = findViewById(R.id.barraExperiencia);
        View areaStats = findViewById(R.id.areaStats);


        mapaNiveles = findViewById(R.id.mapaNiveles);
        scrollContenedor = findViewById(R.id.scrollContenedor);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        ImageView slimeLoader = findViewById(R.id.slimeLoader);

        if (slimeLoader != null && slimeLoader.getDrawable() instanceof AnimationDrawable) {

            AnimationDrawable anim = (AnimationDrawable) slimeLoader.getDrawable();
            anim.start();

            slimeHandler = new Handler();

            int frameDuration = 300; // igual que el XML

            slimeSoundRunnable = new Runnable() {
                @Override
                public void run() {

                    if (loadingOverlay != null && loadingOverlay.getVisibility() == View.VISIBLE) {
                        SoundManager.play("slime");
                        slimeHandler.postDelayed(this, frameDuration);
                    }
                }
            };

            slimeHandler.post(slimeSoundRunnable);
        }



        ImageButton botonAjustes = findViewById(R.id.botonAjustes);
        ImageButton botonLibro = findViewById(R.id.botonLibro);
        ImageButton botonPechera = findViewById(R.id.botonPechera);
        ImageButton botonCarrito = findViewById(R.id.botonCarrito);

        areaStats.setOnClickListener(v -> {
            bloquearInteraccion();

            SoundManager.play("clickm");
            Intent intent = new Intent(this, PlayerStatsActivity.class);
            intent.putExtra(GameExtras.EXTRA_JUGADOR_ID, jugadorId);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        textNivel.setOnClickListener(v -> areaStats.performClick());


        ajustarDiseñoHorizontal();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            botonAjustes.setTooltipText(getString(R.string.activity_elegir_nivel_ajustes));
            botonLibro.setTooltipText(getString(R.string.activity_elegir_nivel_estadisticas));
            botonPechera.setTooltipText(getString(R.string.activity_elegir_nivel_inventario));
            botonCarrito.setTooltipText(getString(R.string.activity_elegir_nivel_tienda));
            textNivel.setTooltipText(getString(R.string.activity_elegir_nivel_estadisticas));
        }

        if (loadingOverlay != null) {
            loadingOverlay.setAlpha(1f);
            loadingOverlay.setVisibility(View.VISIBLE);
        }

        mapaNiveles.setOnMapLoadedListener(() -> {
            if (loadingOverlay != null && loadingOverlay.getVisibility() == View.VISIBLE) {
                loadingOverlay.animate()
                        .alpha(0f)
                        .setDuration(500)
                        .withEndAction(() -> {
                            loadingOverlay.setVisibility(View.GONE);
                            detenerSonidoSlime();
                        })
                        .start();
            }
        });

        cargarDatosJugador();
        mostrarDatosJugador();

        // Listeners Botones Inferiores
        botonAjustes.setOnClickListener(v -> {
            bloquearInteraccion();

            SoundManager.play("clickm");
            startActivity(new Intent(this, AjustesActivity.class));
        });
        botonLibro.setOnClickListener(v -> {
            bloquearInteraccion();

            SoundManager.play("clickm");
            Intent intent = new Intent(this, StatsUpgradeActivity.class);
            intent.putExtra(GameExtras.EXTRA_JUGADOR_ID, jugadorId);
            startActivity(intent);
        });
        botonCarrito.setOnClickListener(v -> {
            bloquearInteraccion();

            SoundManager.play("clickm");
            Intent intent = new Intent(this, ShopActivity.class);
            intent.putExtra(GameExtras.EXTRA_JUGADOR_ID, jugadorId);
            startActivity(intent);
        });
        botonPechera.setOnClickListener(v -> {
            bloquearInteraccion();

            SoundManager.play("clickm");
            Intent intent = new Intent(this, InventoryActivity.class);
            intent.putExtra(GameExtras.EXTRA_JUGADOR_ID, jugadorId);
            startActivity(intent);
        });

        mapaNiveles.setUltimoNivelDesbloqueado(jugador.faseDesbloqueada);
        mapaNiveles.setOnMapaSecretoListener(() -> {
            mostrarDialogoMapaSecreto();
        });

        mapaNiveles.setOnNivelSeleccionadoListener(nivel -> {
            bloquearInteraccion();

            SoundManager.play("elegir");
            Intent intent = new Intent(SeleccionarNivelActivity.this, GameActivity.class);
            intent.putExtra(GameExtras.EXTRA_JUGADOR_ID, jugador.id);
            intent.putExtra(GameExtras.EXTRA_FASE_ID, nivel);
            startActivity(intent);
        });

        // Si venimos de un recreate() y el diálogo estaba abierto, lo volvemos a abrir.
        if (savedInstanceState != null && savedInstanceState.getBoolean("DIALOGO_SECRETO_ABIERTO")) {

            // Usamos post para asegurar que la ventana ha cargado
            new Handler().post(() -> {
                // 1. Abrimos el mapa (el fondo)
                mostrarDialogoMapaSecreto();

                // 2. CORRECCIÓN: Comprobamos si las Stats se restauraron automáticamente y quedaron DEBAJO.
                // Si es así, las quitamos y las ponemos ENCIMA.
                FragmentManager fm = getSupportFragmentManager();
                Fragment statsFragment = fm.findFragmentByTag("stats_final");

                if (statsFragment != null) {
                    // Quitamos la instancia vieja (que quedó atrapada bajo el mapa)
                    fm.beginTransaction()
                            .remove(statsFragment)
                            .commitNowAllowingStateLoss();

                    // Creamos una nueva instancia fresca y la mostramos (ahora quedará encima)
                    StatsFinalDialogFragment
                            .newInstance(jugadorId)
                            .show(fm, "stats_final");
                }
            });
        }
    }

    private void ajustarDiseñoHorizontal() {
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {

            ConstraintLayout containerTop = findViewById(R.id.contenedorSuperior);
            if (containerTop != null) {
                containerTop.setPadding(0, dpToPx(4), 0, dpToPx(4));
                findViewById(R.id.lblExp).setVisibility(View.GONE);

                ConstraintSet set = new ConstraintSet();
                set.clone(containerTop);

                set.clear(R.id.textNivel, ConstraintSet.TOP);
                set.clear(R.id.textNivel, ConstraintSet.BOTTOM);

                set.clear(R.id.containerDinero, ConstraintSet.TOP);
                set.clear(R.id.containerDinero, ConstraintSet.BOTTOM);
                set.clear(R.id.containerDinero, ConstraintSet.END);
                set.clear(R.id.containerDinero, ConstraintSet.START);

                set.clear(R.id.barraExperiencia, ConstraintSet.TOP);
                set.clear(R.id.barraExperiencia, ConstraintSet.START);
                set.clear(R.id.barraExperiencia, ConstraintSet.END);

                set.clear(R.id.botonAjustes, ConstraintSet.TOP);
                set.clear(R.id.botonAjustes, ConstraintSet.BOTTOM);

                set.connect(R.id.textNivel, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, dpToPx(24));
                set.centerVertically(R.id.textNivel, ConstraintSet.PARENT_ID);

                set.connect(R.id.botonAjustes, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, dpToPx(10));
                set.centerVertically(R.id.botonAjustes, ConstraintSet.PARENT_ID);
                set.constrainWidth(R.id.botonAjustes, dpToPx(60));
                set.constrainHeight(R.id.botonAjustes, dpToPx(60));

                set.connect(R.id.containerDinero, ConstraintSet.END, R.id.botonAjustes, ConstraintSet.START, dpToPx(16));
                set.centerVertically(R.id.containerDinero, ConstraintSet.PARENT_ID);

                set.applyTo(containerTop);
            }

            ConstraintLayout areaStats = findViewById(R.id.areaStats);
            if (areaStats != null) {

                ConstraintSet cs = new ConstraintSet();
                cs.clone(areaStats);

                cs.clear(R.id.barraExperiencia, ConstraintSet.TOP);
                cs.clear(R.id.barraExperiencia, ConstraintSet.BOTTOM);

                cs.connect(
                        R.id.barraExperiencia,
                        ConstraintSet.START,
                        R.id.textNivel,
                        ConstraintSet.END,
                        dpToPx(10)
                );

                cs.connect(
                        R.id.barraExperiencia,
                        ConstraintSet.END,
                        R.id.containerDinero,
                        ConstraintSet.START,
                        dpToPx(10)
                );

                // Se centra todo
                cs.centerVertically(R.id.barraExperiencia, ConstraintSet.PARENT_ID);
                cs.centerVertically(R.id.textNivel, ConstraintSet.PARENT_ID);
                cs.centerVertically(R.id.containerDinero, ConstraintSet.PARENT_ID);

                // Barra más gruesa
                cs.constrainWidth(R.id.barraExperiencia, ConstraintSet.MATCH_CONSTRAINT);
                cs.constrainHeight(R.id.barraExperiencia, dpToPx(16));

                cs.applyTo(areaStats);
            }


            LinearLayout navBar = findViewById(R.id.barraNavegacion);
            if (navBar != null) {
                ViewGroup.MarginLayoutParams navParams =
                        (ViewGroup.MarginLayoutParams) navBar.getLayoutParams();

                navParams.setMargins(dpToPx(16), 0, dpToPx(16), dpToPx(5));
                navParams.height = dpToPx(60);
                navBar.setLayoutParams(navParams);
                navBar.setElevation(0);

                int smallPadding = dpToPx(10);
                findViewById(R.id.botonLibro).setPadding(smallPadding, smallPadding, smallPadding, smallPadding);
                findViewById(R.id.botonPechera).setPadding(smallPadding, smallPadding, smallPadding, smallPadding);
                findViewById(R.id.botonCarrito).setPadding(smallPadding, smallPadding, smallPadding, smallPadding);
            }
        }
    }


    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void cargarDatosJugador() {
        GameDatabase db = new GameDatabase(this);
        JugadorDao dao = new JugadorDao(db.getReadableDatabase());
        this.jugador = dao.getDatosJugador(jugadorId);
    }

    private void mostrarDatosJugador() {
        textNivel.setText(
                getString(R.string.activity_elegir_nivel_nivel, jugador.nivel)
        );

        textDinero.setText(getString(R.string.activity_shop_oro, jugador.oro));
        GameDatabase dbHelper = new GameDatabase(this);
        NivelDefDao nivelDao = new NivelDefDao(dbHelper.getReadableDatabase());
        NivelDefModel nivelDef = nivelDao.getByNivel(jugador.nivel);
        barraExperiencia.setMax(nivelDef != null ? nivelDef.expNecesaria : 100);
        barraExperiencia.setProgress(jugador.expActual);
        dbHelper.close();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUI();

        if (!AjustesManager.getIdioma(this).equals(idiomaOriginal)) {
            recreate();
            return;
        }

        if (mapaNiveles != null) {

            // Forzamos a recargar nombres traducidos
            mapaNiveles.limpiarCacheNombres();

            if (mapaNiveles.isYaCargado()) {
                if (loadingOverlay != null) loadingOverlay.setVisibility(View.GONE);
            } else {
                if (loadingOverlay != null) {
                    loadingOverlay.setAlpha(1f);
                    loadingOverlay.setVisibility(View.VISIBLE);
                }
            }
        }

        if (jugadorId != -1) {
            cargarDatosJugador();
            mostrarDatosJugador();

            mapaNiveles.setUltimoNivelDesbloqueado(jugador.faseDesbloqueada);
            mapaNiveles.cargarDatosDeFases(this);

            reajustarScrollMapa();
        }

        MusicManager.aplicarVolumen(this);

        GameManager gm = GameManager.getInstance();
        if (gm.venimosDeCombate()) {
            MusicManager.play(this, R.raw.musica_inicio);
            gm.resetVenimosDeCombate();
        }
    }


    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(AjustesManager.aplicarIdioma(newBase));
    }

    @Override
    protected void onStart() {
        super.onStart();
        MusicManager.aplicarVolumen(this);
        GameManager gm = GameManager.getInstance();
        if (gm.venimosDeCombate()) {
            MusicManager.play(this, R.raw.musica_inicio);
            gm.resetVenimosDeCombate();
        }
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

    private void detenerSonidoSlime() {
        if (slimeHandler != null && slimeSoundRunnable != null) {
            slimeHandler.removeCallbacks(slimeSoundRunnable);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        detenerSonidoSlime();
    }

    @Override
    protected void onDestroy() {
        detenerSonidoSlime();
        super.onDestroy();
    }

    private void mostrarDialogoMapaSecreto() {
        SoundManager.play("clickm");

        if (mapaSecretoDialog == null || !mapaSecretoDialog.isShowing()) {
            mapaSecretoDialog = new MapaSecretoDialog(this, jugadorId);
            mapaSecretoDialog.setOwnerActivity(this);
            mapaSecretoDialog.show();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // Guardamos 'true' si el diálogo existe y se está mostrando
        boolean isDialogAbierto = (mapaSecretoDialog != null && mapaSecretoDialog.isShowing());
        outState.putBoolean("DIALOGO_SECRETO_ABIERTO", isDialogAbierto);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

        hideSystemUI();

        // === CASO 1: HORIZONTAL (LANDSCAPE) ===
        // Ajustamos manualmente el diseño sin reiniciar la Activity
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {

            // 1. Ajustar fondo y scroll
            ajustarDiseñoHorizontal();
            reajustarScrollMapa();

            // 2. Gestionar el diálogo manualmente (porque la activity NO se recrea)
            if (mapaSecretoDialog != null && mapaSecretoDialog.isShowing()) {

                // Comprobamos si hay stats abiertos encima
                boolean statsAbierto = getSupportFragmentManager().findFragmentByTag("stats_final") != null;

                // Cerramos el diálogo actual
                mapaSecretoDialog.dismiss();

                // Lo volvemos a abrir (esto cargará los recursos _land automáticamente)
                mostrarDialogoMapaSecreto();

                // 3. Si estaba la ventana de stats, la restauramos sobre el nuevo diálogo
                if (statsAbierto) {
                    // Esperamos a que el diálogo principal esté listo
                    if (mapaSecretoDialog.getWindow() != null) {
                        mapaSecretoDialog.getWindow().getDecorView().post(() -> {
                            FragmentManager fm = getSupportFragmentManager();

                            // Limpieza de seguridad
                            Fragment old = fm.findFragmentByTag("stats_final");
                            if (old != null) {
                                fm.beginTransaction().remove(old).commitAllowingStateLoss();
                                fm.executePendingTransactions();
                            }

                            // Mostramos de nuevo
                            StatsFinalDialogFragment
                                    .newInstance(jugadorId)
                                    .show(fm, "stats_final");
                        });
                    }
                }
            }
        }

        // === CASO 2: VERTICAL (PORTRAIT) ===
        // Reiniciamos la actividad para recuperar el XML original limpio.
        else {
            recreate();
            // No hacemos nada más aquí.
            // La reapertura del diálogo en Vertical se encargará de hacerla
            // el método onCreate() gracias a lo que guardamos en onSaveInstanceState().
        }
    }





    private void reajustarScrollMapa() {
        if (scrollContenedor == null || mapaNiveles == null || jugador == null) return;

        mapaNiveles.post(() -> {
            int nivelScroll = Math.min(jugador.faseDesbloqueada, 50);
            float yNivel = mapaNiveles.obtenerPosicionYDeNivel(nivelScroll);
            int paddingSuperior = dpToPx(20);
            int alturaPantalla = scrollContenedor.getHeight();
            int scrollObjetivo = (int) yNivel + paddingSuperior - (alturaPantalla / 2);
            scrollContenedor.scrollTo(0, Math.max(0, scrollObjetivo));
        });
    }

}