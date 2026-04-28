package com.kazukidev.battleclickerrpg.audio;

import android.content.Context;
import android.media.MediaPlayer;

import com.kazukidev.battleclickerrpg.data.AjustesManager;

public class MusicManager {

    private static MediaPlayer mediaPlayer;
    private static boolean pausedBySystem = false;
    private static int currentResId = -1;

    // Reproducir una música concreta
    public static void play(Context context, int resId) {

        // si ya está sonando esta misma música, no hagas nada
        if (mediaPlayer != null && currentResId == resId && mediaPlayer.isPlaying()) {
            return;
        }

        stop();

        mediaPlayer = MediaPlayer.create(context.getApplicationContext(), resId);
        mediaPlayer.setLooping(true);

        aplicarVolumen(context);
        mediaPlayer.start();

        currentResId = resId;
    }

    // Aplicar volumen real
    public static void aplicarVolumen(Context context) {
        if (mediaPlayer != null) {
            float volumen = AjustesManager.getMusica(context) / 100f;
            mediaPlayer.setVolume(volumen, volumen);
        }
    }

    // Pausar
    public static void pause() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            pausedBySystem = true;
        }
    }

    public static void resume() {
        if (mediaPlayer != null && pausedBySystem) {
            mediaPlayer.start();
            pausedBySystem = false;
        }
    }

    public static boolean isPlaying(int resId) {
        return mediaPlayer != null
                && currentResId == resId
                && mediaPlayer.isPlaying();
    }

    // Parar y liberar
    public static void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
            currentResId = -1;
        }
    }

    public static boolean hasMusicStarted() {
        return mediaPlayer != null;
    }
}
