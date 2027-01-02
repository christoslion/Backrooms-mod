package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Has lived in the flooded hull of Level 7.6 for longer than anybody else. Takes whoever wades, and nobody who stays dry. */
public class BilgeCrawler extends Swimmer implements Injuries.Cuts {
    public BilgeCrawler(EntityType<? extends BilgeCrawler> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder attributes() {
        return swimmer(26.0, 0.9, 5.0, 1.0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(2, hunt(swimming((target, level) -> target.isInWater())));
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && getTarget() == null) playSound(ModSounds.ENTITY_BROOD_SKITTER, 1.5F, 0.6F);
        super.setTarget(target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_BROOD_SKITTER;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_BROOD_SKITTER;
    }
}
