package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.jspecify.annotations.Nullable;

/** Looks like a boulder in the caves of Level 8, until somebody is close enough. Light makes it think twice. */
public class Lurker extends BackroomsMonster implements Injuries.Cuts {
    private static final int STONE = 0, AWAKE = 1;
    private int calm;

    public Lurker(EntityType<? extends Lurker> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 48.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 9.0).add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.ARMOR, 6.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.45F));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, true));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt((target, level) -> distanceTo(target) < (target.isShiftKeyDown() ? 2.5F : isLit() ? 3.5F : 7.0F)));
    }

    private boolean isLit() {
        return level().getBrightness(LightLayer.BLOCK, blockPosition()) >= 10;
    }

    /** Once it has lost somebody, it turns back into a stone right where it is. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (getTarget() != null) {
            if (variant() == STONE) playSound(ModSounds.ENTITY_LURKER_WAKE, 1.0F, 1.0F);
            setVariant(AWAKE);
            calm = 0;
        } else if (variant() == AWAKE && ++calm > 100) {
            setVariant(STONE);
        }
    }

    @Override
    public boolean isPushable() {
        return variant() == AWAKE;
    }

    /** Nobody is warned by something they took for a stone. */
    @Override
    public boolean isUnsettling() {
        return variant() == AWAKE;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return variant() == STONE ? null : ModSounds.ENTITY_LURKER_WAKE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_LURKER_WAKE;
    }
}
