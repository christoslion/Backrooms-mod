package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Entity 8. Attacks on sight, but hesitates when it is stared down. That only works for a few seconds. */
public class Hound extends BackroomsMonster {
    private static final int NERVE = 20 * 5;
    private static final int COOLDOWN = 20 * 15;

    /** Counts up to {@link #NERVE} while stared at, then negative until it can be intimidated again. */
    private int stare;

    public Hound(EntityType<? extends Hound> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26.0).add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 22.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return !isIntimidated() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isIntimidated() && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt((target, level) -> true));
    }

    public boolean isIntimidated() {
        return stare > 0;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (stare < 0) {
            stare++;
            return;
        }
        boolean held = getTarget() instanceof Player player && distanceTo(player) > 2.5F && !player.isSprinting() && isWatchedBy(player);
        if (!held) {
            // Looking away wastes whatever nerve it had left to lose.
            if (stare > 0) stare = -COOLDOWN;
            return;
        }
        getNavigation().stop();
        getLookControl().setLookAt(getTarget());
        if (stare % 40 == 0) playSound(ModSounds.ENTITY_HOUND_GROWL, 1.0F, 0.9F);
        if (++stare > NERVE) {
            stare = -COOLDOWN;
            if (getTarget() instanceof ServerPlayer player) {
                ModTriggers.fire(player, "stared_down_hound");
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Aggression only makes it angrier.
        stare = -COOLDOWN;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        playSound(ModSounds.ENTITY_HOUND_ATTACK, 1.0F, getVoicePitch());
        return super.doHurtTarget(level, target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_HOUND_GROWL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_HOUND_HURT;
    }
}
