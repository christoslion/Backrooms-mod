package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

/** Small, many, and from an egg. Each of them is afraid of light. All of them together are a little less so. */
public class Brood extends BackroomsMonster {
    public Brood(EntityType<? extends Brood> type, Level level) {
        super(type, level);
        xpReward = 3;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 9.0).add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.35F));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, false) {
            @Override
            public boolean canUse() {
                return !isAfraid() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isAfraid() && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.9, 30));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, hunt((target, level) -> distanceTo(target) < 12.0F));
    }

    private boolean isAfraid() {
        return level().getBrightness(LightLayer.BLOCK, blockPosition()) >= 11;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && target instanceof LivingEntity victim && random.nextInt(4) == 0) victim.addEffect(new MobEffectInstance(MobEffects.POISON, 60));
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_BROOD_SKITTER;
    }
}
