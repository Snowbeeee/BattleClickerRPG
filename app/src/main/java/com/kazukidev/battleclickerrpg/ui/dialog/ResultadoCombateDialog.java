package com.kazukidev.battleclickerrpg.ui.dialog;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.DTO.EquipmentRewardDTO;
import com.kazukidev.battleclickerrpg.DTO.ItemRewardDTO;
import com.kazukidev.battleclickerrpg.DTO.RewardResult;
import com.kazukidev.battleclickerrpg.audio.SoundManager;

public class ResultadoCombateDialog extends DialogFragment {
    private View btnContinuar;
    // ======================
    // CALLBACK
    // ======================
    public interface OnContinuarListener {
        void onContinuar();
    }

    private OnContinuarListener listener;

    public void setOnContinuarListener(OnContinuarListener listener) {
        this.listener = listener;
    }

    // ======================
    // REWARDS
    // ======================
    private RewardResult rewards;

    public void setRewards(RewardResult rewards) {
        this.rewards = rewards;
    }

    // ======================
    // FACTORY
    // ======================
    public static ResultadoCombateDialog newInstance(boolean victoria) {
        Bundle args = new Bundle();
        args.putBoolean("victoria", victoria);

        ResultadoCombateDialog dialog = new ResultadoCombateDialog();
        dialog.setArguments(args);
        return dialog;
    }

    // ======================
    // LIFECYCLE
    // ======================
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NO_TITLE, R.style.DialogOverlay);
        setCancelable(false);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.popup_resultado, container, false);

        boolean victoria = getArguments().getBoolean("victoria");

        TextView titulo = v.findViewById(R.id.txtTitulo);
        TextView mensaje = v.findViewById(R.id.txtMensaje);
        LinearLayout containerRewards = v.findViewById(R.id.containerRewards);

        // ======================
        // CABECERA (Usando strings.xml)
        // ======================
        if (victoria) {
            SoundManager.play("victoria");
            titulo.setText(getString(R.string.popup_titulo_victoria));
            titulo.setTextColor(requireContext().getColor(R.color.victory_green));
        } else {
            SoundManager.play("derrota");
            titulo.setText(getString(R.string.popup_titulo_derrota));
            titulo.setTextColor(requireContext().getColor(R.color.defeat_red));
        }

        // ======================
        // EXP + ORO (Usando strings.xml con formato)
        // ======================
        if (victoria && rewards != null) {
            // Usamos el string con placeholders: "+%1$d EXP +%2$d Oro"
            String textoRecompensa = getString(R.string.popup_mensaje_recompensas, rewards.exp, rewards.oro);
            mensaje.setText(textoRecompensa);
        } else {
            mensaje.setText(getString(R.string.popup_mensaje_derrota));
            containerRewards.setVisibility(View.GONE);
        }

        // ======================
        // RECOMPENSAS
        // ======================
        if (victoria && rewards != null) {

            LayoutInflater rowInflater = LayoutInflater.from(getContext());

            // ITEMS
            for (ItemRewardDTO item : rewards.items) {

                View row = rowInflater.inflate(
                        R.layout.item_reward_row,
                        containerRewards,
                        false
                );

                ImageView icon = row.findViewById(R.id.imgIcon);
                TextView nombre = row.findViewById(R.id.txtNombre);
                TextView cantidad = row.findViewById(R.id.txtCantidad);

                icon.setImageResource(getDrawableId(item.iconKey));

                // TRADUCCIÓN DINÁMICA DEL ITEM
                // Buscamos "activity_elegir_partida_item_name_X"
                String nombreTraducido = getTraducido(getContext(), "activity_elegir_partida_item_name_", item.id, item.nombre);
                nombre.setText(nombreTraducido);

                cantidad.setText("x" + item.cantidad);

                containerRewards.addView(row);
            }

            // EQUIPMENT
            for (EquipmentRewardDTO eq : rewards.equipment) {

                View row = rowInflater.inflate(
                        R.layout.item_reward_row,
                        containerRewards,
                        false
                );

                ImageView icon = row.findViewById(R.id.imgIcon);
                TextView nombre = row.findViewById(R.id.txtNombre);
                TextView cantidad = row.findViewById(R.id.txtCantidad);

                icon.setImageResource(getDrawableId(eq.iconKey));

                // TRADUCCIÓN DINÁMICA DEL EQUIPAMIENTO
                // Buscamos "activity_elegir_partida_equip_name_X"
                String nombreTraducido = getTraducido(getContext(), "activity_elegir_partida_equip_name_", eq.id, eq.nombre);
                nombre.setText(nombreTraducido);

                // "NUEVO" traducido
                cantidad.setText(getString(R.string.popup_etiqueta_nuevo));

                containerRewards.addView(row);
            }
        }

        // ======================
        // BOTÓN
        // ======================
        btnContinuar = v.findViewById(R.id.btnContinuar);
        btnContinuar.setEnabled(false);
        btnContinuar.setAlpha(0.5f); // feedback visual

        btnContinuar.setOnClickListener(btn -> {
            SoundManager.play("eliminar");
            if (listener != null) listener.onContinuar();
            dismiss();
        });

        btnContinuar.postDelayed(() -> {
            if (!isAdded() || btnContinuar == null) return;

            btnContinuar.setEnabled(true);
            btnContinuar.setAlpha(1f);
        }, 1000);

        return v;
    }

    // ======================
    // HELPER TRADUCCIÓN (Para Items y Equipo)
    // ======================
    private String getTraducido(Context context, String prefix, int id, String defaultName) {
        if (context == null) return defaultName;
        try {
            String key = prefix + id;
            int resId = context.getResources().getIdentifier(key, "string", context.getPackageName());
            if (resId != 0) {
                return context.getString(resId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return defaultName;
    }

    // ======================
    // TAMAÑO / POSICIÓN
    // ======================
    @Override
    public void onStart() {
        super.onStart();
        ajustarTamanoDialog();
        hideSystemUI();
    }

    // ======================
    // ICON HELPER
    // ======================
    private int getDrawableId(String iconKey) {
        int resId = requireContext()
                .getResources()
                .getIdentifier(
                        iconKey,
                        "drawable",
                        requireContext().getPackageName()
                );

        return resId != 0 ? resId : R.drawable.ic_unknown;
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        ajustarTamanoDialog();
        hideSystemUI();
    }

    private void ajustarTamanoDialog() {
        if (getDialog() == null || getDialog().getWindow() == null) return;

        Window window = getDialog().getWindow();
        DisplayMetrics metrics = new DisplayMetrics();
        window.getWindowManager().getDefaultDisplay().getMetrics(metrics);

        int screenWidth = metrics.widthPixels;

        boolean isLandscape =
                getResources().getConfiguration().orientation ==
                        Configuration.ORIENTATION_LANDSCAPE;

        int width;

        if (isLandscape) {
            width = (int) (screenWidth * 0.55f); // landscape más estrecho
        } else {
            width = (int) (screenWidth * 0.9f);  // vertical NO full width
        }

        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
    }

    private void hideSystemUI() {
        if (getDialog() == null || getDialog().getWindow() == null) return;

        Window window = getDialog().getWindow();

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            View decorView = window.getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }
    }
}