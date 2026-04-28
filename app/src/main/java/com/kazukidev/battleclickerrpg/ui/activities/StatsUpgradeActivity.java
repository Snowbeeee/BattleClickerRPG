package com.kazukidev.battleclickerrpg.ui.activities;

import static com.kazukidev.battleclickerrpg.data.contract.JugadorPasivasContract.COLUMN_AUTO_AREA;
import static com.kazukidev.battleclickerrpg.data.contract.JugadorPasivasContract.COLUMN_DOBLE_GOLPE;
import static com.kazukidev.battleclickerrpg.data.contract.JugadorPasivasContract.COLUMN_REDUCCION_CD;
import static com.kazukidev.battleclickerrpg.data.contract.JugadorPasivasContract.COLUMN_REDUCCION_MANA;

import android.content.Context;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.Html; // IMPORTANTE: Necesario para los colores
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.core.manager.GameExtras;
import com.kazukidev.battleclickerrpg.data.AjustesManager;
import com.kazukidev.battleclickerrpg.data.dao.*;
import com.kazukidev.battleclickerrpg.data.model.JugadorHabilidadModel;
import com.kazukidev.battleclickerrpg.data.model.JugadorPasivasModel;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;

import java.util.List;
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;

public class StatsUpgradeActivity extends BaseActivity {

    // DAO PASIVAS
    private JugadorPasivasDao jugadorPasivasDao;
    private static final int PASIVA_MAX_LEVEL = 5;

    // ViewHolders pasivas
    private StatViewHolder holderAutoArea;
    private StatViewHolder holderDobleGolpe;
    private StatViewHolder holderReduccionCd;
    private StatViewHolder holderReduccionMana;

    // Estado pasivas
    private int autoAreaNivel;
    private int dobleGolpeNivel;
    private int reduccionCdNivel;
    private int reduccionManaNivel;

    private static final int MAX_LEVEL = 50;
    private int jugadorId;
    private int oroJugador;
    private int nivelJugador;

    // DAOs
    private JugadorDao jugadorDao;
    private AtaqueNivelDao ataqueNivelDao;
    private DefensaNivelDao defensaNivelDao;
    private VelocidadNivelDao velocidadNivelDao;
    private JugadorStatNivelDao jugadorStatNivelDao;
    private JugadorHabilidadDao jugadorHabilidadDao;
    private BolaFuegoNivelDao bolaFuegoNivelDao;
    private VenenoNivelDao venenoNivelDao;
    private CriticoNivelDao criticoNivelDao;
    private CuracionNivelDao curacionNivelDao;
    private PasivaAutoAreaDao pasivaAutoAreaDao;

    // View Holders
    private StatViewHolder holderAtaque;
    private StatViewHolder holderDefensa;
    private StatViewHolder holderVelocidad;
    private StatViewHolder holderBolaFuego;
    private StatViewHolder holderVeneno;
    private StatViewHolder holderCritico;
    private StatViewHolder holderCuracion;

    private TextView txtOroActual;
    private TextView txtNivelActual;
    private Button btnBack;

    // VARIABLES PARA EL SISTEMA DE PESTAÑAS (TABS)
    private Button btnTabStats, btnTabSkills, btnTabPassives;
    private LinearLayout layoutSectionStats, layoutSectionSkills, layoutSectionPassives;

    // Variables de estado
    private int ataqueNivelFinal, defensaNivelFinal, velocidadAtaqueNivelFinal;
    private int nivelesMaxMejoraAtaque, nivelesMaxMejoraDefensa, nivelesMaxMejoraVelocidad;

    private int bolaFuegoNivelFinal = 1, venenoNivelFinal = 1, criticoNivelFinal = 1, curacionNivelFinal = 1;
    private int nivelesMaxMejoraBolaFuego, nivelesMaxMejoraVeneno, nivelesMaxMejoraCritico, nivelesMaxMejoraCuracion;

