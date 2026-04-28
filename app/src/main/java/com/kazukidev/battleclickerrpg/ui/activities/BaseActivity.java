package com.kazukidev.battleclickerrpg.ui.activities;

import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kazukidev.battleclickerrpg.core.manager.GameExtras;
import com.kazukidev.battleclickerrpg.data.dao.JugadorDao;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;

public abstract class BaseActivity extends AppCompatActivity {

    protected long sessionStartTime = 0;
    protected int jugadorId = -1;


    @Override
    protected void onResume() {
        super.onResume();
        sessionStartTime = System.currentTimeMillis();
        desbloquearInteraccion();
        hideSystemUI(getWindow());

        // CAPTURAMOS EL JUGADOR ACTIVO
        if (getIntent() != null && getIntent().hasExtra(GameExtras.EXTRA_JUGADOR_ID)) {
            jugadorId = getIntent().getIntExtra(GameExtras.EXTRA_JUGADOR_ID, -1);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (sessionStartTime == 0 || jugadorId == -1) return;

        long sessionTime = System.currentTimeMillis() - sessionStartTime;
        sessionStartTime = 0;

        if (sessionTime > 1000) {
            GameDatabase db = new GameDatabase(this);
            JugadorDao dao = new JugadorDao(db.getWritableDatabase());

            dao.sumarTiempoJugado(jugadorId, sessionTime);

            //===================================================================
            //=============== TIEMPO TOTAL JUGADO ===============================
            // QUITAR DESPUES
            long total = dao.getTiempoJugado(jugadorId);
            Log.d("TIEMPO_TOTAL", "Tiempo jugado total (ms): " + total);
            //===================================================================

            db.close();
        }
    }



    protected void bloquearInteraccion() {
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        );
    }

    protected void desbloquearInteraccion() {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    public static void hideSystemUI(Window window) {
        if (window == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(
                        WindowInsets.Type.statusBars()
                                | WindowInsets.Type.navigationBars()
                );
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            View decorView = window.getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }
    }

    protected void applySystemBarInsets(View target) {
        if (target == null) return;

        ViewCompat.setOnApplyWindowInsetsListener(target, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    bars.bottom
            );
            return insets;
        });
    }

    protected void enableEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            hideSystemUI(getWindow());
        }
    }

}