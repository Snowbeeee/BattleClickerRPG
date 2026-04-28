package com.kazukidev.battleclickerrpg.ui.activities;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.core.manager.GameExtras;

public class DebugStartActivity extends AppCompatActivity {

    private EditText edtJugadorId;
    private EditText edtFaseId;
    private TextView txtInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_debug_start);

        edtJugadorId = findViewById(R.id.edtJugadorId);
        edtFaseId = findViewById(R.id.edtFaseId);
        txtInfo = findViewById(R.id.txtInfo);
        Button btnStart = findViewById(R.id.btnStartCombat);

        // Texto explicativo (provisional)
        txtInfo.setText(
                "DEBUG START\n\n" +
                        "- jugador_id → tabla jugador\n" +
                        "- fase_id → oleadas + enemigos\n\n" +
                        "Ejemplo:\n" +
                        "Jugador 1 / Fase 1"
        );

        btnStart.setOnClickListener(v -> {
            int jugadorId = Integer.parseInt(edtJugadorId.getText().toString());
            int faseId = Integer.parseInt(edtFaseId.getText().toString());

            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra(GameExtras.EXTRA_JUGADOR_ID, jugadorId);
            intent.putExtra(GameExtras.EXTRA_FASE_ID, faseId);
            startActivity(intent);
        });
    }
}
