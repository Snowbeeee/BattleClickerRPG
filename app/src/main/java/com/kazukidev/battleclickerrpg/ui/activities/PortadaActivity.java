package com.kazukidev.battleclickerrpg.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.MusicManager;
import com.kazukidev.battleclickerrpg.data.AjustesManager;
import com.kazukidev.battleclickerrpg.audio.SoundManager;

public class PortadaActivity extends BaseActivity {

    // Variable para detectar si cambiamos el idioma
    private String idiomaOriginal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1. Aplicar idioma
        AjustesManager.aplicarIdioma(this);
        super.onCreate(savedInstanceState);

        // 2. Guardar el idioma con el que nació la pantalla
        idiomaOriginal = AjustesManager.getIdioma(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_portada);
        hideSystemUI();

        // Referencias
        Button buttonJugar = findViewById(R.id.buttonJugar);
        Button buttonAjustes = findViewById(R.id.buttonAjustes);

        // Acción del botón Jugar
        buttonJugar.setOnClickListener(v -> {
            bloquearInteraccion();

            SoundManager.play("jugar");
            Intent intent = new Intent(PortadaActivity.this, ElegirPartidaActivity.class);
            startActivity(intent);
        });

        // Acción del botón Ajustes
        buttonAjustes.setOnClickListener(v -> {
            bloquearInteraccion();

            SoundManager.play("clickm"); // Opcional
            Intent intent = new Intent(PortadaActivity.this, AjustesActivity.class);

            // AVISAMOS A AJUSTES QUE VENIMOS DE LA PORTADA
            intent.putExtra("DESDE_PORTADA", true);

            startActivity(intent);
        });
    }

    // Esto inyecta el idioma ANTES de que se cree la pantalla
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(AjustesManager.aplicarIdioma(newBase));
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUI();
        // 3. DETECTAR CAMBIO DE IDIOMA AL VOLVER
        String idiomaActual = AjustesManager.getIdioma(this);
        if (!idiomaActual.equals(idiomaOriginal)) {
            recreate(); // Reiniciamos la portada para que se traduzca
            return;
        }

        MusicManager.aplicarVolumen(this);
        MusicManager.play(this, R.raw.musica_inicio);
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