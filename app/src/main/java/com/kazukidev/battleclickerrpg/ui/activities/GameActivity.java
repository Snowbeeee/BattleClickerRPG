package com.kazukidev.battleclickerrpg.ui.activities;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.*;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.MusicManager;
import com.kazukidev.battleclickerrpg.core.component.ItemJugadorComponent;
import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.core.entity.Habilidad;
import com.kazukidev.battleclickerrpg.core.entity.Item;
import com.kazukidev.battleclickerrpg.core.services.HabilidadPersistenceService;
import com.kazukidev.battleclickerrpg.core.services.ItemPersistenceService;
import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.core.services.LevelService;
import com.kazukidev.battleclickerrpg.core.entity.Personaje;
import com.kazukidev.battleclickerrpg.DTO.RewardResult;
import com.kazukidev.battleclickerrpg.core.services.RewardService;
import com.kazukidev.battleclickerrpg.core.factory.EncounterFactory;
import com.kazukidev.battleclickerrpg.core.factory.EnemigoFactory;
import com.kazukidev.battleclickerrpg.core.manager.*;
import com.kazukidev.battleclickerrpg.core.stats.StatModifier;
import com.kazukidev.battleclickerrpg.core.system.*;
import com.kazukidev.battleclickerrpg.data.AjustesManager;
import com.kazukidev.battleclickerrpg.data.dao.*;
import com.kazukidev.battleclickerrpg.data.model.FaseModel;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.ui.dialog.ResultadoCombateDialog;
import com.kazukidev.battleclickerrpg.ui.effects.EffectManager;
import com.kazukidev.battleclickerrpg.ui.effects.EnemySpriteResolver;
import com.kazukidev.battleclickerrpg.ui.effects.SpriteLoader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameActivity extends BaseActivity implements CombatListener {

    private View damageOverlay;
    private ImageButton btnSkill1;
    private ImageButton btnSkill2;
    private ImageButton btnItem1;
    private ImageButton btnItem2;

    private LinearLayout buffsContainer;
    private Item item1;
    private Item item2;

    private ProgressBar cdItem1;
    private ProgressBar cdItem2;


    private TextView txtItem1Cantidad;
    private TextView txtItem2Cantidad;
    private TextView txtSkill1Mana;
    private TextView txtSkill2Mana;
    private TextView txtManaJugador;
    private ProgressBar barraVidaJugador;
    private ProgressBar barraManaJugador;
    private EffectManager effectManager;
    private ProgressBar cdSkill1;
    private ProgressBar cdSkill2;
    private Habilidad skill1;
    private Habilidad skill2;
    // ======================
    // UI
    // ======================
    private TextView txtVidaJugador;
    private LinearLayout enemigosContainer;

    // Contador de tiempo para los bosses
    private long bossStartTime = -1;

    private final Handler uiHandler = new Handler();

    // ======================
    // UI POR ENEMIGO
    // ======================
    private static class EnemigoUI {
        LinearLayout root;
        ProgressBar vidaBar;
        TextView txtVida;
        ImageView image;

        boolean isShaking = false;

        Runnable revertToIdleRunnable;
    }

    private final Map<Enemigo, EnemigoUI> enemigosUI = new HashMap<>();

    private int faseId;
    private int jugadorId;

    // ======================
    // LIFECYCLE
    // ======================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);

        enableEdgeToEdge();

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        GameManager.getInstance().endCombat();

                        setEnabled(false);
                        getOnBackPressedDispatcher().onBackPressed();
                    }
                }
        );

        hideSystemUI();

        faseId = getIntent().getIntExtra(GameExtras.EXTRA_FASE_ID, -1);
        jugadorId = getIntent().getIntExtra(GameExtras.EXTRA_JUGADOR_ID, -1);

        if (faseId == -1 || jugadorId == -1) {
            finish();
            return;
        }



        // ======================
        // UI refs
        // ======================
        txtVidaJugador = findViewById(R.id.txtVidaJugador);
        txtManaJugador = findViewById(R.id.txtManaJugador);
        enemigosContainer = findViewById(R.id.enemigosContainer);

        damageOverlay = findViewById(R.id.damageOverlay);

        cdSkill1 = findViewById(R.id.slotSkill1).findViewById(R.id.cdBar);
        cdSkill2 = findViewById(R.id.slotSkill2).findViewById(R.id.cdBar);
        btnSkill1 = findViewById(R.id.slotSkill1).findViewById(R.id.btnAction);
        btnSkill2 = findViewById(R.id.slotSkill2).findViewById(R.id.btnAction);
        btnItem1  = findViewById(R.id.slotItem1).findViewById(R.id.btnAction);
        btnItem2  = findViewById(R.id.slotItem2).findViewById(R.id.btnAction);

        txtSkill1Mana = findViewById(R.id.slotSkill1).findViewById(R.id.txtMana);
        txtSkill2Mana = findViewById(R.id.slotSkill2).findViewById(R.id.txtMana);
        cdItem1 = findViewById(R.id.slotItem1).findViewById(R.id.cdBar);
        cdItem2 = findViewById(R.id.slotItem2).findViewById(R.id.cdBar);

        txtItem1Cantidad = findViewById(R.id.slotItem1).findViewById(R.id.txtCantidad);
        txtItem2Cantidad = findViewById(R.id.slotItem2).findViewById(R.id.txtCantidad);
        buffsContainer = findViewById(R.id.buffsContainer);

        GameDatabase db = new GameDatabase(this);

        // ======================
        // RECOMPENSAS DEL NIVEL
        // ======================


        LevelService levelService = new LevelService(
                new NivelDefDao(db.getWritableDatabase()),
                new JugadorDao(db.getWritableDatabase())
        );

        RewardService rewardService = new RewardService(
                new FaseExpDao(db.getWritableDatabase()),
                new FaseItemDropDao(db.getWritableDatabase()),
                new FaseEquipmentDropDao(db.getWritableDatabase()),
                new JugadorItemDao(db.getWritableDatabase()),
                new JugadorEquipmentDao(db.getWritableDatabase()),
                new ItemDefDao(db.getWritableDatabase()),
                new EquipmentDefDao(db.getWritableDatabase()),
                levelService
        );

        ItemPersistenceService itemService =
                new ItemPersistenceService(
                        new JugadorItemDao(db.getWritableDatabase()),
                        new JugadorItemEquipadoDao(db.getWritableDatabase()),
                        new JugadorItemUsadoDao(db.getWritableDatabase())
                );

        HabilidadPersistenceService habilidadService =
                new HabilidadPersistenceService(
                        new JugadorHabilidadUsadaDao(db.getWritableDatabase())
                );

        GameManager.getInstance().initServices(
                rewardService,
                levelService,
                itemService,
                habilidadService
        );

        // ======================
        // DB + FACTORIES
        // ======================

        JugadorDao jugadorDao = new JugadorDao(db.getReadableDatabase());
        OleadaDao oleadaDao = new OleadaDao(db.getReadableDatabase());
        EnemigoDefDao enemigoDefDao = new EnemigoDefDao(db.getReadableDatabase());
        EnemigoStatsDao enemigoStatsDao = new EnemigoStatsDao(db.getReadableDatabase());

        EnemigoFactory enemigoFactory =
                new EnemigoFactory(enemigoDefDao, enemigoStatsDao);

        EncounterFactory encounterFactory =
                new EncounterFactory(oleadaDao, enemigoFactory);

        Jugador jugador = jugadorDao.buildJugador(jugadorId);

        // ======================
        // BACKGROUND + MUSICA
        // ======================

        FaseDao faseDao = new FaseDao(db.getReadableDatabase());
        FaseModel fase = faseDao.getFaseById(faseId);

        if (fase != null) {

            // -------- FONDO --------
            ImageView fondo = findViewById(R.id.imgFondoFase);
            fondo.setImageResource(getDrawableId(fase.getFondo()));

            // -------- MUSICA --------
            String musicaKey = fase.getMusica();

            if (musicaKey != null && !musicaKey.isEmpty()) {

                int musicaResId = getResources().getIdentifier(
                        musicaKey,
                        "raw",
                        getPackageName()
                );

                if (musicaResId != 0) {
                    MusicManager.play(this, musicaResId);
                } else {
                    Log.e("MusicManager", "No existe musica en raw: " + musicaKey);
                }
            }
        }

        // ======================
        // COMBATE
        // ======================
        CombatConfig config = new CombatConfig(
                jugador,
                encounterFactory.crearEncuentroPorFase(faseId)
        );

        // Suma un intento a los totales
        JugadorDao jugadorDaoStats = new JugadorDao(db.getWritableDatabase());
        jugadorDaoStats.incrementarIntentos(jugadorId);

        // Inicia el contador para los bosses
        boolean esNivelConBoss = (faseId % 10 == 0);

        if (esNivelConBoss) {
            bossStartTime = System.currentTimeMillis();
        }

        // ===============================================================================
        // ========================= DEBUG PARA INTENTOS TOTALES =========================
        int total = jugadorDaoStats.getTotalIntentos(jugadorId);
        Log.d("INTENTOS", "Intentos totales ahora = " + total);
        // ===============================================================================

        GameManager.getInstance().startCombat(config, faseId, this);

        setupSkillButtons(jugador);


        setupSkillButtons(jugador);
        setupItemButtons(jugador);

        FrameLayout root = findViewById(android.R.id.content);
        effectManager = new EffectManager(this, root);

        barraManaJugador = findViewById(R.id.barraManaJugador);
        barraVidaJugador = findViewById(R.id.barraVidaJugador);

        uiHandler.post(updateRunnable);

        construirVistas(getResources().getConfiguration());
    }

    // ======================
    // SKILL SLOTS
    // ======================
    private void setupSkillButtons(Jugador jugador) {

        List<Habilidad> habilidades = jugador.getHabilidades().getHabilidades();

        // SLOT 1
        if (habilidades.size() > 0) {
            skill1 = habilidades.get(0);
            btnSkill1.setOnClickListener(v -> usarHabilidad(skill1));
        } else {
            skill1 = null;
        }

        // SLOT 2
        if (habilidades.size() > 1) {
            skill2 = habilidades.get(1);
            btnSkill2.setOnClickListener(v -> usarHabilidad(skill2));
        } else {
            skill2 = null;
        }

        // ITEMS
        btnItem1.setEnabled(false);

        btnItem2.setEnabled(false);
    }

    private void usarHabilidad(Habilidad habilidad) {
        CombatSession combat = GameManager.getInstance().getCurrentCombat();
        if (combat == null) return;

        CombateSystem system = combat.getCombateSystem();
        if (system == null) return;

        system.usarHabilidad(habilidad);
    }

    // ======================
    // UI ENEMIGOS
    // ======================
    private void crearUIEnemigos() {
        enemigosContainer.removeAllViews();
        enemigosUI.clear();

        CombatSession combat = GameManager.getInstance().getCurrentCombat();
        if (combat == null) return;

        boolean isLandscape =
                getResources().getConfiguration().orientation ==
                        Configuration.ORIENTATION_LANDSCAPE;


        List<Enemigo> enemigos = combat.getEnemigos();
        int enemyCount = enemigos.size();

        Enemigo boss = null;
        List<Enemigo> normales = new ArrayList<>();

        for (Enemigo e : enemigos) {
            if (e.isBoss()) {
                boss = e;
            } else {
                normales.add(e);
            }
        }

        boolean hayBoss = boss != null;

        // ======================
        // LANDSCAPE → LINEAL
        // ======================
        if (isLandscape) {

            enemigosContainer.setOrientation(LinearLayout.HORIZONTAL);
            enemigosContainer.setGravity(Gravity.CENTER);

            // ---- CASO BOSS ----
            if (hayBoss) {

                if (normales.size() > 0) {
                    enemigosContainer.addView(
                            crearVistaEnemigo(normales.get(0), true, true)
                    );
                }

                // Boss centrado y más grande
                View bossView = crearVistaEnemigo(boss, true, true);
                 enemigosContainer.addView(bossView);

                if (normales.size() > 1) {
                    enemigosContainer.addView(
                            crearVistaEnemigo(normales.get(1), true, true)
                    );
                }

                bossView.setScaleX(0.8f);
                bossView.setScaleY(0.8f);
                bossView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(300)
                        .start();

                return;
            }

            // ---- SIN BOSS ----
            for (Enemigo enemigo : enemigos) {
                View enemyView = crearVistaEnemigo(enemigo, true, false);
                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1.0F);
                enemyView.setLayoutParams(params);
                enemigosContainer.addView(enemyView);
            }

            return;
        }

        if (!isLandscape && hayBoss) {

            GridLayout grid = new GridLayout(this);
            grid.setColumnCount(2);
            grid.setRowCount(2);
            grid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);

            // Enemigos arriba
            for (Enemigo e : normales) {
                View v = crearVistaEnemigo(e, false, true);
                GridLayout.LayoutParams p = new GridLayout.LayoutParams();
                p.setGravity(Gravity.CENTER);
                grid.addView(v, p);
            }

            // Boss abajo ocupando 2 columnas
            View bossView = crearVistaEnemigo(boss, false, true);
            GridLayout.LayoutParams bossParams = new GridLayout.LayoutParams();
            bossParams.columnSpec = GridLayout.spec(0, 2);
            bossParams.setGravity(Gravity.CENTER_HORIZONTAL);
            grid.addView(bossView, bossParams);

            enemigosContainer.addView(grid);
            bossView.setScaleX(0.8f);
            bossView.setScaleY(0.8f);
            bossView.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
                    .start();
            return;
        }

        // ======================
        // PORTRAIT → GRID
        // ======================
        GridLayout grid = new GridLayout(this);
        grid.setUseDefaultMargins(true);
        grid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        //grid.setGravity(Gravity.CENTER);

        int columns;
        int rows;

        switch (enemyCount) {
            case 1:
                columns = 1;
                rows = 1;
                break;
            case 2:
                columns = 1;
                rows = 2;
                break;
            case 3:
            case 4:
            default:
                columns = 2;
                rows = (int) Math.ceil(enemyCount / 2f);
                break;
        }

        grid.setColumnCount(columns);
        grid.setRowCount(rows);

        for (int i = 0; i < enemyCount; i++) {
            Enemigo enemigo = enemigos.get(i);
            View enemyView = crearVistaEnemigo(enemigo, false, false);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = WRAP_CONTENT;
            params.height = WRAP_CONTENT;
            params.setGravity(Gravity.CENTER);

            // Caso especial: 3 enemigos → el último centrado abajo
            if (enemyCount == 3 && i == 2) {
                params.columnSpec = GridLayout.spec(0, 2);
                params.setGravity(Gravity.CENTER_HORIZONTAL);
            }

            enemyView.setLayoutParams(params);
            grid.addView(enemyView);
        }

        enemigosContainer.addView(grid);
    }



    private View crearVistaEnemigo(Enemigo enemigo, boolean isLandscape, boolean hayBoss) {

        // ======================
        // ROOT
        // ======================
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(12));

        int containerWidth = enemigosContainer.getWidth();

        // ======================
        // TAMAÑO BASE RESPONSIVE
        // ======================
        int baseSpriteSize;

        if (isLandscape) {
            if (hayBoss && enemigo.isBoss()) {
                baseSpriteSize = (int) (containerWidth * 0.25f);
            } else if (hayBoss) {
                baseSpriteSize = (int) (containerWidth * 0.18f);
            } else {
                baseSpriteSize = (int) (containerWidth * 0.22f);
            }
        } else {
            if (hayBoss && enemigo.isBoss()) {
                baseSpriteSize = (int) ((containerWidth / 2f) * 1.15f);
            } else if (hayBoss) {
                baseSpriteSize = (int) ((containerWidth / 2f) * 0.75f);
            } else {
                baseSpriteSize = (int) ((containerWidth / 2f) * 0.9f);
            }
        }

        // ======================
        // CONTENEDOR SPRITE
        // ======================
        FrameLayout spriteContainer = new FrameLayout(this);
        spriteContainer.setLayoutParams(
                new LinearLayout.LayoutParams(baseSpriteSize, baseSpriteSize)
        );

        ImageView spriteView = new ImageView(this);
        spriteView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        spriteView.setLayoutParams(
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                )
        );

        Drawable drawable = SpriteLoader.loadEnemySprite(
                this,
                EnemySpriteResolver.resolve(enemigo)
        );
        if (drawable != null) spriteView.setImageDrawable(drawable);

        spriteContainer.addView(spriteView);

        // ======================
        // VIDA
        // ======================
        LinearLayout vidaContainer = new LinearLayout(this);
        vidaContainer.setOrientation(LinearLayout.VERTICAL);
        vidaContainer.setGravity(Gravity.CENTER_HORIZONTAL);
        vidaContainer.setPadding(0, dpToPx(4), 0, 0);

        ProgressBar vidaBar = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );
        vidaBar.setMax(enemigo.getVidaMax());
        vidaBar.setProgress(enemigo.getVidaActual());
        vidaBar.setProgressDrawable(
                ContextCompat.getDrawable(this, R.drawable.bg_enemy_hp)
        );

        int lifeBarWidth = (int) (baseSpriteSize * 0.8f);
        vidaBar.setLayoutParams(
                new LinearLayout.LayoutParams(lifeBarWidth, dpToPx(8))
        );

        OutlinedTextView txtVida = new OutlinedTextView(this);
        txtVida.setTextColor(Color.WHITE);
        txtVida.setTextSize(11);
        txtVida.setGravity(Gravity.CENTER);
        txtVida.setStroke(Color.BLACK, 3f);
        txtVida.setShadowLayer(2f, 1f, 1f, Color.BLACK);
        txtVida.setText(enemigo.getVidaActual() + " / " + enemigo.getVidaMax());


        vidaContainer.addView(vidaBar);
        vidaContainer.addView(txtVida);

        // ======================
        // MONTAJE
        // ======================
        root.addView(spriteContainer);
        root.addView(vidaContainer);

        // ======================
        // ESCALADO SEGURO (ANTI-CORTES)
        // ======================
        float targetScale = enemigo.isBoss() ? 1.15f : 1f;

        root.clearAnimation();
        root.animate().cancel();

        root.setScaleX(targetScale);
        root.setScaleY(targetScale);

        // Animación solo si se crea por primera vez
        root.setScaleX(0.9f);
        root.setScaleY(0.9f);
        root.animate()
                .scaleX(targetScale)
                .scaleY(targetScale)
                .setDuration(280)
                .start();

        // ======================
        // CLICK
        // ======================
        root.setOnClickListener(v -> {
            CombatSession c = GameManager.getInstance().getCurrentCombat();
            if (c != null && c.getCombateSystem() != null) {

                c.getCombateSystem().atacarEnemigo(enemigo);

                GameDatabase db = new GameDatabase(this);
                JugadorDao dao = new JugadorDao(db.getWritableDatabase());
                dao.sumarClicks(jugadorId, 1);

                //==============================================================================
                //==================== DEBUG PARA CLICKS TOTALES ===============================
                int total = dao.getTotalClicks(jugadorId);
                android.util.Log.d("CLICKS", "Click registrado. Total: " + total);
                //==============================================================================

                db.close();
            }
        });



        // ======================
        // REGISTRO UI
        // ======================
        EnemigoUI ui = new EnemigoUI();
        ui.root = root;
        ui.image = spriteView;
        ui.vidaBar = vidaBar;
        ui.txtVida = txtVida;
        enemigosUI.put(enemigo, ui);

        return root;
    }



    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }


    // ======================
    // LOOP UI
    // ======================
    private final Runnable updateRunnable = new Runnable() {
        @Override
        public void run() {

            CombatSession combat = GameManager.getInstance().getCurrentCombat();
            if (combat == null) return;

            Jugador jugador = combat.getJugador();

            int vidaActual = jugador.getStats().getVidaActual();
            int vidaMax = jugador.getStats().getVidaMaxFinal();

            txtVidaJugador.setText(
                    getString(R.string.activity_main_player_name, vidaActual, vidaMax)
            );
            int manaActual = jugador.getStats().getManaActual();
            int manaMax = jugador.getStats().getManaMaxFinal();

            barraManaJugador.setMax(manaMax);
            barraManaJugador.setProgress(manaActual);
            barraVidaJugador.setMax(vidaMax);
            barraVidaJugador.setProgress(vidaActual);

            txtManaJugador.setText(
                    getString(R.string.activity_main_mana_name, manaActual, manaMax)
            );

            for (Map.Entry<Enemigo, EnemigoUI> entry : enemigosUI.entrySet()) {

                Enemigo e = entry.getKey();
                EnemigoUI ui = entry.getValue();

                ui.txtVida.setText(
                        "HP: " + e.getVidaActual() + " / " + e.getVidaMax()
                );


                ui.vidaBar.setProgress(e.getVidaActual());

                ui.root.setAlpha(e.estaMuerto() ? 0.4f : 1f);
            }

            actualizarBuffs(jugador);

            // ======================
            // COOLDOWNS HABILIDADES
            // ======================
            actualizarBotonHabilidad(btnSkill1, cdSkill1, txtSkill1Mana, skill1);
            actualizarBotonHabilidad(btnSkill2, cdSkill2, txtSkill2Mana, skill2);
            actualizarBotonItem(btnItem1, cdItem1, txtItem1Cantidad, item1);
            actualizarBotonItem(btnItem2, cdItem2, txtItem2Cantidad, item2);

            uiHandler.postDelayed(this, 200);
        }
    };

    public class OutlinedTextView extends androidx.appcompat.widget.AppCompatTextView {

        private int strokeColor = Color.BLACK;
        private float strokeWidth = 3f;

        public OutlinedTextView(Context context) {
            super(context);
        }

        public OutlinedTextView(Context context, AttributeSet attrs) {
            super(context, attrs);
        }

        public OutlinedTextView(Context context, AttributeSet attrs, int defStyleAttr) {
            super(context, attrs, defStyleAttr);
        }

        public void setStroke(int color, float width) {
            strokeColor = color;
            strokeWidth = width;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {

            TextPaint paint = getPaint();
            int currentColor = getCurrentTextColor();

            // Dibujo borde
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokeWidth);
            paint.setColor(strokeColor);
            super.onDraw(canvas);

            // Dibujo texto normal
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(currentColor);
            super.onDraw(canvas);
        }
    }


    // ======================
    // COMBAT LISTENER
    // ======================
    @Override
    public void onOleadaStarted(List<Enemigo> enemigos) {

        runOnUiThread(() -> {
            SoundManager.preloadEnemySounds(this, enemigos);
            enemigosContainer.post(this::crearUIEnemigos);
        });
    }

    @Override
    public void onDamageDealt(Enemigo objetivo, int cantidad, boolean critico) {
        runOnUiThread(() -> {

            EnemigoUI ui = enemigosUI.get(objetivo);
            if (ui == null) return;

            EnemyVisualState state = objetivo.getVisualState();
            if (state == EnemyVisualState.ATTACK || state == EnemyVisualState.DEAD) {
                // solo feedback visual
                mostrarTextoFlotante(
                        ui.root,
                        String.valueOf(cantidad),
                        critico ? Color.RED : Color.WHITE
                );
                return;
            }

            String sprite = EnemySpriteResolver.resolve(objetivo);
            Drawable drawable = SpriteLoader.loadEnemySprite(this, sprite);
            if (drawable != null) {
                ui.image.setImageDrawable(drawable);
            }

            mostrarTextoFlotante(
                    ui.root,
                    String.valueOf(cantidad),
                    critico ? Color.RED : Color.WHITE
            );

            shakeEnemy(objetivo);

            if (ui.revertToIdleRunnable != null) {
                ui.image.removeCallbacks(ui.revertToIdleRunnable);
            }

            ui.revertToIdleRunnable = () -> {
                if (!objetivo.estaMuerto()
                        && objetivo.getVisualState() == EnemyVisualState.HIT) {

                    objetivo.setVisualState(EnemyVisualState.IDLE);

                    String idleSprite = EnemySpriteResolver.resolve(objetivo);
                    Drawable idleDrawable =
                            SpriteLoader.loadEnemySprite(this, idleSprite);

                    if (idleDrawable != null) {
                        ui.image.setImageDrawable(idleDrawable);
                    }
                }
            };

            ui.image.postDelayed(ui.revertToIdleRunnable, 300);
        });
    }


    @Override
    public void onEnemyAttack(Enemigo enemigo) {
        runOnUiThread(() -> {

            EnemigoUI ui = enemigosUI.get(enemigo);
            if (ui == null) return;

            enemigo.lockAnimation();

            enemigo.setVisualState(EnemyVisualState.ATTACK);
            flashJugadorDamage(txtVidaJugador);
            flashDamageOverlay();

            String sprite = EnemySpriteResolver.resolve(enemigo);
            Drawable drawable = SpriteLoader.loadEnemySprite(this, sprite);
            if (drawable != null) {
                ui.image.setImageDrawable(drawable);
            }

            SoundManager.playEnemySound(this, enemigo, EnemyVisualState.ATTACK);

            ui.revertToIdleRunnable = () -> {

                enemigo.unlockAnimation();

                if (!enemigo.estaMuerto()) {
                    enemigo.setVisualState(EnemyVisualState.IDLE);

                    String idleSprite = EnemySpriteResolver.resolve(enemigo);
                    Drawable idleDrawable = SpriteLoader.loadEnemySprite(this, idleSprite);

                    if (idleDrawable != null) {
                        ui.image.setImageDrawable(idleDrawable);
                    }

                    if (enemigo.isBoss()) {
                        ui.root.requestLayout();
                        ui.root.invalidate();
                    }
                }
            };

            ui.image.postDelayed(ui.revertToIdleRunnable, 300);
        });
    }

    @Override
    public void onEnemyDied(Enemigo enemigo) {
        runOnUiThread(() -> {
            enemigo.unlockAnimation();
            EnemigoUI ui = enemigosUI.get(enemigo);
            if (ui == null) return;

            if (ui.revertToIdleRunnable != null) {
                ui.image.removeCallbacks(ui.revertToIdleRunnable);
                ui.revertToIdleRunnable = null;
            }

            String sprite = EnemySpriteResolver.resolve(enemigo);
            Drawable drawable = SpriteLoader.loadEnemySprite(this, sprite);

            if (drawable != null) {
                ui.image.setImageDrawable(drawable);
            }

            SoundManager.playEnemySound(
                    this,
                    enemigo,
                    EnemyVisualState.DEAD
            );
        });
    }

    private void shakeEnemy(Enemigo enemigo) {

        EnemigoUI ui = enemigosUI.get(enemigo);
        if (ui == null || ui.isShaking) return;

        View v = ui.root;
        ui.isShaking = true;

        v.animate().cancel();
        v.setTranslationX(0);

        float shake = dpToPx(6);

        v.animate()
                .translationX(shake)
                .setDuration(40)
                .withEndAction(() ->
                        v.animate()
                                .translationX(-shake)
                                .setDuration(40)
                                .withEndAction(() ->
                                        v.animate()
                                                .translationX(0)
                                                .setDuration(40)
                                                .withEndAction(() -> ui.isShaking = false)
                                                .start()
                                )
                                .start()
                )
                .start();
    }

    @Override
    public void onEvaded(Enemigo objetivo) {
        runOnUiThread(() -> {
            EnemigoUI ui = enemigosUI.get(objetivo);
            if (ui != null) {
                mostrarTextoFlotante(ui.root, getString(R.string.game_msg_evaded), Color.LTGRAY);
            }
        });
    }

    @Override
    public void onCombatWon() {

        if (bossStartTime > 0) {

            long tiempoBoss = System.currentTimeMillis() - bossStartTime;

            GameDatabase db = new GameDatabase(this);
            JugadorDao dao = new JugadorDao(db.getWritableDatabase());

            // Guardar mejor tiempo
            dao.actualizarMejorTiempoBoss(jugadorId, faseId, tiempoBoss);

            // LEER DE BD EL MEJOR TIEMPO ACTUAL
            Long mejorTiempo = dao.getMejorTiempoBoss(jugadorId, faseId);

            //===============================================================
            // ================= DEBUG PARA TIEMPO DE BOSS ==================
            Log.d(
                    "BOSS_TIME",
                    "Boss " + faseId +
                            " | Tiempo actual: " + tiempoBoss + " ms" +
                            " | Mejor guardado: " + mejorTiempo + " ms"
            );
            //===============================================================

            db.close();
        }

        runOnUiThread(() -> mostrarResultado(true));
    }



    @Override
    public void onCombatLost() {

        try {
            GameDatabase db = new GameDatabase(this);
            JugadorDao dao = new JugadorDao(db.getWritableDatabase());
            dao.incrementarMuertes(jugadorId);

            //=================================================================================
            // ========================== DEBUG PARA MUERTES TOTALES ==========================
            int muertes = dao.getTotalMuertes(jugadorId);
            android.util.Log.d("MUERTES", "Muertes totales = " + muertes);
            //=================================================================================

            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        runOnUiThread(() -> mostrarResultado(false));
    }


    private void mostrarResultado(boolean victoria) {

        uiHandler.removeCallbacksAndMessages(null);

        ResultadoCombateDialog dialog =
                ResultadoCombateDialog.newInstance(victoria);

        if (victoria) {
            RewardResult rewards = GameManager.getInstance().getPendingRewards();
            dialog.setRewards(rewards);
        }

        dialog.setOnContinuarListener(() -> {

            if (victoria) {
                GameManager.getInstance().confirmarVictoria();
            } else {
                GameManager.getInstance().confirmarDerrota();
            }

            finish();
        });

        dialog.show(getSupportFragmentManager(), "resultado");
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        uiHandler.removeCallbacksAndMessages(null);
    }
    

    @Override
    public void onDebuffApplied(Enemigo objetivo, String nombre) {
        runOnUiThread(() -> {
            EnemigoUI ui = enemigosUI.get(objetivo);
            if (ui != null) {
                mostrarTextoFlotante(
                        ui.root,
                        nombre,
                        Color.GREEN
                );
            }
        });
    }


    // ======================
    // TEXTO FLOTANTE
    // ======================
    private void mostrarTextoFlotante(View anchor, String texto, int color) {

        TextView tv = new TextView(this);
        tv.setText(texto);
        tv.setTextSize(22);
        tv.setTextColor(color);
        tv.setShadowLayer(4, 2, 2, Color.BLACK);

        int[] loc = new int[2];
        anchor.getLocationOnScreen(loc);
        FrameLayout root = findViewById(android.R.id.content);

        // Posición X centrada en el anchor
        float startX = loc[0] + anchor.getWidth() / 2f;

        // Posición Y un poco más abajo (ajustable)
        float startY = loc[1] + anchor.getHeight() * 0.1f;

        tv.setX(startX);
        tv.setY(startY);

        root.addView(tv);

        tv.animate()
                .translationYBy(-120f) // subida suave
                .alpha(0f)
                .setDuration(800)
                .withEndAction(() -> root.removeView(tv))
                .start();
    }

    private void actualizarBotonHabilidad(
            ImageButton btn,
            ProgressBar cdBar,
            TextView txtManaCost,
            Habilidad h
    ) {

        // ======================
        // SLOT VACÍO
        // ======================
        if (h == null) {
            btn.setEnabled(false);
            btn.setAlpha(0.4f);
            btn.setImageResource(R.drawable.ic_slot_empty); // opcional
            cdBar.setVisibility(View.GONE);
            txtManaCost.setVisibility(View.GONE);
            return;
        }

        // ======================
        // ICONO
        // ======================
        btn.setImageResource(getDrawableId(h.animKey));

        // ======================
        // COSTE DE MANÁ
        // ======================
        txtManaCost.setVisibility(View.VISIBLE);
        txtManaCost.setText(String.valueOf(h.manaCost));

        Jugador jugador =
                GameManager.getInstance()
                        .getCurrentCombat()
                        .getJugador();

        int costeFinalMana =
                jugador.getPasivas()
                        .calcularCosteManaFinal(h.manaCost);

        txtManaCost.setText(String.valueOf(costeFinalMana));

        boolean tieneMana =
                jugador.getStats().tieneMana(costeFinalMana);

        txtManaCost.setTextColor(
                tieneMana ? Color.parseColor("#64B5F6") : Color.RED
        );

        // ======================
        // COOLDOWN (ESTADO PURO)
        // ======================
        if (h.estaEnCooldown()) {

            btn.setEnabled(false);
            btn.setAlpha(0.4f);

            cdBar.setVisibility(View.VISIBLE);
            cdBar.setProgress((int) (h.getCooldownRatio() * 100));
            return;
        }

        // ======================
        // SIN MANÁ
        // ======================
        if (!tieneMana) {
            btn.setEnabled(false);
            btn.setAlpha(0.3f);
            cdBar.setVisibility(View.GONE);
            return;
        }

        // ======================
        // HABILIDAD DISPONIBLE
        // ======================
        btn.setEnabled(true);
        btn.setAlpha(1f);
        cdBar.setVisibility(View.GONE);
    }




    @Override
    public void onHabilidadUsada(Habilidad habilidad, List<Enemigo> objetivos) {
        Log.d("SKILL", "Habilidad usada: " + habilidad.nombre);
        runOnUiThread(() -> {

            SoundManager.play(habilidad.soundKey);

            for (Enemigo enemigo : objetivos) {
                EnemigoUI ui = enemigosUI.get(enemigo);
                if (ui == null) continue;

                switch (habilidad.animKey) {
                    case "fireball":
                        effectManager.playFireball(ui.root);
                        break;

                    case "poison":
                        effectManager.playPoison(ui.root);
                        break;

                    case "heal":
                        effectManager.playHealGlobal();
                        break;

                    case "crit":
                        effectManager.playDamageBuffGlobal();
                        break;
                }
            }


        });
    }

    @Override
    public void onDamageDealtSkill(Enemigo objetivo, int cantidad) {
        runOnUiThread(() -> {
            EnemigoUI ui = enemigosUI.get(objetivo);
            if (ui != null) {
                mostrarTextoFlotante(
                        ui.root,
                        String.valueOf(cantidad),
                        Color.parseColor("#FF9800")
                );
            }
        });
    }


    @Override
    public void onItemUsado(Item item, List<Personaje> objetivos) {

        runOnUiThread(() -> {

            // Sonido del item (UNA VEZ)
            SoundManager.play(item.soundKey);

            // Anchor del jugador (HUD)
            View anchorJugador = txtVidaJugador;

            switch (item.animKey) {

                case "heal":
                    effectManager.playHealGlobal();
                    break;

                case "mana":
                    effectManager.playManaGlobal();
                    break;

                case "damage_buff":
                    effectManager.playDamageBuffGlobal();
                    break;

                default:
                    Log.w("ITEM", "AnimKey desconocida: " + item.animKey);
                    break;
            }
        });
    }

    private void setupItemButtons(Jugador jugador) {

        ItemJugadorComponent items = jugador.getItems();

        // SLOT 1
        item1 = items.getItemEnSlot(1);
        if (item1 != null) {
            btnItem1.setOnClickListener(v -> usarItem(item1));
        } else {
            btnItem1.setEnabled(false);
        }

        // SLOT 2
        item2 = items.getItemEnSlot(2);
        if (item2 != null) {
            btnItem2.setOnClickListener(v -> usarItem(item2));
        } else {
            btnItem2.setEnabled(false);
        }
    }

    private void usarItem(Item item) {

        CombatSession combat = GameManager.getInstance().getCurrentCombat();
        if (combat == null) return;

        CombateSystem system = combat.getCombateSystem();
        if (system == null) return;

        system.usarItem(item);
    }

    private void actualizarBotonItem(
            ImageButton btn,
            ProgressBar cdBar,
            TextView txtCantidad,
            Item item
    ) {

        // ======================
        // SLOT VACÍO
        // ======================
        if (item == null) {
            btn.setEnabled(false);
            btn.setAlpha(0.3f);
            btn.setImageResource(R.drawable.ic_slot_empty);

            txtCantidad.setVisibility(View.GONE);
            cdBar.setVisibility(View.GONE);
            return;
        }

        // ======================
        // ICONO
        // ======================
        btn.setImageResource(getDrawableId(item.iconKey));

        // ======================
        // CANTIDAD
        // ======================
        txtCantidad.setVisibility(View.VISIBLE);
        txtCantidad.setText("x" + item.getCantidad());
        txtCantidad.setTextColor(
                item.getCantidad() > 0 ? Color.WHITE : Color.RED
        );

        // ======================
        // SIN CANTIDAD
        // ======================
        if (item.seHaAgotado()) {
            btn.setEnabled(false);
            btn.setAlpha(0.35f);
            cdBar.setVisibility(View.GONE);
            return;
        }

        // ======================
        // COOLDOWN (ESTADO)
        // ======================
        if (item.estaEnCooldown()) {
            btn.setEnabled(false);
            btn.setAlpha(0.4f);
            cdBar.setVisibility(View.VISIBLE);
            cdBar.setProgress((int) (item.getCooldownRatio() * 100));
            return;
        }

        // ======================
        // DISPONIBLE
        // ======================
        btn.setEnabled(true);
        btn.setAlpha(1f);
        cdBar.setVisibility(View.GONE);
    }

    private void actualizarBuffs(Jugador jugador) {

        buffsContainer.removeAllViews();

        for (StatModifier mod : jugador.getStats().getActiveModifiers()) {

            int segundos = mod.getRemainingSeconds();

            TextView tv = new TextView(this);
            tv.setTextSize(12);
            tv.setPadding(12, 6, 12, 6);
            tv.setTextColor(Color.WHITE);

            String nombreBuff;
            int color;

            switch (mod.stat) {

                case VIDA_MAX:
                    nombreBuff = "HP+";
                    color = Color.parseColor("#E53935"); // rojo vida
                    break;

                case MANA_MAX:
                    nombreBuff = "MP+";
                    color = Color.parseColor("#1E88E5"); // azul maná
                    break;

                case ATAQUE:
                    nombreBuff = "ATQ";
                    color = Color.parseColor("#FF5252"); // rojo ataque
                    break;

                case DEFENSA:
                    nombreBuff = "DEF";
                    color = Color.parseColor("#4CAF50"); // verde defensa
                    break;

                case VEL_ATAQUE:
                    nombreBuff = "VEL";
                    color = Color.parseColor("#26C6DA"); // cian velocidad
                    break;

                case CRITICO:
                    nombreBuff = "CRT";
                    color = Color.parseColor("#FFD600"); // amarillo crítico
                    break;

                case DANIO_CRITICO:
                    nombreBuff = "DCR";
                    color = Color.parseColor("#FFB300"); // dorado daño crítico
                    break;

                case PUNTERIA:
                    nombreBuff = "ACC";
                    color = Color.parseColor("#AB47BC"); // morado precisión
                    break;

                case ESQUIVA:
                    nombreBuff = "EVA";
                    color = Color.parseColor("#7E57C2"); // violeta evasión
                    break;

                case VIDA_REGEN:
                    nombreBuff = "REG";
                    color = Color.parseColor("#66BB6A"); // verde regen
                    break;

                case MANA_REGEN:
                    nombreBuff = "MPR";
                    color = Color.parseColor("#42A5F5"); // azul regen maná
                    break;

                default:
                    nombreBuff = mod.stat.name();
                    color = Color.GRAY;
            }

            tv.setText(nombreBuff + " " + segundos + "s");
            tv.setBackgroundColor(color);
            tv.setAlpha(0.85f);

            buffsContainer.addView(tv);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        construirVistas(newConfig);
        hideSystemUI();
    }

    public void construirVistas(Configuration newConfig){
        aplicarOrientacion(newConfig);
        enemigosContainer.post(this::crearUIEnemigos);
        syncEnemyVisualStates();
    }



    private void aplicarOrientacion(Configuration config) {

        LinearLayout bottomBar = findViewById(R.id.bottomBar);
        LinearLayout rowSkills = findViewById(R.id.rowSkills);
        LinearLayout rowItems = findViewById(R.id.rowItems);
        LinearLayout groupVida = findViewById(R.id.groupVida);
        LinearLayout groupMana = findViewById(R.id.groupMana);
        View containerVida = findViewById(R.id.containerBarraVida);
        View containerMana = findViewById(R.id.containerBarraMana);
        View spacerHUD = findViewById(R.id.spacerHUD);

        applySystemBarInsets(bottomBar);

        if (config.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            // 1. Orientación de las filas
            groupVida.setOrientation(LinearLayout.HORIZONTAL);
            groupMana.setOrientation(LinearLayout.HORIZONTAL);
            spacerHUD.setVisibility(View.GONE); // Menos espacio entre filas

            int anchoTextoFijo = dpToPx(180);

            ViewGroup.LayoutParams paramsTxtVida = txtVidaJugador.getLayoutParams();
            paramsTxtVida.width = anchoTextoFijo;
            txtVidaJugador.setLayoutParams(paramsTxtVida);

            ViewGroup.LayoutParams paramsTxtMana = txtManaJugador.getLayoutParams();
            paramsTxtMana.width = anchoTextoFijo;
            txtManaJugador.setLayoutParams(paramsTxtMana);



            // 2. Ajustar Barra Vida: Que rellene el espacio tras el nombre
            LinearLayout.LayoutParams pVida = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1.0f);
            containerVida.setLayoutParams(pVida);

            // 3. Ajustar Barra Maná: Que rellene el espacio entre texto y buffs
            LinearLayout.LayoutParams pMana = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1.0f);
            pMana.rightMargin = dpToPx(12);
            containerMana.setLayoutParams(pMana);




            // Reducir grosores y textos como ya hacías
            barraVidaJugador.getLayoutParams().height = dpToPx(6);
            barraManaJugador.getLayoutParams().height = dpToPx(5);

            // Vida más fina
                        ViewGroup.LayoutParams vidaParams = barraVidaJugador.getLayoutParams();
                        vidaParams.height = dpToPx(6);
                        barraVidaJugador.setLayoutParams(vidaParams);

            // Mana más fina
                        ViewGroup.LayoutParams manaParams = barraManaJugador.getLayoutParams();
                        manaParams.height = dpToPx(6);
                        barraManaJugador.setLayoutParams(manaParams);

            // Texto más pequeño
                        txtVidaJugador.setTextSize(14);
                        txtManaJugador.setTextSize(10);

            // Menos separación de buffs
                        ViewGroup.MarginLayoutParams buffParams =
                                (ViewGroup.MarginLayoutParams) buffsContainer.getLayoutParams();
                        //buffParams.topMargin = dpToPx(4);
                        buffsContainer.getLayoutParams().width = dpToPx(160);
                        buffsContainer.setLayoutParams(buffParams);

            // Barra más baja en horizontal
            ViewGroup.LayoutParams params = bottomBar.getLayoutParams();
            params.height = dpToPx(80);
            bottomBar.setLayoutParams(params);

            bottomBar.setOrientation(LinearLayout.HORIZONTAL);

            rowSkills.setOrientation(LinearLayout.HORIZONTAL);
            rowItems.setOrientation(LinearLayout.HORIZONTAL);

            rowSkills.setLayoutParams(
                    new LinearLayout.LayoutParams(0, MATCH_PARENT, 1f)
            );
            rowItems.setLayoutParams(
                    new LinearLayout.LayoutParams(0, MATCH_PARENT, 1f)
            );

        } else {
            groupVida.setOrientation(LinearLayout.VERTICAL);
            groupMana.setOrientation(LinearLayout.VERTICAL);
            spacerHUD.setVisibility(View.VISIBLE);

            // Volver a match_parent (sin pesos)
            containerVida.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
            containerMana.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

            ViewGroup.LayoutParams paramsTxtVida = txtVidaJugador.getLayoutParams();
            paramsTxtVida.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            txtVidaJugador.setLayoutParams(paramsTxtVida);

            ViewGroup.LayoutParams paramsTxtMana = txtManaJugador.getLayoutParams();
            paramsTxtMana.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            txtManaJugador.setLayoutParams(paramsTxtMana);

            barraVidaJugador.getLayoutParams().height = dpToPx(10);
            barraManaJugador.getLayoutParams().height = dpToPx(8);

            // Vida normal
            ViewGroup.LayoutParams vidaParams = barraVidaJugador.getLayoutParams();
            vidaParams.height = dpToPx(10);
            barraVidaJugador.setLayoutParams(vidaParams);

            // Mana normal
            ViewGroup.LayoutParams manaParams = barraManaJugador.getLayoutParams();
            manaParams.height = dpToPx(8);
            barraManaJugador.setLayoutParams(manaParams);

            // Texto normal
            txtVidaJugador.setTextSize(18);
            txtManaJugador.setTextSize(12);

            // Buffs normales
            ViewGroup.MarginLayoutParams buffParams =
                    (ViewGroup.MarginLayoutParams) buffsContainer.getLayoutParams();
            //buffParams.topMargin = dpToPx(10);
            buffsContainer.getLayoutParams().width = dpToPx(120);
            buffsContainer.setLayoutParams(buffParams);

            // Barra normal en vertical
            ViewGroup.LayoutParams params = bottomBar.getLayoutParams();
            params.height = dpToPx(160);
            bottomBar.setLayoutParams(params);

            bottomBar.setOrientation(LinearLayout.VERTICAL);

            rowSkills.setLayoutParams(
                    new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f)
            );
            rowItems.setLayoutParams(
                    new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f)
            );
        }
    }

    private int getDrawableId(String iconKey) {
        if (iconKey == null || iconKey.isEmpty()) {
            return R.drawable.ic_unknown; // fallback
        }

        int resId = getResources().getIdentifier(
                iconKey,
                "drawable",
                getPackageName()
        );

        return resId != 0 ? resId : R.drawable.ic_unknown;
    }


    // Esto inyecta el idioma ANTES de que se cree la pantalla
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(AjustesManager.aplicarIdioma(newBase));
    }

    protected void onPause() {
        super.onPause();
        MusicManager.pause();
        GameManager.getInstance().setVenimosDeCombate(true);

        uiHandler.removeCallbacks(updateRunnable);
        GameManager.getInstance().onAppPaused();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUI();
        MusicManager.resume();
        MusicManager.aplicarVolumen(this);
        uiHandler.post(updateRunnable);
        GameManager.getInstance().onAppResumed();

        syncEnemyVisualStates();
    }

    private void syncEnemyVisualStates() {
        for (Map.Entry<Enemigo, EnemigoUI> entry : enemigosUI.entrySet()) {

            Enemigo enemigo = entry.getKey();
            EnemigoUI ui = entry.getValue();

            EnemyVisualState state = enemigo.getVisualState();

            if (state == EnemyVisualState.DEAD) {

                String sprite = EnemySpriteResolver.resolve(enemigo);
                Drawable drawable = SpriteLoader.loadEnemySprite(this, sprite);

                if (drawable != null) {
                    ui.image.setImageDrawable(drawable);
                }

            } else {
                enemigo.setVisualState(EnemyVisualState.IDLE);

                String idleSprite = EnemySpriteResolver.resolve(enemigo);
                Drawable idleDrawable = SpriteLoader.loadEnemySprite(this, idleSprite);

                if (idleDrawable != null) {
                    ui.image.setImageDrawable(idleDrawable);
                }
            }
        }
    }

    private void flashDamageOverlay() {

        if (damageOverlay == null) return;

        damageOverlay.animate().cancel();

        damageOverlay.setAlpha(0.08f);

        damageOverlay.animate()
                .alpha(0f)
                .setDuration(160)
                .start();
    }

    private void flashJugadorDamage(View v) {

        v.animate().cancel();

        v.setBackgroundColor(Color.argb(50, 255, 0, 0));

        v.postDelayed(() ->
                        v.setBackgroundColor(Color.TRANSPARENT),
                120
        );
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

    @Override
    public void onDamageDealtDebuff(Enemigo objetivo, int cantidad, String nombre) {
        runOnUiThread(() -> {
            EnemigoUI ui = enemigosUI.get(objetivo);
            if (ui != null) {

                int color;
                switch (nombre) {
                    case "Veneno":
                        color = Color.parseColor("#66BB6A"); // verde
                        break;
                    case "Quemadura":
                        color = Color.parseColor("#EF5350"); // rojo fuego
                        break;
                    default:
                        color = Color.parseColor("#66BB6A");;
                }

                mostrarTextoFlotante(
                        ui.root,
                        String.valueOf(cantidad),
                        color
                );
            }
        });
    }
}


