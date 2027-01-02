package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Stands between the sheets of Level 6.31 under a sheet of its own. Most are empty. One in three is not. */
public class Veiled extends BackroomsMonster {
    private static final int AWAKE = 1;
    private int bothered;

    public Veiled(EntityType<? extends Veiled> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    private boolean isSomebody() {
        return Math.floorMod(getUUID().getLeastSignificantBits(), 3) == 0;
    }

    /** Nobody is taken by surprise: it turns its head first. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        setVariant(getTarget() == null ? 0 : AWAKE);
        if (getTarget() != null) {
            if (distanceTo(getTarget()) > 20.0F) setTarget(null);
            return;
        }
        if (tickCount % 5 != 0 || !isSomebody()) return;
        Player near = level.getNearestPlayer(getX(), getY(), getZ(), 4.0, player -> player instanceof Player p && !p.isSpectator() && !p.isCreative() && !p.isShiftKeyDown());
        if (near == null) {
            bothered = 0;
            return;
        }
        getLookControl().setLookAt(near, 20.0F, 20.0F);
        if (++bothered == 2) playSound(ModSounds.ENTITY_VEILED_RUSTLE, 1.0F, 0.8F);
        if (bothered > 8) setTarget(near);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target == null) bothered = 0;
        super.setTarget(target);
    }

    @Override
    public boolean isUnsettling() {
        return variant() == AWAKE;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_VEILED_RUSTLE;
    }
}
