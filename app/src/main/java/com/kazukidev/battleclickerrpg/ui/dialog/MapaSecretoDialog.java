package com.kazukidev.battleclickerrpg.ui.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.ui.activities.BaseActivity;

import java.util.Locale;

public class MapaSecretoDialog extends Dialog {

    private final int jugadorId;

    private ImageView imgMapa;
    private ImageView imgGracias; // Referencia a la nueva imagen
    private Button btnVolver;

    public MapaSecretoDialog(@NonNull Context context, int jugadorId) {
        super(context, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.jugadorId = jugadorId;

        Window window = getWindow();
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_mapa_secreto);
        setCancelable(true);

        Window window = getWindow();
        if (window != null) {
            BaseActivity.hideSystemUI(window);
        }

        imgMapa = findViewById(R.id.imgMapaSecreto);
        imgGracias = findViewById(R.id.imgGracias);
        btnVolver = findViewById(R.id.btnVolver);

        btnVolver.setOnClickListener(v -> {
            try {
                SoundManager.play("clickm");
            } catch (Exception ignored) {}
            dismiss();
        });

        findViewById(R.id.btnVerStats).setOnClickListener(v -> {
            AppCompatActivity activity = obtenerActivity();

            if (activity != null) {
                StatsFinalDialogFragment
                        .newInstance(jugadorId)
                        .show(activity.getSupportFragmentManager(), "stats_final");
            }
        });

        aplicarLayoutSegunOrientacion();
    }

    @Override
    public void show() {
        super.show();
        aplicarLayoutSegunOrientacion();
    }

    // ======================
    // LOGICA VISUAL Y ORIENTACIÓN
    // ======================
    private void aplicarLayoutSegunOrientacion() {
        Configuration config = getContext().getResources().getConfiguration();
        int orientation = config.orientation;

        actualizarImagenFondo(orientation);
        actualizarImagenGracias(orientation);
        ajustarAlturaBoton();
    }

    private void ajustarAlturaBoton() {
        if (btnVolver == null) return;
        int nuevaAltura = getContext().getResources().getDimensionPixelSize(R.dimen.altura_boton);
        ViewGroup.LayoutParams params = btnVolver.getLayoutParams();
        params.height = nuevaAltura;
        btnVolver.setLayoutParams(params);
    }

    private void actualizarImagenFondo(int orientation) {
        if (imgMapa == null) return;
        imgMapa.setImageResource(
                orientation == Configuration.ORIENTATION_LANDSCAPE
                        ? R.drawable.final_horizontal
                        : R.drawable.final_vertical
        );
    }

// ======================
    // MÉTODOS DE IMAGEN E IDIOMA
    // ======================

    private void actualizarImagenGracias(int orientation) {
        if (imgGracias == null) return;

        // CORRECCIÓN: Usamos el idioma del juego (Contexto), no el del móvil
        String idioma = obtenerIdiomaJuego();

        // 2. Definir prefijo según orientación
        // Vertical: "gracias_" | Horizontal: "gracias_land_"
        String prefijo = (orientation == Configuration.ORIENTATION_LANDSCAPE)
                ? "gracias_land_"
                : "gracias_";

        // 3. Construir nombre del recurso: ej. "gracias_land_en"
        String nombreRecurso = prefijo + idioma;
        String nombreDefault = prefijo + "en"; // Fallback a inglés

        Context context = getContext();

        // 4. Buscar ID
        int resId = context.getResources().getIdentifier(
                nombreRecurso,
                "drawable",
                context.getPackageName()
        );

        // 5. Si no existe, usar default
        if (resId == 0) {
            resId = context.getResources().getIdentifier(
                    nombreDefault,
                    "drawable",
                    context.getPackageName()
            );
        }

        // 6. Asignar
        if (resId != 0) {
            imgGracias.setImageResource(resId);
        }
    }


    private String obtenerIdiomaJuego() {
        Configuration config = getContext().getResources().getConfiguration();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // Para Android 7.0+
            return config.getLocales().get(0).getLanguage().toLowerCase();
        } else {
            // Para versiones antiguas
            return config.locale.getLanguage().toLowerCase();
        }
    }

    // ======================
    // HELPER PARA OBTENER ACTIVITY
    // ======================
    private AppCompatActivity obtenerActivity() {
        // 1. Intentar con getOwnerActivity (porque hiciste setOwnerActivity en la Activity)
        if (getOwnerActivity() instanceof AppCompatActivity) {
            return (AppCompatActivity) getOwnerActivity();
        }

        // 2. Intentar desempaquetar el Contexto (porque el ThemeWrapper lo oculta)
        Context context = getContext();
        while (context instanceof android.content.ContextWrapper) {
            if (context instanceof AppCompatActivity) {
                return (AppCompatActivity) context;
            }
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }

        return null;
    }
}