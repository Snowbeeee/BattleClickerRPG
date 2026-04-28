package com.kazukidev.battleclickerrpg;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.kazukidev.battleclickerrpg.audio.MusicManager;
import com.kazukidev.battleclickerrpg.audio.SoundManager;
import com.kazukidev.battleclickerrpg.core.manager.GameManager;

public class BattleClickerApplication extends Application {


    @Override
    public void onCreate() {
        super.onCreate();

        SoundManager.init(getApplicationContext());
        SoundManager.load(getApplicationContext(), "jugar", R.raw.confirmation_002);
        SoundManager.load(getApplicationContext(), "elegir", R.raw.confirmation_003);
        SoundManager.load(getApplicationContext(), "maximizar", R.raw.maximize);
        SoundManager.load(getApplicationContext(), "eliminar", R.raw.volver_mapa);
        SoundManager.load(getApplicationContext(), "minimizar", R.raw.minimize);
        SoundManager.load(getApplicationContext(), "click", R.raw.subir_stats);
        SoundManager.load(getApplicationContext(), "cambio", R.raw.drop);
        SoundManager.load(getApplicationContext(), "clickm", R.raw.click_menu);
        SoundManager.load(getApplicationContext(), "victoria", R.raw.victoria);
        SoundManager.load(getApplicationContext(), "derrota", R.raw.derrota);
        SoundManager.load(getApplicationContext(), "slime", R.raw.slime);

        SoundManager.load(getApplicationContext(), "sound_fireball", R.raw.sound_fireball);
        SoundManager.load(getApplicationContext(), "sound_poison", R.raw.sound_poison);
        SoundManager.load(getApplicationContext(), "sound_heal", R.raw.sound_heal);
        SoundManager.load(getApplicationContext(), "sound_attack", R.raw.sound_attack);
        SoundManager.load(getApplicationContext(), "sound_pergamino", R.raw.sound_pergamino);
        SoundManager.load(getApplicationContext(), "sound_pocion", R.raw.sound_pocion);

        ProcessLifecycleOwner.get().getLifecycle()
                .addObserver(new DefaultLifecycleObserver() {

                    @Override
                    public void onStart(@NonNull LifecycleOwner owner) {
                        // APP a foreground
                        if (MusicManager.hasMusicStarted()) {
                            MusicManager.resume();
                        }
                        GameManager.getInstance().onAppResumed();
                    }

                    @Override
                    public void onStop(@NonNull LifecycleOwner owner) {
                        // APP a background REAL
                        if (MusicManager.hasMusicStarted()) {
                            MusicManager.pause();
                        }
                        GameManager.getInstance().onAppPaused();
                    }
                });
    }


}