    private int autoAreaNivelInicial;
    private int dobleGolpeNivelInicial;
    private int reduccionCdNivelInicial;
    private int reduccionManaNivelInicial;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AjustesManager.aplicarIdioma(this);
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_stats_upgrade);
        hideSystemUI();

        // --- BD ---
        GameDatabase dbHelper = new GameDatabase(this);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        jugadorPasivasDao = new JugadorPasivasDao(db);
        jugadorDao = new JugadorDao(db);
        ataqueNivelDao = new AtaqueNivelDao(db);
        defensaNivelDao = new DefensaNivelDao(db);
        velocidadNivelDao = new VelocidadNivelDao(db);
        jugadorStatNivelDao = new JugadorStatNivelDao(db);
        jugadorHabilidadDao = new JugadorHabilidadDao(db);
        bolaFuegoNivelDao = new BolaFuegoNivelDao(db);
        venenoNivelDao = new VenenoNivelDao(db);
        criticoNivelDao = new CriticoNivelDao(db);
        curacionNivelDao = new CuracionNivelDao(db);
        pasivaAutoAreaDao = new PasivaAutoAreaDao(db);

        jugadorId = getIntent().getIntExtra(GameExtras.EXTRA_JUGADOR_ID, -1);
        if (jugadorId == -1) { finish(); return; }

        initializeViews();

        if (savedInstanceState != null) {
            nivelJugador = savedInstanceState.getInt("NIVEL_JUGADOR");
            oroJugador = savedInstanceState.getInt("ORO");

            ataqueNivelFinal = savedInstanceState.getInt("ATAQUE");
            defensaNivelFinal = savedInstanceState.getInt("DEFENSA");
            velocidadAtaqueNivelFinal = savedInstanceState.getInt("VELOCIDAD");

            bolaFuegoNivelFinal = savedInstanceState.getInt("FUEGO");
            venenoNivelFinal = savedInstanceState.getInt("VENENO");
            criticoNivelFinal = savedInstanceState.getInt("CRITICO");
            curacionNivelFinal = savedInstanceState.getInt("CURACION");

            autoAreaNivel = savedInstanceState.getInt("AUTO_AREA");
            dobleGolpeNivel = savedInstanceState.getInt("DOBLE_GOLPE");
            reduccionCdNivel = savedInstanceState.getInt("RED_CD");
            reduccionManaNivel = savedInstanceState.getInt("RED_MANA");

            autoAreaNivelInicial = savedInstanceState.getInt("AUTO_AREA_INIT");
            dobleGolpeNivelInicial = savedInstanceState.getInt("DOBLE_GOLPE_INIT");
            reduccionCdNivelInicial = savedInstanceState.getInt("RED_CD_INIT");
            reduccionManaNivelInicial = savedInstanceState.getInt("RED_MANA_INIT");

            recalcularMaximos();
        } else {
            loadInitialData();
        }

        setupTabs();
        setupClickListeners();
        updateAllUI();

        if (savedInstanceState != null) {
            int savedTab = savedInstanceState.getInt("TAB_INDEX", 0);
            showTab(savedTab);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("NIVEL_JUGADOR", nivelJugador);
        outState.putInt("ORO", oroJugador);
        outState.putInt("ATAQUE", ataqueNivelFinal);
        outState.putInt("DEFENSA", defensaNivelFinal);
        outState.putInt("VELOCIDAD", velocidadAtaqueNivelFinal);
        outState.putInt("FUEGO", bolaFuegoNivelFinal);
        outState.putInt("VENENO", venenoNivelFinal);
        outState.putInt("CRITICO", criticoNivelFinal);
        outState.putInt("CURACION", curacionNivelFinal);

        outState.putInt("AUTO_AREA", autoAreaNivel);
        outState.putInt("DOBLE_GOLPE", dobleGolpeNivel);
        outState.putInt("RED_CD", reduccionCdNivel);
        outState.putInt("RED_MANA", reduccionManaNivel);
        outState.putInt("AUTO_AREA_INIT", autoAreaNivelInicial);
        outState.putInt("DOBLE_GOLPE_INIT", dobleGolpeNivelInicial);
        outState.putInt("RED_CD_INIT", reduccionCdNivelInicial);
        outState.putInt("RED_MANA_INIT", reduccionManaNivelInicial);

        int currentTab = 0;
        if (layoutSectionSkills.getVisibility() == View.VISIBLE) currentTab = 1;
        else if (layoutSectionPassives.getVisibility() == View.VISIBLE) currentTab = 2;

        outState.putInt("TAB_INDEX", currentTab);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(AjustesManager.aplicarIdioma(newBase));
    }

    private void loadInitialData() {
        JugadorPasivasModel pasivas = jugadorPasivasDao.getPasivas(jugadorId);

        autoAreaNivel = pasivas.getAutoAreaNivel();
        dobleGolpeNivel = pasivas.getDobleGolpeNivel();
        reduccionCdNivel = pasivas.getReduccionCdNivel();
        reduccionManaNivel = pasivas.getReduccionManaNivel();

        autoAreaNivelInicial = autoAreaNivel;
        dobleGolpeNivelInicial = dobleGolpeNivel;
        reduccionCdNivelInicial = reduccionCdNivel;
        reduccionManaNivelInicial = reduccionManaNivel;

        oroJugador = jugadorDao.getDatosJugador(jugadorId).oro;
        nivelJugador = jugadorDao.getDatosJugador(jugadorId).nivel;

        ataqueNivelFinal = jugadorStatNivelDao.getNivelesJugador(jugadorId).ataqueNivel;
        defensaNivelFinal = jugadorStatNivelDao.getNivelesJugador(jugadorId).defensaNivel;
        velocidadAtaqueNivelFinal = jugadorStatNivelDao.getNivelesJugador(jugadorId).velocidadAtaqueNivel;

        List<JugadorHabilidadModel> habilidades = jugadorHabilidadDao.getHabilidadesJugador(jugadorId);
        bolaFuegoNivelFinal = 1; venenoNivelFinal = 1; criticoNivelFinal = 1; curacionNivelFinal = 1;

        for(JugadorHabilidadModel h : habilidades) {
            if(h.habilidadId == 1) bolaFuegoNivelFinal = h.nivel;
            else if(h.habilidadId == 2) venenoNivelFinal = h.nivel;
            else if(h.habilidadId == 3) criticoNivelFinal = h.nivel;
            else if(h.habilidadId == 4) curacionNivelFinal = h.nivel;
        }
        recalcularMaximos();
    }

    private void recalcularMaximos() {
        nivelesMaxMejoraAtaque = ataqueNivelDao.calculateMaxLevels(ataqueNivelFinal, oroJugador, nivelJugador);
        nivelesMaxMejoraDefensa = defensaNivelDao.calculateMaxLevels(defensaNivelFinal, oroJugador, nivelJugador);
        nivelesMaxMejoraVelocidad = velocidadNivelDao.calculateMaxLevels(velocidadAtaqueNivelFinal, oroJugador, nivelJugador);
        nivelesMaxMejoraBolaFuego = bolaFuegoNivelDao.calculateMaxLevels(bolaFuegoNivelFinal, oroJugador, nivelJugador);
        nivelesMaxMejoraVeneno = venenoNivelDao.calculateMaxLevels(venenoNivelFinal, oroJugador, nivelJugador);
        nivelesMaxMejoraCritico = criticoNivelDao.calculateMaxLevels(criticoNivelFinal, oroJugador, nivelJugador);
        nivelesMaxMejoraCuracion = curacionNivelDao.calculateMaxLevels(curacionNivelFinal, oroJugador, nivelJugador);
    }

    private void initializeViews() {
        txtOroActual = findViewById(R.id.txtOroActual);
        txtNivelActual = findViewById(R.id.txtNivelActual);
        btnBack = findViewById(R.id.btnBack);

        btnTabStats = findViewById(R.id.btnTabStats);
        btnTabSkills = findViewById(R.id.btnTabSkills);
        btnTabPassives = findViewById(R.id.btnTabPassives);

        layoutSectionStats = findViewById(R.id.layoutSectionStats);
        layoutSectionSkills = findViewById(R.id.layoutSectionSkills);
        layoutSectionPassives = findViewById(R.id.layoutSectionPassives);

        holderAtaque = new StatViewHolder(findViewById(R.id.cardAtaque), getString(R.string.stats_ataque), R.drawable.ic_stat_attack);
        holderDefensa = new StatViewHolder(findViewById(R.id.cardDefensa), getString(R.string.stats_defensa), R.drawable.ic_launcher_background);
        holderVelocidad = new StatViewHolder(findViewById(R.id.cardVelocidad), getString(R.string.stats_velocidad), R.drawable.ic_launcher_background);

        holderBolaFuego = new StatViewHolder(findViewById(R.id.cardBolaFuego), getString(R.string.stats_bola_fuego), R.drawable.ic_launcher_background);
        holderVeneno = new StatViewHolder(findViewById(R.id.cardVeneno), getString(R.string.stats_veneno), R.drawable.ic_launcher_background);
        holderCritico = new StatViewHolder(findViewById(R.id.cardCritico), getString(R.string.stats_critico), R.drawable.ic_launcher_background);
        holderCuracion = new StatViewHolder(findViewById(R.id.cardCuracion), getString(R.string.stats_curacion), R.drawable.ic_launcher_background);


        holderAutoArea = new StatViewHolder(
                findViewById(R.id.cardAutoArea),
                getString(R.string.passive_auto_area),
                R.drawable.ic_aoe
        );

        holderDobleGolpe = new StatViewHolder(
                findViewById(R.id.cardDobleGolpe),
                getString(R.string.passive_double_hit),
                R.drawable.ic_double_hit
        );

        holderReduccionCd = new StatViewHolder(
                findViewById(R.id.cardReduccionCd),
                getString(R.string.passive_cd_reduction),
                R.drawable.ic_cooldown
        );

        holderReduccionMana = new StatViewHolder(
                findViewById(R.id.cardReduccionMana),
                getString(R.string.passive_mana_reduction),
                R.drawable.ic_mana
        );
    }

    private void setupTabs() {
        btnTabStats.setOnClickListener(v -> {
            SoundManager.play("cambio");
            showTab(0);
        });
        btnTabSkills.setOnClickListener(v -> {
            SoundManager.play("cambio");
            showTab(1);
        });
        btnTabPassives.setOnClickListener(v -> {
            SoundManager.play("cambio");
            showTab(2);
        });

        if (layoutSectionStats.getVisibility() != View.VISIBLE &&
                layoutSectionSkills.getVisibility() != View.VISIBLE &&
                layoutSectionPassives.getVisibility() != View.VISIBLE) {
            showTab(0);
        }
    }

    private void showTab(int tabIndex) {
        layoutSectionStats.setVisibility(tabIndex == 0 ? View.VISIBLE : View.GONE);
        layoutSectionSkills.setVisibility(tabIndex == 1 ? View.VISIBLE : View.GONE);
        layoutSectionPassives.setVisibility(tabIndex == 2 ? View.VISIBLE : View.GONE);

        int colorActivo = Color.parseColor("#FFB74D");
        int colorInactivo = Color.parseColor("#2C2C2C");
        int textoActivo = Color.WHITE;
        int textoInactivo = Color.parseColor("#AAAAAA");

        updateTabButton(btnTabStats, tabIndex == 0, colorActivo, colorInactivo, textoActivo, textoInactivo);
        updateTabButton(btnTabSkills, tabIndex == 1, colorActivo, colorInactivo, textoActivo, textoInactivo);
        updateTabButton(btnTabPassives, tabIndex == 2, colorActivo, colorInactivo, textoActivo, textoInactivo);
    }

    private void updateTabButton(Button btn, boolean isActive, int colActive, int colInactive, int txtActive, int txtInactive) {
        btn.setBackgroundTintList(ColorStateList.valueOf(isActive ? colActive : colInactive));
        btn.setTextColor(isActive ? txtActive : txtInactive);
    }

    private void setupClickListeners() {
        setupStatListeners(holderAutoArea, v -> {
            subirAutoArea(v);
        });
        setupStatListeners(holderDobleGolpe, v -> {
            subirDobleGolpe(v);
        });
        setupStatListeners(holderReduccionCd, v -> {
            subirReduccionCd(v);
        });
        setupStatListeners(holderReduccionMana, v -> {
            subirReduccionMana(v);
        });

        setupStatListeners(holderAtaque, v -> {
            sumarAtaque(v);
        });
        setupStatListeners(holderDefensa, v -> {
            sumarDefensa(v);
        });
        setupStatListeners(holderVelocidad, v -> {
            sumarVelocidad(v);
        });

        setupStatListeners(holderBolaFuego, v -> {
            sumarBolaFuego(v);
        });
        setupStatListeners(holderVeneno, v -> {
            sumarVeneno(v);
        });
        setupStatListeners(holderCritico, v -> {
            sumarCritico(v);
        });
        setupStatListeners(holderCuracion, v -> {
            sumarCuracion(v);
        });

        btnBack.setOnClickListener(v -> {
            SoundManager.play("clickm");
            saveChanges();
            finish();
        });
    }

    private void setupStatListeners(StatViewHolder h, IntConsumer action) {
        h.btnPlus1.setOnClickListener(v -> {
            SoundManager.play("click");
            action.accept(1);
        });
        h.btnPlus5.setOnClickListener(v -> {
            SoundManager.play("click");
            action.accept(5);
        });
        h.btnMax.setOnClickListener(v -> {
            SoundManager.play("click");
            action.accept(-2);
        });
        h.btnReset.setOnClickListener(v -> {
            SoundManager.play("click");
            action.accept(-1);
        });
    }

    private int sumarStat(int suma, int nivelActual, IntUnaryOperator devolverOro, IntBinaryOperator costeTotal, IntBinaryOperator calcMax, IntConsumer setNivel) {
        int maxPermitido = Math.min(MAX_LEVEL, nivelJugador);

        if (suma == -1) { // RESET
            oroJugador += devolverOro.applyAsInt(nivelActual);
            nivelActual = 1;
        } else {
            int nivelesDisponibles = maxPermitido - nivelActual;
            if (nivelesDisponibles <= 0) return nivelActual;

            int nivelesASumar;
            if (suma == -2) { // MAX
                nivelesASumar = Math.min(calcMax.applyAsInt(nivelActual, oroJugador), nivelesDisponibles);
            } else { // +1 o +5
                nivelesASumar = Math.min(suma, nivelesDisponibles);
            }

            if (nivelesASumar <= 0) return nivelActual;

            int aPagar = costeTotal.applyAsInt(nivelActual, nivelesASumar);
            if (oroJugador < aPagar) return nivelActual;

            oroJugador -= aPagar;
            nivelActual += nivelesASumar;
        }

        setNivel.accept(nivelActual);
        return nivelActual;
    }

    private void sumarAtaque(int suma) { ataqueNivelFinal = sumarStat(suma, ataqueNivelFinal, ataqueNivelDao::devolverOro, ataqueNivelDao::getCosteTotalParaNiveles, (nivel, oro) -> ataqueNivelDao.calculateMaxLevels(nivel, oro, nivelJugador), v -> ataqueNivelFinal = v); refreshUI(); }
    private void sumarDefensa(int suma) { defensaNivelFinal = sumarStat(suma, defensaNivelFinal, defensaNivelDao::devolverOro, defensaNivelDao::getCosteTotalParaNiveles, (nivel, oro) -> defensaNivelDao.calculateMaxLevels(nivel, oro, nivelJugador), v -> defensaNivelFinal = v); refreshUI(); }
    private void sumarVelocidad(int suma) { velocidadAtaqueNivelFinal = sumarStat(suma, velocidadAtaqueNivelFinal, velocidadNivelDao::devolverOro, velocidadNivelDao::getCosteTotalParaNiveles, (nivel, oro) -> velocidadNivelDao.calculateMaxLevels(nivel, oro, nivelJugador), v -> velocidadAtaqueNivelFinal = v); refreshUI(); }

    private void sumarBolaFuego(int suma) { bolaFuegoNivelFinal = sumarStat(suma, bolaFuegoNivelFinal, bolaFuegoNivelDao::devolverOro, bolaFuegoNivelDao::getCosteTotalParaNiveles, (nivel, oro) -> bolaFuegoNivelDao.calculateMaxLevels(nivel, oro, nivelJugador), v -> bolaFuegoNivelFinal = v); refreshUI(); }
    private void sumarVeneno(int suma) { venenoNivelFinal = sumarStat(suma, venenoNivelFinal, venenoNivelDao::devolverOro, venenoNivelDao::getCosteTotalParaNiveles, (nivel, oro) -> venenoNivelDao.calculateMaxLevels(nivel, oro, nivelJugador), v -> venenoNivelFinal = v); refreshUI(); }
    private void sumarCritico(int suma) { criticoNivelFinal = sumarStat(suma, criticoNivelFinal, criticoNivelDao::devolverOro, criticoNivelDao::getCosteTotalParaNiveles, (nivel, oro) -> criticoNivelDao.calculateMaxLevels(nivel, oro, nivelJugador), v -> criticoNivelFinal = v); refreshUI(); }
    private void sumarCuracion(int suma) { curacionNivelFinal = sumarStat(suma, curacionNivelFinal, curacionNivelDao::devolverOro, curacionNivelDao::getCosteTotalParaNiveles, (nivel, oro) -> curacionNivelDao.calculateMaxLevels(nivel, oro, nivelJugador), v -> curacionNivelFinal = v); refreshUI(); }

    private void subirAutoArea(int suma) { autoAreaNivel = modificarPasiva(suma, autoAreaNivel); refreshUI(); }
    private void subirDobleGolpe(int suma) { dobleGolpeNivel = modificarPasiva(suma, dobleGolpeNivel); refreshUI(); }
    private void subirReduccionCd(int suma) { reduccionCdNivel = modificarPasiva(suma, reduccionCdNivel); refreshUI(); }
    private void subirReduccionMana(int suma) { reduccionManaNivel = modificarPasiva(suma, reduccionManaNivel); refreshUI(); }

    private int costePasiva(int nivel) {
        int coste = pasivaAutoAreaDao.getCosteSiguienteNivel(nivel);

        return coste;
    }

    private int devolverOroPasiva(int nivelActual) {
        int total = 0;
        //for (int i = 1; i <= nivelActual; i++) { total += pasivaAutoAreaDao.getCosteSiguienteNivel(nivelActual); }
        total = pasivaAutoAreaDao.devolverOro(nivelActual);
        return total;
    }

    private int modificarPasiva(int suma, int nivelActual) {
        if (suma == -1) { // RESET
            oroJugador += devolverOroPasiva(nivelActual);
            return 0;
        }
        if (nivelActual >= PASIVA_MAX_LEVEL) return nivelActual;

        int nivelesASumar = (suma == -2) ? PASIVA_MAX_LEVEL - nivelActual : suma;

        for (int i = 0; i < nivelesASumar; i++) {
            int coste = costePasiva(nivelActual+1);
            if (oroJugador < coste) break;
            oroJugador -= coste;
            nivelActual++;
        }
        return nivelActual;
    }

    private void guardarPasiva(int nivelInicial, int nivelFinal, String columna) {
        jugadorPasivasDao.subirNivelPasiva(jugadorId, columna, nivelFinal);
    }

    private void refreshUI() {
        recalcularMaximos();
        updateAllUI();
    }

    // ==========================================
    // HELPER PARA COLOREAR EL TEXTO
    // ==========================================
    private CharSequence getTextoMejoraEstilizado(int nivel, int valor) {
        // "Nv." (Gris) + Nivel (Blanco negrita) + (Valor) (Dorado)
        String html = "<font color='#B0BEC5'>Nv.</font> " +
                "<b><font color='#FFFFFF'>" + nivel + "</font></b> " +
                " <font color='#FFB74D'>(" + valor + ")</font>";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY);
        } else {
            return Html.fromHtml(html);
        }
    }

    private void updateAllUI() {
        txtOroActual.setText(getString(R.string.activity_shop_oro, oroJugador));

        // --- Header con colores (NV Dorado, Número Blanco) ---
        String htmlHeader = "<font color='#FFB74D'>NV</font> <font color='#FFFFFF'>" + nivelJugador + "</font>";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            txtNivelActual.setText(Html.fromHtml(htmlHeader, Html.FROM_HTML_MODE_LEGACY));
        } else {
            txtNivelActual.setText(Html.fromHtml(htmlHeader));
        }

        updatePassiveHolder(holderAutoArea, autoAreaNivel, PASIVA_MAX_LEVEL, autoAreaNivel * 20, costePasiva(autoAreaNivel + 1), R.string.passive_auto_area_desc);
        updatePassiveHolder(holderDobleGolpe, dobleGolpeNivel, PASIVA_MAX_LEVEL, dobleGolpeNivel * 20, costePasiva(dobleGolpeNivel + 1), R.string.passive_double_hit_desc);
        updatePassiveHolder(holderReduccionCd, reduccionCdNivel, PASIVA_MAX_LEVEL, reduccionCdNivel, costePasiva(reduccionCdNivel + 1), R.string.passive_cd_reduction_desc);
        updatePassiveHolder(holderReduccionMana, reduccionManaNivel, PASIVA_MAX_LEVEL, reduccionManaNivel * 10, costePasiva(reduccionManaNivel + 1), R.string.passive_mana_reduction_desc);

        updateHolder(holderAtaque, ataqueNivelFinal, ataqueNivelDao.getAtaquePorNivel(ataqueNivelFinal), ataqueNivelDao::getCosteTotalParaNiveles, nivelesMaxMejoraAtaque, true, "ataque");
        updateHolder(holderDefensa, defensaNivelFinal, defensaNivelDao.getDefensaPorNivel(defensaNivelFinal), defensaNivelDao::getCosteTotalParaNiveles, nivelesMaxMejoraDefensa, true, "defensa");
        updateHolder(holderVelocidad, velocidadAtaqueNivelFinal, velocidadNivelDao.getVelocidadPorNivel(velocidadAtaqueNivelFinal), velocidadNivelDao::getCosteTotalParaNiveles, nivelesMaxMejoraVelocidad, true, "velocidad");

        boolean hasFuego = jugadorHabilidadDao.tieneHabilidad(jugadorId, 1);
        boolean hasVeneno = jugadorHabilidadDao.tieneHabilidad(jugadorId, 2);
        boolean hasCritico = jugadorHabilidadDao.tieneHabilidad(jugadorId, 3);
        boolean hasCuracion = jugadorHabilidadDao.tieneHabilidad(jugadorId, 4);

        updateHolder(holderBolaFuego, bolaFuegoNivelFinal, bolaFuegoNivelDao.getValorPorNivel(bolaFuegoNivelFinal), bolaFuegoNivelDao::getCosteTotalParaNiveles, nivelesMaxMejoraBolaFuego, hasFuego, "bolaFuego");
        updateHolder(holderVeneno, venenoNivelFinal, venenoNivelDao.getValorPorNivel(venenoNivelFinal), venenoNivelDao::getCosteTotalParaNiveles, nivelesMaxMejoraVeneno, hasVeneno, "veneno");
        updateHolder(holderCritico, criticoNivelFinal, criticoNivelDao.getValorPorNivel(criticoNivelFinal), criticoNivelDao::getCosteTotalParaNiveles, nivelesMaxMejoraCritico, hasCritico, "critico");
        updateHolder(holderCuracion, curacionNivelFinal, curacionNivelDao.getValorPorNivel(curacionNivelFinal), curacionNivelDao::getCosteTotalParaNiveles, nivelesMaxMejoraCuracion, hasCuracion, "curacion");
    }

    private void updateHolder(
            StatViewHolder h,
            int nivel,
            int valor,
            IntBinaryOperator costeFn,
            int maxNiveles,
            boolean enabled,
            String tipo
    ) {
        // ===============================
        // ICONO + DESCRIPCIÓN
        // ===============================
        switch (tipo){
            case "ataque":
                setIcon(h.imgIcon,"espada");
                h.txtDescripcion.setText(getString(R.string.stat_ataque_desc, valor));
                break;
            case "defensa":
                setIcon(h.imgIcon,"escudo");
                h.txtDescripcion.setText(getString(R.string.stat_defensa_desc, valor));
                break;
            case "velocidad":
                setIcon(h.imgIcon,"velocidad");
                h.txtDescripcion.setText(getString(R.string.stat_velocidad_desc, valor));
                break;
            case "bolaFuego":
                setIcon(h.imgIcon,"fireball");
                h.txtDescripcion.setText(getString(R.string.skill_bola_fuego_desc, valor));
                break;
            case "veneno":
                setIcon(h.imgIcon,"poison");
                h.txtDescripcion.setText(getString(R.string.skill_veneno_desc, valor));
                break;
            case "critico":
                setIcon(h.imgIcon,"crit");
                h.txtDescripcion.setText(getString(R.string.skill_critico_desc, valor));
                break;
            case "curacion":
                setIcon(h.imgIcon,"heal");
                h.txtDescripcion.setText(getString(R.string.skill_curacion_desc, valor));
                break;
        }

        // ===============================
        // CÁLCULOS BASE
        // ===============================
        int maxNivelPermitido = Math.min(MAX_LEVEL, nivelJugador);
        int nivelesDisponibles = Math.max(0, maxNivelPermitido - nivel);

        boolean puedeMejorar = enabled && nivelesDisponibles > 0;

        // ===============================
        // COSTES (SE CALCULAN SIEMPRE)
        // ===============================
        int coste1 = puedeMejorar ? costeFn.applyAsInt(nivel, 1) : -1;
        int coste5 = (puedeMejorar && nivelesDisponibles >= 5)
                ? costeFn.applyAsInt(nivel, 5)
                : -1;
        int costeMax =
                (puedeMejorar && maxNiveles > 0)
                        ? costeFn.applyAsInt(nivel, maxNiveles)
                        : -1;

        boolean tieneOro1 = coste1 >= 0 && oroJugador >= coste1;
        boolean tieneOro5 = coste5 >= 0 && oroJugador >= coste5;
        boolean tieneOroMax = costeMax > 0 && oroJugador >= costeMax;

        // ===============================
        // BOTONES (HABILITACIÓN REAL)
        // ===============================
        h.btnPlus1.setEnabled(puedeMejorar && tieneOro1);
        h.btnPlus5.setEnabled(puedeMejorar && nivelesDisponibles >= 5 && tieneOro5);
        h.btnMax.setEnabled(puedeMejorar && maxNiveles > 0 && tieneOroMax);

        h.btnPlus1.setAlpha(h.btnPlus1.isEnabled() ? 1f : 0.4f);
        h.btnPlus5.setAlpha(h.btnPlus5.isEnabled() ? 1f : 0.4f);
        h.btnMax.setAlpha(h.btnMax.isEnabled() ? 1f : 0.4f);

        // ===============================
        // TEXTOS DE COSTE (SIEMPRE VISIBLES)
        // ===============================
        if (!puedeMejorar) {
            h.txtCoste1.setText("-");
            h.txtCoste5.setText("-");
            h.txtCosteMax.setText("-");
            h.txtCosteMax.setTextColor(Color.parseColor("#AAAAAA"));
        } else {
            // +1
            h.txtCoste1.setText("$ " + coste1);
            h.txtCoste1.setTextColor(
                    tieneOro1 ? Color.parseColor("#F4C16D") : Color.parseColor("#FF7043")
            );

            // +5
            if (nivelesDisponibles >= 5) {
                h.txtCoste5.setText("$ " + coste5);
                h.txtCoste5.setTextColor(
                        tieneOro5 ? Color.parseColor("#F4C16D") : Color.parseColor("#FF7043")
                );
            } else {
                h.txtCoste5.setText("-");
            }

            if (!puedeMejorar || maxNiveles <= 0 || costeMax <= 0) {
                h.txtCosteMax.setText("-");
                h.txtCosteMax.setTextColor(Color.parseColor("#AAAAAA"));
            } else {
                h.txtCosteMax.setText("$ " + costeMax);
                h.txtCosteMax.setTextColor(
                        tieneOroMax
                                ? Color.parseColor("#121212")
                                : Color.parseColor("#FF7043")
                );
            }
        }

        // ===============================
        // TEXTO NIVEL + PROGRESS
        // ===============================
        h.txtValorNivel.setText(getTextoMejoraEstilizado(nivel, valor));
        h.progressBar.setProgress(nivel);

        // ===============================
        // RESET
        // ===============================
        h.btnReset.setEnabled(nivel > 1);
        h.btnReset.setAlpha(nivel > 1 ? 1f : 0.5f);
    }


    private void saveChanges() {
        jugadorDao.setOro(jugadorId, oroJugador);
        jugadorStatNivelDao.actualizarNivelesJugador(jugadorId, ataqueNivelFinal, defensaNivelFinal, velocidadAtaqueNivelFinal);
        jugadorHabilidadDao.actualizarHabilidadesJugador(jugadorId, bolaFuegoNivelFinal, venenoNivelFinal, criticoNivelFinal, curacionNivelFinal);

        guardarPasiva(autoAreaNivelInicial, autoAreaNivel, COLUMN_AUTO_AREA);
        guardarPasiva(dobleGolpeNivelInicial, dobleGolpeNivel, COLUMN_DOBLE_GOLPE);
        guardarPasiva(reduccionCdNivelInicial, reduccionCdNivel, COLUMN_REDUCCION_CD);
        guardarPasiva(reduccionManaNivelInicial, reduccionManaNivel, COLUMN_REDUCCION_MANA);
    }

    private static class StatViewHolder {
        View viewRoot;
        TextView txtNombre, txtValorNivel, txtCoste1, txtCoste5, txtCosteMax, txtDescripcion, txtRestriccion;
        View btnPlus1, btnPlus5, btnMax, btnReset;
        ImageView imgIcon;
        android.widget.ProgressBar progressBar;

        StatViewHolder(View root, String nombre, int iconRes) {
            this.viewRoot = root;
            txtNombre = root.findViewById(R.id.txtNombreStat);
            txtValorNivel = root.findViewById(R.id.txtValorNivel);
            txtCoste1 = root.findViewById(R.id.txtCoste1);
            txtCoste5 = root.findViewById(R.id.txtCoste5);
            txtCosteMax = root.findViewById(R.id.txtCosteMax);
            btnPlus1 = root.findViewById(R.id.btnPlus1);
            btnPlus5 = root.findViewById(R.id.btnPlus5);
            btnMax = root.findViewById(R.id.btnMax);
            btnReset = root.findViewById(R.id.btnReset);
            imgIcon = root.findViewById(R.id.imgIconoStat);
            progressBar = root.findViewById(R.id.progressBarNivel);
            txtDescripcion = root.findViewById(R.id.txtDescripcion);
            txtRestriccion = root.findViewById(R.id.txtRestriccion);

            txtNombre.setText(nombre);
            imgIcon.setImageResource(iconRes);
            progressBar.setMax(MAX_LEVEL);
            progressBar.setSaveEnabled(false);
        }
    }

    private void setIcon(ImageView imageView, String iconKey) {
        if (iconKey == null) { imageView.setImageResource(R.drawable.ic_placeholder); return; }
        int resId = imageView.getContext().getResources().getIdentifier(iconKey, "drawable", imageView.getContext().getPackageName());
        imageView.setImageResource(resId != 0 ? resId : R.drawable.ic_placeholder);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void updatePassiveHolder(
            StatViewHolder h,
            int nivel,
            int maxNivel,
            int valor,
            int coste,
            int descResId
    ) {
        h.viewRoot.setAlpha(1f);

        // TEXTO PRINCIPAL
        h.txtValorNivel.setText(getTextoMejoraEstilizado(nivel, valor));
        h.txtDescripcion.setText(getString(descResId, valor));

        h.progressBar.setMax(maxNivel);
        h.progressBar.setProgress(nivel);

        boolean isMax = nivel >= maxNivel;
        boolean bloqueadoPorNivelJugador = nivelJugador < (nivel + 1) * 10;
        boolean tieneOro = oroJugador >= coste;

        boolean puedeSubir = !isMax && !bloqueadoPorNivelJugador && tieneOro;

        // =========================
        // BOTÓN +1
        // =========================
        h.btnPlus1.setEnabled(puedeSubir);
        h.btnPlus1.setAlpha(puedeSubir ? 1f : 0.4f);

        // =========================
        // TEXTO DE COSTE
        // =========================
        if (isMax) {
            h.txtCoste1.setText("MAX");
            h.txtCoste1.setTextColor(Color.parseColor("#AAAAAA"));
        }
        else if (bloqueadoPorNivelJugador) {
            h.txtCoste1.setText("-");
            h.txtCoste1.setTextColor(Color.parseColor("#AAAAAA"));
        }
        else {
            h.txtCoste1.setText("$ " + coste);

            // Oro insuficiente / 🟡 Oro suficiente
            h.txtCoste1.setTextColor(
                    tieneOro
                            ? Color.parseColor("#F4C16D")   // dorado
                            : Color.parseColor("#FF7043")   // rojo warning
            );
        }

        // =========================
        // MENSAJE DE RESTRICCIÓN
        // (solo por nivel)
        // =========================
        if (!isMax && bloqueadoPorNivelJugador) {
            h.txtRestriccion.setVisibility(View.VISIBLE);
            h.txtRestriccion.setText(
                    getString(R.string.requiere_nivel_jugador, (nivel+1) * 10)
            );
        } else {
            h.txtRestriccion.setVisibility(View.GONE);
        }

        // =========================
        // BOTONES NO USADOS EN PASIVAS
        // =========================
        h.btnPlus5.setVisibility(View.GONE);
        h.txtCoste5.setVisibility(View.GONE);
        h.btnMax.setVisibility(View.GONE);
        h.txtCosteMax.setVisibility(View.GONE);

        // =========================
        // RESET
        // =========================
        h.btnReset.setEnabled(nivel > 0);
        h.btnReset.setAlpha(nivel > 0 ? 1f : 0.4f);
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