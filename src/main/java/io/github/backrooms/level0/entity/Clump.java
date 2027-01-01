package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Entity 5. Lies dormant until somebody comes close, then reaches out with its longest limb and pulls
 * them in. Brittle while it sleeps, which is the moment to deal with it.
 */
public class Clump extends BackroomsMonster {
    private static final int AWAKE = 0, DORMANT = 1;
    private static final double WAKE_DISTANCE = 4.0;
    private static final double REACH = 4.5;
    private static final int GRAB_INTERVAL = 50;

    private int quiet;
    private int grabCooldown;

    public Clump(EntityType<? extends Clump> type, Level level) {
        super(type, level);
        xpReward = 12;
        setVariant(DORMANT);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36.0).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 12.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, false));
        targetSelector.addGoal(1, hunt((target, level) -> !isDormant()));
    }

    public boolean isDormant() {
        return variant() == DORMANT;
    }

    /** Nobody notices a pile of limbs until it moves. */
    @Override
    public boolean isUnsettling() {
        return !isDormant();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (isDormant()) {
            Player prey = level.getNearestPlayer(this, WAKE_DISTANCE);
            if (prey != null && canAttack(prey) && hasLineOfSight(prey)) wake();
            return;
        }
        quiet = getTarget() == null ? quiet + 1 : 0;
        if (quiet > 200) {
            setVariant(DORMANT);
            getNavigation().stop();
            return;
        }
        if (grabCooldown > 0) grabCooldown--;
        LivingEntity prey = getTarget();
        if (prey != null && grabCooldown == 0 && distanceTo(prey) > 1.8F && distanceTo(prey) < REACH && hasLineOfSight(prey)) {
            grabCooldown = GRAB_INTERVAL;
            pull(level, prey, 0.9);
            prey.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2));
            playSound(ModSounds.ENTITY_CLUMP_CREAK, 1.2F, 1.2F);
        }
    }

    private void wake() {
        setVariant(AWAKE);
        quiet = 0;
        playSound(ModSounds.ENTITY_CLUMP_CREAK, 1.5F, 0.8F);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean asleep = isDormant();
        if (asleep) wake();
        return super.hurtServer(level, source, asleep ? amount * 2.5F : amount);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_CLUMP_CREAK;
    }

    @Override
    public int getAmbientSoundInterval() {
        return isDormant() ? 500 : 120;
    }
}
