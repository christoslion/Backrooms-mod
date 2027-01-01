package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Entity 10. Looks like a person, until it gets hungry. Wanders and repeats things it has heard
 * without understanding them. Only ever hunts people who are on their own.
 */
public class SkinStealer extends BackroomsMonster {
    private static final int REVEALED = 1;
    private static final double COMPANY = 16.0;

    private int hunger;

    public SkinStealer(EntityType<? extends SkinStealer> type, Level level) {
        super(type, level);
        xpReward = 15;
        hunger = 20 * (25 + getRandom().nextInt(60));
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 44.0).add(Attributes.MOVEMENT_SPEED, 0.29)
                .add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 28.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.55));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F, 0.1F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt((target, level) -> isRevealed()));
    }

    public boolean isRevealed() {
        return variant() == REVEALED;
    }

    /** While disguised it just looks like somebody else. That is the problem. */
    @Override
    public boolean isUnsettling() {
        return isRevealed();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (isRevealed() || --hunger > 0 || tickCount % 10 != 0) return;
        Player prey = level.getNearestPlayer(this, 14.0);
        if (prey == null || !canAttack(prey) || !hasLineOfSight(prey) || isWatchedBy(prey)) return;
        boolean alone = level.getNearestPlayer(prey.getX(), prey.getY(), prey.getZ(), COMPANY,
                other -> other != prey && !other.isSpectator()) == null;
        if (alone) reveal(prey);
    }

    private void reveal(LivingEntity prey) {
        setVariant(REVEALED);
        playSound(ModSounds.ENTITY_SKIN_STEALER_SCREAM, 1.4F, 1.0F);
        setTarget(prey);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && !isRevealed() && source.getEntity() instanceof LivingEntity attacker) reveal(attacker);
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_SKIN_STEALER_MIMIC;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }
}
