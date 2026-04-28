package com.kazukidev.battleclickerrpg.core.entity;

import com.kazukidev.battleclickerrpg.core.component.HabilidadEnemigoComponent;
import com.kazukidev.battleclickerrpg.core.component.StatsComponent;
import com.kazukidev.battleclickerrpg.core.manager.EnemyVisualState;

public class Enemigo extends Personaje {
    public enum AttackSpeedType {
        VERY_SLOW(1.5f, 1.5f),
        SLOW(1.25f, 1.25f),
        NORMAL(1.0f, 1.0f),
        FAST(0.75f, 0.75f),
        VERY_FAST(0.5f, 0.5f),
        BURST(0.4f, 0.4f);

        public final float damageMultiplier;
        public final float speedMultiplier;

        AttackSpeedType(float damageMultiplier, float speedMultiplier) {
            this.damageMultiplier = damageMultiplier;
            this.speedMultiplier = speedMultiplier;
        }

        public static AttackSpeedType fromString(String value) {
            if (value == null) return NORMAL;

            try {
                return AttackSpeedType.valueOf(value.toUpperCase());
            } catch (IllegalArgumentException e) {
                return NORMAL;
            }
        }
    }

    private final AttackSpeedType attackSpeedType;

    private EnemyVisualState visualState = EnemyVisualState.IDLE;
    private boolean animationLocked = false;

    private final String nombre;
    private final String sprite;
    private final HabilidadEnemigoComponent habilidades;
    private final String tipo;

    private String soundBase;

    private int attackTickCounter = 0;

    public Enemigo(
            String nombre,
            String sprite,
            String tipo,
            String soundBase,
            StatsComponent stats,
            HabilidadEnemigoComponent habilidades,
            AttackSpeedType attackSpeedType
    ) {
        super(stats);
        this.nombre = nombre;
        this.sprite = sprite;
        this.tipo = tipo;
        this.soundBase = soundBase;
        this.habilidades = habilidades;
        this.attackSpeedType = attackSpeedType;
    }

    public String getNombre() {
        return nombre;
    }

    public HabilidadEnemigoComponent getHabilidades() {
        return habilidades;
    }

    public String getSpriteName() {
        return sprite;
    }

    public EnemyVisualState getVisualState() {
        return visualState;
    }

    public void setVisualState(EnemyVisualState state) {
        this.visualState = state;
    }


    public String getSoundBase() {
        return soundBase;
    }

    public void setSoundBase(String soundBase) {
        this.soundBase = soundBase;
    }

    public void resetAttackTick() {
        attackTickCounter = 0;
    }

    public void tickAttack() {
        attackTickCounter++;
    }

    public boolean canAttack(int tickMs) {
        float speedMult = attackSpeedType.speedMultiplier;

        int attackTicks = (int) Math.ceil(
                (getVelAtaqueMs() * speedMult) / tickMs
        );

        return attackTickCounter >= attackTicks;
    }

    public boolean isAnimationLocked() {
        return animationLocked;
    }

    public void lockAnimation() {
        animationLocked = true;
    }

    public void unlockAnimation() {
        animationLocked = false;
    }

    public boolean isBoss() {
        return "BOSS".equals(tipo);
    }
    public void setAttackTickCounter(int value) {
        this.attackTickCounter = value;
    }

    public AttackSpeedType getAttackSpeedType(){
        return attackSpeedType;
    }

}
