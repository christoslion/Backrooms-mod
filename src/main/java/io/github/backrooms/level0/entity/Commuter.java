package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** One of the people who are always on their way through Level 11. Grey from head to foot. Do not stand in their way. */
public class Commuter extends BackroomsMonster {
    private float heading;
    private int steps;

    public Commuter(EntityType<? extends Commuter> type, Level level) {
        super(type, level);
        xpReward = 6;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, false));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** Straight on, around one corner now and then, and straight on again. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (getTarget() != null) {
            if (distanceTo(getTarget()) > 9.0F) setTarget(null);
            return;
        }
        if (steps-- <= 0 || horizontalCollision) {
            steps = 160 + random.nextInt(260);
            heading = Math.round(heading / 90.0F) * 90.0F + (horizontalCollision ? 90.0F : 90.0F * random.nextInt(4));
        }
        double angle = Math.toRadians(heading);
        getMoveControl().setWantedPosition(getX() - Math.sin(angle) * 4.0, getY(), getZ() + Math.cos(angle) * 4.0, 0.75);
        Player close = level.getNearestPlayer(this, 1.3);
        if (close instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator()) {
            Journal.hazard(player, "in_the_way");
            Sanity.change(player, -5.0F);
            playSound(ModSounds.ENTITY_COMMUTER_TUT, 1.0F, 1.0F);
            setTarget(player);
        }
    }

    @Override
    public boolean isUnsettling() {
        return getTarget() != null;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_COMMUTER_TUT;
    }
}
