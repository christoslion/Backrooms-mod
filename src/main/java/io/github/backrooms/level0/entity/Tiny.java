package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Somebody had a sense of humour. Lives in the lit part of Level 7, and hunts by ear: quick strokes are what it listens for. */
public class Tiny extends Swimmer {
    public Tiny(EntityType<? extends Tiny> type, Level level) {
        super(type, level);
        xpReward = 20;
    }

    public static AttributeSupplier.Builder attributes() {
        return swimmer(70.0, 1.05, 9.0, 2.0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt(swimming((target, level) -> target.isSprinting() || target.isSwimming() && distanceTo(target) < 24.0F || distanceTo(target) < 7.0F)));
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && getTarget() == null) playSound(ModSounds.ENTITY_TINY_CALL, 2.0F, 1.2F);
        super.setTarget(target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_TINY_CALL;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }
}
