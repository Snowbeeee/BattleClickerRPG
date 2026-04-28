package com.kazukidev.battleclickerrpg.ui.dialog;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.DialogFragment;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.data.dao.JugadorDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorHabilidadUsadaDao;
import com.kazukidev.battleclickerrpg.data.dao.JugadorItemUsadoDao;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;
import com.kazukidev.battleclickerrpg.ui.activities.BaseActivity;
import com.kazukidev.battleclickerrpg.ui.adapter.InventoryUtils;
import com.kazukidev.battleclickerrpg.ui.adapter.TimeUtils;
import com.kazukidev.battleclickerrpg.ui.adapter.UsoElemento;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class StatsFinalDialogFragment extends DialogFragment {

    private static final String ARG_JUGADOR_ID = "jugador_id";
    private static final String STATE_ANIMATION_PLAYED = "animation_played";

    private int jugadorId;
    private boolean animationPlayed = false;

    // Variables globales
    private MediaPlayer sfxPlayer;
    private ValueAnimator animatorConteo;

    private TextView txtStatsGenerales;
    private TextView txtStatsBosses;
    private TextView txtStatsObjetos;
    private TextView txtStatsHabilidades;

    // NUEVO: Variable global para el botón compartir
    private View btnCompartir;

    // Listas caché
    private List<UsoElemento> listaObjetosCache;
    private List<UsoElemento> listaHabilidadesCache;

    public static StatsFinalDialogFragment newInstance(int jugadorId) {
        StatsFinalDialogFragment f = new StatsFinalDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_JUGADOR_ID, jugadorId);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NO_TITLE, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);

        if (getArguments() != null) {
            jugadorId = getArguments().getInt(ARG_JUGADOR_ID);
        }
        if (savedInstanceState != null) {
            animationPlayed = savedInstanceState.getBoolean(STATE_ANIMATION_PLAYED, false);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_ANIMATION_PLAYED, animationPlayed);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.dialog_stats_final, container, false);

        txtStatsGenerales = v.findViewById(R.id.txtStatsGenerales);
        txtStatsBosses = v.findViewById(R.id.txtStatsBosses);
        txtStatsObjetos = v.findViewById(R.id.txtStatsObjetos);
        txtStatsHabilidades = v.findViewById(R.id.txtStatsHabilidades);

        // Guardamos la referencia global del botón
        btnCompartir = v.findViewById(R.id.btnCompartir);

        // Botón Volver
        v.findViewById(R.id.btnVolver).setOnClickListener(b -> {
            try {
                SoundManager.play("clickm");
            } catch (Exception ignored) {}
            dismiss();
        });

        // Listener Compartir
        if (btnCompartir != null) {
            btnCompartir.setOnClickListener(b -> {
                try { SoundManager.play("clickm"); } catch (Exception ignored) {}
                compartirEstadisticas();
            });
        }

        cargarEstadisticas();

        return v;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (animatorConteo != null && animatorConteo.isRunning()) {
            animatorConteo.removeAllUpdateListeners();
            animatorConteo.cancel();
        }
        detenerSonido();
    }

    private void cargarEstadisticas() {
        if (getContext() == null) return;

        GameDatabase db = new GameDatabase(requireContext());
        JugadorDao jugadorDao = new JugadorDao(db.getReadableDatabase());
        JugadorItemUsadoDao itemDao = new JugadorItemUsadoDao(db.getReadableDatabase());
        JugadorHabilidadUsadaDao habDao = new JugadorHabilidadUsadaDao(db.getReadableDatabase());

        // 1. DATOS GENERALES
        int finalClicks = jugadorDao.getTotalClicks(jugadorId);
        int finalIntentos = jugadorDao.getTotalIntentos(jugadorId);
        int finalMuertes = jugadorDao.getTotalMuertes(jugadorId);
        long finalTiempo = jugadorDao.getTiempoJugado(jugadorId);

        // 2. DATOS BOSSES
        Long t10 = jugadorDao.getMejorTiempoBoss(jugadorId, 10);
        Long t20 = jugadorDao.getMejorTiempoBoss(jugadorId, 20);
        Long t30 = jugadorDao.getMejorTiempoBoss(jugadorId, 30);
        Long t40 = jugadorDao.getMejorTiempoBoss(jugadorId, 40);
        Long t50 = jugadorDao.getMejorTiempoBoss(jugadorId, 50);

        // 3. DATOS LISTAS
        listaObjetosCache = itemDao.getObjetosUsados(jugadorId);
        listaHabilidadesCache = habDao.getHabilidadesUsadas(jugadorId);

        // 4. LÓGICA DE ANIMACIÓN
        if (!animationPlayed) {
            // CAMBIO: Si empieza la animación, DESACTIVAMOS el botón
            if (btnCompartir != null) {
                btnCompartir.setEnabled(false);
                btnCompartir.setAlpha(0.5f); // Lo ponemos semitransparente
            }

            animarTodo(finalClicks, finalIntentos, finalMuertes, finalTiempo, t10, t20, t30, t40, t50);
            animationPlayed = true;
        } else {
            // CAMBIO: Si ya acabó, ACTIVAMOS el botón
            if (btnCompartir != null) {
                btnCompartir.setEnabled(true);
                btnCompartir.setAlpha(1.0f);
            }

            mostrarTextoGenerales(finalClicks, finalIntentos, finalMuertes, finalTiempo);
            mostrarTextoBosses(t10, t20, t30, t40, t50);
            actualizarListaConProgreso(listaObjetosCache, txtStatsObjetos, "item", 1.0f);
            actualizarListaConProgreso(listaHabilidadesCache, txtStatsHabilidades, "habilidad", 1.0f);
        }

        db.close();
    }

    private void animarTodo(int fClicks, int fIntentos, int fMuertes, long fTiempo,
                            Long t10, Long t20, Long t30, Long t40, Long t50) {

        try {
            sfxPlayer = MediaPlayer.create(requireContext(), R.raw.subir_stats);
            if (sfxPlayer != null) {
                sfxPlayer.setLooping(true);
                sfxPlayer.setVolume(0.5f, 0.5f);
                sfxPlayer.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        animatorConteo = ValueAnimator.ofFloat(0f, 1f);
        animatorConteo.setDuration(2500);
        animatorConteo.setInterpolator(new DecelerateInterpolator(1.5f));

        animatorConteo.addUpdateListener(animation -> {
            if (!isAdded() || txtStatsGenerales == null) return;

            float progress = (float) animation.getAnimatedValue();

            // Actualizar Generales
            int curClicks = (int) (fClicks * progress);
            int curIntentos = (int) (fIntentos * progress);
            int curMuertes = (int) (fMuertes * progress);
            long curTiempo = (long) (fTiempo * progress);
            mostrarTextoGenerales(curClicks, curIntentos, curMuertes, curTiempo);

            // Actualizar Bosses
            Long curT10 = (t10 == null) ? null : (long) (t10 * progress);
            Long curT20 = (t20 == null) ? null : (long) (t20 * progress);
            Long curT30 = (t30 == null) ? null : (long) (t30 * progress);
            Long curT40 = (t40 == null) ? null : (long) (t40 * progress);
            Long curT50 = (t50 == null) ? null : (long) (t50 * progress);
            mostrarTextoBosses(curT10, curT20, curT30, curT40, curT50);

            // Actualizar Listas
            actualizarListaConProgreso(listaObjetosCache, txtStatsObjetos, "item", progress);
            actualizarListaConProgreso(listaHabilidadesCache, txtStatsHabilidades, "habilidad", progress);
        });

        animatorConteo.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                if (!isAdded()) return;

                detenerSonido();
                animarLatidoFinal(txtStatsGenerales);
                animarLatidoFinal(txtStatsBosses);
                animarLatidoFinal(txtStatsObjetos);
                animarLatidoFinal(txtStatsHabilidades);

                // CAMBIO: Al terminar la animación, ACTIVAMOS el botón suavemente
                if (btnCompartir != null) {
                    btnCompartir.setEnabled(true);
                    btnCompartir.animate().alpha(1.0f).setDuration(300).start();
                }
            }
        });

        animatorConteo.start();
    }

    private void detenerSonido() {
        if (sfxPlayer != null) {
            try {
                if (sfxPlayer.isPlaying()) {
                    sfxPlayer.stop();
                }
                sfxPlayer.release();
            } catch (Exception e) {
            } finally {
                sfxPlayer = null;
            }
        }
    }

    // ... (El resto de métodos: animarLatidoFinal, compartirEstadisticas, getBitmapFromView, shareBitmap, etc. SIGUEN IGUAL) ...
    // Para ahorrar espacio no los repito, pero asegúrate de mantenerlos tal cual los tenías en el código anterior.

    // ===============================================
    // LÓGICA DE COMPARTIR (SCREENSHOT)
    // ===============================================
    private void compartirEstadisticas() {
        if (getDialog() == null) return;
        View viewParaCompartir = getDialog().findViewById(R.id.contenedorStatsInterior);
        if (viewParaCompartir == null) return;
        Bitmap bitmap = getBitmapFromView(viewParaCompartir);
        if (bitmap != null) {
            shareBitmap(bitmap);
        }
    }

    private Bitmap getBitmapFromView(View view) {
        if (view.getWidth() <= 0 || view.getHeight() <= 0) return null;
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Drawable bgDrawable = view.getBackground();
        if (bgDrawable != null) {
            bgDrawable.draw(canvas);
        } else {
            canvas.drawColor(Color.parseColor("#1E1E1E"));
        }
        view.draw(canvas);
        return bitmap;
    }

    private void shareBitmap(Bitmap bitmap) {
        try {
            if (getContext() == null) return;

            // Guardar el archivo
            File cachePath = new File(requireContext().getCacheDir(), "images");
            cachePath.mkdirs();
            FileOutputStream stream = new FileOutputStream(cachePath + "/stats_partida.png");
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();

            File imagePath = new File(requireContext().getCacheDir(), "images");
            File newFile = new File(imagePath, "stats_partida.png");
            Uri contentUri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", newFile);

            if (contentUri != null) {
                Intent shareIntent = new Intent();
                shareIntent.setAction(Intent.ACTION_SEND);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                shareIntent.setDataAndType(contentUri, requireContext().getContentResolver().getType(contentUri));
                shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                shareIntent.setType("image/png");

                // AÑADIR EL LINK
                // 1. Obtenemos el mensaje traducido
                String mensaje = getString(R.string.share_message_body);

                // 2. Construimos el link usando tu ID de paquete automáticamente
                String link = "https://play.google.com/store/apps/details?id=" + requireContext().getPackageName();

                // 3. Juntamos todo con un par de saltos de línea
                String textoFinal = mensaje + "\n\n" + link;

                shareIntent.putExtra(Intent.EXTRA_TEXT, textoFinal);


                startActivity(Intent.createChooser(shareIntent, getString(R.string.btn_compartir)));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void mostrarTextoGenerales(int c, int i, int m, long t) {
        if (!isAdded()) return;
        txtStatsGenerales.setText(
                getString(R.string.final_stats_total_clicks, c) + "\n" +
                        getString(R.string.final_stats_total_attempts, i) + "\n" +
                        getString(R.string.final_stats_total_deaths, m) + "\n" +
                        getString(R.string.final_stats_play_time, TimeUtils.formatearTiempo(t))
        );
    }

    private void mostrarTextoBosses(Long t10, Long t20, Long t30, Long t40, Long t50) {
        if (!isAdded()) return;
        String bosses =
                formatoBoss(10, t10) +
                        formatoBoss(20, t20) +
                        formatoBoss(30, t30) +
                        formatoBoss(40, t40) +
                        formatoBoss(50, t50);
        txtStatsBosses.setText(bosses);
    }

    private void actualizarListaConProgreso(List<UsoElemento> lista, TextView destino, String tipo, float progress) {
        if (!isAdded()) return;
        if (lista == null || lista.isEmpty()) {
            destino.setText(getString(R.string.final_stats_none));
            return;
        }
        SpannableStringBuilder sb = new SpannableStringBuilder();
        for (UsoElemento e : lista) {
            int cantidadActual = (int) (e.cantidad * progress);
            if (progress >= 1.0f) {
                cantidadActual = e.cantidad;
            }
            String nombre = InventoryUtils.getNombreTraducido(
                    requireContext(), e.nombre, tipo
            );
            sb.append(crearLineaConIcono(e.iconKey, "x" + cantidadActual + " " + nombre));
            sb.append("\n");
        }
        destino.setText(sb);
    }

    private String formatoBoss(int nivel, Long tiempoMs) {
        if (tiempoMs == null || tiempoMs <= 0) {
            return getString(R.string.final_stats_boss_no_time, nivel) + "\n";
        }
        return getString(
                R.string.final_stats_boss_time,
                nivel,
                TimeUtils.formatearTiempo(tiempoMs)
        ) + "\n";
    }

    private CharSequence crearLineaConIcono(String iconName, String texto) {
        SpannableString ss = new SpannableString("  " + texto);
        if (getContext() == null) return ss;
        int resId = requireContext().getResources()
                .getIdentifier(iconName, "drawable", requireContext().getPackageName());
        if (resId != 0) {
            Drawable d = ContextCompat.getDrawable(requireContext(), resId);
            if (d != null) {
                d.setBounds(0, 0, 60, 60);
                ss.setSpan(new ImageSpan(d, ImageSpan.ALIGN_CENTER),
                        0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return ss;
    }

    private void animarLatidoFinal(View view) {
        if (view == null) return;
        view.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150)
                .setInterpolator(new DecelerateInterpolator()).withEndAction(() -> {
                    if (view != null) {
                        view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200)
                                .setInterpolator(new OvershootInterpolator()).start();
                    }
                }).start();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            BaseActivity.hideSystemUI(getDialog().getWindow());
        }
    }


}