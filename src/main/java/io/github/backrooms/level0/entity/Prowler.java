package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import io.github.backrooms.level0.world.SublevelChunkGenerator;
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
import org.jspecify.annotations.Nullable;

/** The neighbourhood watch of Level 9. Walks the streets, and has one rule: nobody else does. It does not go into houses. */
public class Prowler extends BackroomsMonster implements Injuries.Cuts {
    private int indoors;

    public Prowler(EntityType<? extends Prowler> type, Level level) {
        super(type, level);
        xpReward = 11;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 46.0).add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 9.0).add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.7, 40));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt((target, level) -> isOutside(target)));
    }

    /** In the street, or close to it, and with no roof overhead. */
    private static boolean isOutside(LivingEntity target) {
        if (!(target.level() instanceof ServerLevel level) || hasRoof(level, target)) return false;
        return !(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)
                || generator.realm().innermost(target.getBlockX(), target.getBlockZ()).isStreet(target.getBlockX(), target.getBlockZ());
    }

    private static boolean hasRoof(ServerLevel level, LivingEntity target) {
        for (int i = 2; i < 10; i++) {
            BlockPos above = target.blockPosition().above(i);
            if (level.getBlockState(above).canOcclude()) return true;
        }
        return false;
    }

    /** It waits at the door for a moment, and then remembers that it has rounds to make. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (getTarget() == null || !hasRoof(level, getTarget())) {
            indoors = 0;
            return;
        }
        getNavigation().stop();
        if (++indoors < 60) return;
        if (getTarget() instanceof ServerPlayer player) ModTriggers.fire(player, "safe_indoors");
        setTarget(null);
        indoors = 0;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && getTarget() == null) playSound(ModSounds.ENTITY_PROWLER_WHISTLE, 2.0F, 1.0F);
        super.setTarget(target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_PROWLER_WHISTLE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_WRETCH_HURT;
    }
}
