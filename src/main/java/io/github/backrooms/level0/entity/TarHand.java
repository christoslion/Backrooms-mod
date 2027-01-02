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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A hand that comes up out of the floor of Level 8 where there is tar. It cannot go anywhere. It does not have to. */
public class TarHand extends BackroomsMonster {
    private static final double REACH = 5.5, GRIP = 1.9;
    private int wait;

    public TarHand(EntityType<? extends TarHand> type, Level level) {
        super(type, level);
        xpReward = 7;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 8.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.SCALE, 1.3);
    }

    @Override
    protected void registerGoals() {}

    /** Pulls whoever comes too close, and squeezes. People who creep are not heard. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        setDeltaMovement(new Vec3(0.0, Math.min(0.0, getDeltaMovement().y), 0.0));
        Player near = level.getNearestPlayer(this, REACH);
        if (near == null || near.isCreative() || near.isSpectator() || !hasLineOfSight(near) || near.isShiftKeyDown() && distanceTo(near) > 2.5F) {
            setTarget(null);
            return;
        }
        setTarget(near);
        getLookControl().setLookAt(near);
        if (--wait > 0) return;
        wait = 22;
        if (distanceTo(near) > GRIP) {
            pull(level, near, 0.62);
            playSound(ModSounds.ENTITY_TAR_HAND_GRAB, 1.0F, 1.0F);
        } else {
            near.hurtServer(level, damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
            near.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 2));
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity other) {}

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_TAR_HAND_GRAB;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_TAR_HAND_GRAB;
    }

    @Override
    public void setTarget(@org.jspecify.annotations.Nullable LivingEntity target) {
        if (target != null && getTarget() == null) playSound(ModSounds.ENTITY_TAR_HAND_GRAB, 1.2F, 0.8F);
        super.setTarget(target);
    }
}
