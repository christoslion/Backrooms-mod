package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.item.TorchItem;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.world.ShadyGrey;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Hunts Level 0Zero at night, and has never been seen by day. It sees in the dark, but goes by sound: whoever keeps still is hard to
 * find, and whoever runs is not. A light is no help to people, and a great help to it.
 */
public class Howler extends BackroomsMonster {
    private static final double STILL = 4.5, CAREFUL = 7.0, WALKING = 18.0, LOUD = 34.0;

    public Howler(EntityType<? extends Howler> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.FOLLOW_RANGE, 36.0).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.4F));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.75, 30));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt((target, level) -> notices(target)));
    }

    /** How far away it can tell that somebody is there. */
    public static double range(LivingEntity target) {
        boolean lit = TorchItem.isOn(target.getMainHandItem()) || TorchItem.isOn(target.getOffhandItem());
        if (lit || target.isSprinting()) return LOUD;
        boolean moving = target instanceof ServerPlayer player ? player.getKnownMovement().horizontalDistanceSqr() > 1.0E-4 : target.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4;
        return !moving ? STILL : target.isCrouching() ? CAREFUL : WALKING;
    }

    private boolean notices(LivingEntity target) {
        return distanceTo(target) <= range(target);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!isPersistenceRequired() && ShadyGrey.isIn(level) && !ShadyGrey.isNight(level.getServer())) {
            // The light comes back, and there is nobody there.
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(0.5), getZ(), 12, 0.4, 0.6, 0.4, 0.01);
            discard();
            return;
        }
        // It loses people who stop making a noise, as long as they are not right in front of it.
        if (tickCount % 20 == 0 && getTarget() instanceof Player player && getLastHurtByMob() != player && distanceTo(player) > range(player) * 1.6 && random.nextInt(3) == 0) setTarget(null);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && target instanceof ServerPlayer player) Sanity.change(player, -5.0F);
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return getTarget() == null ? ModSounds.ENTITY_HOWLER_BREATH : ModSounds.ENTITY_HOWLER_SNARL;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 140;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_HOWLER_SNARL;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ENTITY_HOWLER_HOWL;
    }
}
