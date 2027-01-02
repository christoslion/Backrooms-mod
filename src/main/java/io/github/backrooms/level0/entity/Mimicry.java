package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Lives in the dark of Level 6 and has no need for eyes. It calls out like somebody who is lost, and waits. Whoever
 * comes close, or runs, is bitten once. Then it is gone again, and calls from somewhere else.
 */
public class Mimicry extends BackroomsMonster implements Injuries.Cuts {
    private static final double REACH = 7.0, EARSHOT = 18.0;
    private int hiding;

    public Mimicry(EntityType<? extends Mimicry> type, Level level) {
        super(type, level);
        xpReward = 15;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 44.0).add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.45, 240));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt((target, level) -> hiding == 0 && hears(target)));
    }

    private boolean hears(Entity target) {
        double distance = distanceTo(target);
        return !target.isShiftKeyDown() && distance < REACH || target.isSprinting() && distance < EARSHOT || distance < 2.0;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (hiding > 0) hiding--;
        // Crouching away from it works, if it has not got hold of you yet.
        if (tickCount % 20 == 0 && getTarget() instanceof Player player && player.isShiftKeyDown() && distanceTo(player) > 4.0F) setTarget(null);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (!hurt) return false;
        playSound(ModSounds.ENTITY_MIMICRY_BITE, 1.0F, 1.0F);
        hiding = 20 * (6 + random.nextInt(6));
        setTarget(null);
        Vec3 away = position().subtract(target.position()).normalize().scale(16.0).add(position());
        getNavigation().moveTo(away.x, away.y, away.z, 1.3);
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_MIMICRY_LURE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 180;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_MIMICRY_BITE;
    }
}
