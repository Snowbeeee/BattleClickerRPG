package com.kazukidev.battleclickerrpg.ui.activities;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.MusicManager;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.data.AjustesManager;

public class AjustesActivity extends BaseActivity {

    private SeekBar seekMusica, seekEfectos;
    private Spinner spinnerIdioma;

    private final String[] nombresIdiomas = {
            "English", "Español", "Français", "Deutsch", "Italiano", "Português", "日本語"
    };

    private final String[] codigosIdiomas = {
            "en", "es", "fr", "de", "it", "pt", "ja"
    };

    private boolean isUserInteracting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AjustesManager.aplicarIdioma(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajustes);
        hideSystemUI();

        // Referencias principales
        seekMusica = findViewById(R.id.seekMusica);
        seekEfectos = findViewById(R.id.seekEfectos);
        spinnerIdioma = findViewById(R.id.spinnerIdioma);

        // REFERENCIAS BOTONES
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        Button btnVolver = findViewById(R.id.btnVolver);

        // Referencias a las fotos de créditos
        ImageView imgAle = findViewById(R.id.imgAle);
        ImageView imgJuanmi = findViewById(R.id.imgJuanmi);
        ImageView imgEdu = findViewById(R.id.imgEdu);

        // ================================================================
        //  LÓGICA: OCULTAR "CERRAR SESIÓN" SI VENIMOS DE LA PORTADA
        // ================================================================
        boolean vieneDePortada = getIntent().getBooleanExtra("DESDE_PORTADA", false);

        if (vieneDePortada) {
            // Si venimos de la portada, ocultamos el botón porque ya estamos "fuera"
            btnCerrarSesion.setVisibility(View.GONE);
        } else {
            // Si venimos del juego, lo mostramos y le damos funcionalidad
            btnCerrarSesion.setVisibility(View.VISIBLE);

            btnCerrarSesion.setOnClickListener(v -> {
                bloquearInteraccion();

                SoundManager.play("clickm");
                Intent intent = new Intent(AjustesActivity.this, PortadaActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
        // ================================================================

        // Configuración inicial de audio
        seekMusica.setProgress(AjustesManager.getMusica(this));
        seekEfectos.setProgress(AjustesManager.getEfectos(this));

        // Configuración Spinner Idioma
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, nombresIdiomas) {
            @NonNull @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                ((TextView) view.findViewById(android.R.id.text1)).setTextColor(Color.WHITE);
                return view;
            }
            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                ((TextView) view.findViewById(android.R.id.text1)).setTextColor(Color.WHITE);
                view.setBackgroundColor(Color.parseColor("#2C2C2C"));
                return view;
            }
        };
        spinnerIdioma.setAdapter(adapter);

        String idiomaActual = AjustesManager.getIdioma(this);
        for (int i = 0; i < codigosIdiomas.length; i++) {
            if (codigosIdiomas[i].equals(idiomaActual)) {
                spinnerIdioma.setSelection(i);
                break;
            }
        }

        // LISTENERS

        // Botón VOLVER (abajo del todo) -> Solo cierra la actividad para volver a donde estabas
        btnVolver.setOnClickListener(v -> {
            SoundManager.play("clickm");
            finish();
        });

        // Listeners fotos créditos
        if(imgAle != null) imgAle.setOnClickListener(v -> mostrarFotoGrande(R.drawable.creditos_ale, "Alejandro Estébanez Moreno"));
        if(imgJuanmi != null) imgJuanmi.setOnClickListener(v -> mostrarFotoGrande(R.drawable.creditos_juanmi, "Juan Miguel Sarria Orozco"));
        if(imgEdu != null) imgEdu.setOnClickListener(v -> mostrarFotoGrande(R.drawable.creditos_edu, "Eduardo García Rivas"));

        // Audio Listeners
        seekMusica.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                AjustesManager.guardarMusica(AjustesActivity.this, progress);
                MusicManager.aplicarVolumen(AjustesActivity.this);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekEfectos.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) { AjustesManager.guardarEfectos(AjustesActivity.this, progress); }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Idioma Listener
        spinnerIdioma.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isUserInteracting) {
                    String nuevoCodigo = codigosIdiomas[position];
                    if (!nuevoCodigo.equals(AjustesManager.getIdioma(AjustesActivity.this))) {
                        AjustesManager.guardarIdioma(AjustesActivity.this, nuevoCodigo);
                        recreate();
                        getWindow().getDecorView().post(() -> hideSystemUI());
                    }
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void mostrarFotoGrande(int resourceId, String nombre) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_foto_grande);
        Window window = dialog.getWindow();
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
        hideSystemUI(dialog.getWindow());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageView imgGrande = dialog.findViewById(R.id.imgFotoGrande);
        imgGrande.setImageResource(resourceId);

        TextView txtNombre = dialog.findViewById(R.id.txtNombreCreador);
        if (txtNombre != null) {
            txtNombre.setText(nombre);
        }

        ImageButton btnCerrar = dialog.findViewById(R.id.btnCerrarPopup);
        btnCerrar.setOnClickListener(v -> dialog.dismiss());



        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        isUserInteracting = true;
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

    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUI();
        }
    }

}