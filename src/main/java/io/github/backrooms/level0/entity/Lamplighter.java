package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.jspecify.annotations.Nullable;

/**
 * Looks after the lamps of Levels 9.2, 11 and 11.2, and has one for a head. It takes care of everybody who stands in the
 * light. People in the dark it takes for something else.
 */
public class Lamplighter extends BackroomsMonster {
    private static final int BRIGHT = 8, DARK = 4;
    private int lit;

    public Lamplighter(EntityType<? extends Lamplighter> type, Level level) {
        super(type, level);
        xpReward = 9;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34.0).add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    private static int light(LivingEntity one) {
        return one.level().getBrightness(LightLayer.BLOCK, BlockPos.containing(one.getEyePosition()));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.6, 50));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt((target, level) -> light(target) < DARK));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        setVariant(getTarget() == null ? 0 : 1);
        if (getTarget() != null) {
            // Step into the light, and it apologises.
            lit = light(getTarget()) >= BRIGHT ? lit + 1 : 0;
            if (lit > 20 && getLastHurtByMob() != getTarget()) setTarget(null);
            return;
        }
        if (tickCount % 40 == 0 && level.getNearestPlayer(this, 7.0) instanceof ServerPlayer player && light(player) >= BRIGHT) Sanity.change(player, 1.5F);
    }

    @Override
    public boolean isUnsettling() {
        return getTarget() != null;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_LAMPLIGHTER_CREAK;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 260;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_LAMPLIGHTER_CREAK;
    }
}
