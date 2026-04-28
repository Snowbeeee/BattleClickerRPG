package com.kazukidev.battleclickerrpg.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import com.kazukidev.battleclickerrpg.core.entity.Enemigo;
import com.kazukidev.battleclickerrpg.core.manager.EnemyVisualState;
import com.kazukidev.battleclickerrpg.data.AjustesManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SoundManager {

    private static SoundPool soundPool;
    private static final Map<String, Integer> sounds = new HashMap<>();
    private static final Map<String, Long> lastSoundTime = new HashMap<>();

    private static boolean initialized = false;
    private static Context appContext;

    // ======================
    // INIT (una vez)
    // ======================
    public static void init(Context context) {
        if (initialized) return;

        appContext = context.getApplicationContext();

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build();

        initialized = true;
    }

    // ======================
    // CARGAR SONIDOS
    // ======================
    public static void load(Context context, String key, int resId) {
        if (!initialized) init(context);
        int soundId = soundPool.load(context, resId, 1);
        sounds.put(key, soundId);
    }

    // ======================
    // REPRODUCIR
    // ======================
    public static void play(String key) {
        if (!initialized) return;

        long now = System.currentTimeMillis();
        Long last = lastSoundTime.get(key);

        // anti-spam (300 ms)
        if (last != null && now - last < 300) return;

        Integer id = sounds.get(key);
        if (id == null) return;

        float volumen = AjustesManager.getEfectos(appContext) / 100f;

        soundPool.play(id, volumen, volumen, 1, 0, 1f);
        lastSoundTime.put(key, now);
    }

    public static void playEnemySound(
            Context context,
            Enemigo enemigo,
            EnemyVisualState state
    ) {
        if (!initialized || enemigo == null) return;

        String base = enemigo.getSoundBase();
        if (base == null || base.isEmpty()) return;

        String key;
        switch (state) {
            case ATTACK:
                key = base + "_a";
                break;
            case HIT:
                key = base + "_r";
                break;
            case DEAD:
                key = base + "_d";
                break;
            default:
                return;
        }

        Integer id = sounds.get(key);
        if (id == null) return;

        long now = System.currentTimeMillis();
        Long last = lastSoundTime.get(key);

        // anti-spam (más corto para ataques)
        if (last != null && now - last < 200) return;

        float baseVolume = AjustesManager.getEfectos(appContext) / 100f;

        // Variación ligera
        float volume =
                baseVolume * (0.85f + (float) Math.random() * 0.15f); // 85% - 100%

        float pitch =
                0.9f + (float) Math.random() * 0.2f; // 0.9 - 1.1

        soundPool.play(
                id,
                volume,
                volume,
                1,
                0,
                pitch
        );

        lastSoundTime.put(key, now);
    }

    public static void preloadEnemySounds(Context context, List<Enemigo> enemigos) {
        if (!initialized) init(context);

        for (Enemigo enemigo : enemigos) {
            if (enemigo == null) continue;

            String base = enemigo.getSoundBase();
            if (base == null || base.isEmpty()) continue;

            // Ataque
            loadIfNeeded(context, base + "_a");

            // Muerte
            loadIfNeeded(context, base + "_d");

            // Daño (opcional)
            loadIfNeeded(context, base + "_r");
        }
    }

    private static void loadIfNeeded(Context context, String key) {
        if (sounds.containsKey(key)) return;

        int resId = context.getResources().getIdentifier(
                key,
                "raw",
                context.getPackageName()
        );

        if (resId != 0) {
            load(context, key, resId);
        }
    }

    // ======================
    // RELEASE
    // ======================
    public static void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
            sounds.clear();
            lastSoundTime.clear();
            initialized = false;
        }
    }
}

