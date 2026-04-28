package com.kazukidev.battleclickerrpg.ui.effects;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.core.content.ContextCompat;

import com.kazukidev.battleclickerrpg.R;

public class EffectManager {

    private final Context context;
    private final FrameLayout root;

    public EffectManager(Context context, FrameLayout root) {
        this.context = context;
        this.root = root;
    }

    // =====================================================
    //  FIREBALL (impacto limpio)
    // =====================================================
    public void playFireball(View anchor) {

        View fx = crearFX(R.drawable.fx_fireball, 140);

        posicionarSobreAnchor(fx, anchor);

        fx.setScaleX(0.3f);
        fx.setScaleY(0.3f);
        fx.setAlpha(0.9f);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(fx, View.SCALE_X, 2.5f),
                ObjectAnimator.ofFloat(fx, View.SCALE_Y, 2.5f),
                ObjectAnimator.ofFloat(fx, View.ALPHA, 0f)
        );
        set.setDuration(450);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                root.removeView(fx);
            }
        });
        set.start();
    }

    // =====================================================
    // VENENO (aura pulsante elegante)
    // =====================================================
    public void playPoison(View anchor) {

        View fx = crearFX(R.drawable.fx_poison_aura, 160);

        posicionarSobreAnchor(fx, anchor);

        fx.setAlpha(0f);
        fx.setScaleX(0.85f);
        fx.setScaleY(0.85f);

        AnimatorSet pulse = new AnimatorSet();
        pulse.playTogether(
                ObjectAnimator.ofFloat(fx, View.ALPHA, 0.7f),
                ObjectAnimator.ofFloat(fx, View.SCALE_X, 1.15f),
                ObjectAnimator.ofFloat(fx, View.SCALE_Y, 1.15f)
        );
        pulse.setDuration(250);

        AnimatorSet fade = new AnimatorSet();
        fade.playTogether(
                ObjectAnimator.ofFloat(fx, View.ALPHA, 0f)
        );
        fade.setDuration(350);

        AnimatorSet full = new AnimatorSet();
        full.playSequentially(pulse, fade);
        full.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                root.removeView(fx);
            }
        });
        full.start();
    }

    // =====================================================
    //  CURACIÓN (pantalla completa, suave)
    // =====================================================
    public void playHealGlobal() {

        View fx = crearPantallaFX("#5533FF99");

        fx.setAlpha(0f);

        AnimatorSet set = new AnimatorSet();
        set.playSequentially(
                ObjectAnimator.ofFloat(fx, View.ALPHA, 0.7f),
                ObjectAnimator.ofFloat(fx, View.ALPHA, 0f)
        );
        set.setDuration(600);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                root.removeView(fx);
            }
        });
        set.start();
    }

    // =====================================================
    //  MANÁ (pantalla completa, azul)
    // =====================================================
    public void playManaGlobal() {

        View fx = crearPantallaFX("#5544AAFF");

        fx.setAlpha(0f);

        AnimatorSet set = new AnimatorSet();
        set.playSequentially(
                ObjectAnimator.ofFloat(fx, View.ALPHA, 0.75f),
                ObjectAnimator.ofFloat(fx, View.ALPHA, 0f)
        );
        set.setDuration(550);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                root.removeView(fx);
            }
        });
        set.start();
    }

    // =====================================================
    //  BUFF DAÑO (overlay rojo potente)
    // =====================================================
    public void playDamageBuffGlobal() {

        View fx = crearPantallaFX("#55FF4444");

        fx.setAlpha(0f);

        AnimatorSet set = new AnimatorSet();
        set.playSequentially(
                ObjectAnimator.ofFloat(fx, View.ALPHA, 0.6f),
                ObjectAnimator.ofFloat(fx, View.ALPHA, 0f)
        );
        set.setDuration(500);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                root.removeView(fx);
            }
        });
        set.start();
    }

    // =====================================================
    //  HIT SHAKE (rápido y controlado)
    // =====================================================
    public void playHitShake(View anchor) {

        anchor.animate().cancel();
        anchor.setTranslationX(0f);

        ObjectAnimator shake = ObjectAnimator.ofFloat(
                anchor,
                View.TRANSLATION_X,
                0f, -8f, 8f, -5f, 5f, 0f
        );
        shake.setDuration(120);
        shake.start();
    }

    // =====================================================
    //  HELPERS
    // =====================================================
    private View crearFX(int drawable, int sizeDp) {
        View fx = new View(context);
        fx.setBackground(ContextCompat.getDrawable(context, drawable));

        int px = dp(sizeDp);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(px, px);
        root.addView(fx, lp);
        return fx;
    }

    private View crearPantallaFX(String colorHex) {
        View fx = new View(context);
        fx.setBackgroundColor(Color.parseColor(colorHex));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        root.addView(fx, lp);
        return fx;
    }

    private void posicionarSobreAnchor(View fx, View anchor) {
        int[] loc = new int[2];
        anchor.getLocationOnScreen(loc);

        fx.setX(loc[0] + anchor.getWidth() / 2f - fx.getLayoutParams().width / 2f);
        fx.setY(loc[1] + anchor.getHeight() / 2f - fx.getLayoutParams().height / 2f);
    }

    private int dp(int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density);
    }
}
