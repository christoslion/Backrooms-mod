package io.github.backrooms.level0.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Creatures of Level 7 and below. They only exist in water, and lose interest in whoever gets out of it. */
public abstract class Swimmer extends BackroomsMonster {
    private int stranded;

    protected Swimmer(EntityType<? extends Swimmer> type, Level level) {
        super(type, level);
        moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 0.02F, 0.1F, true);
        lookControl = new SmoothSwimmingLookControl(this, 10);
        // Scale is only applied when it changes.
        refreshDimensions();
    }

    static AttributeSupplier.Builder swimmer(double health, double speed, double damage, double scale) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ATTACK_DAMAGE, damage).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.SCALE, scale)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 0.7, 20));
    }

    /** Only people in the water, whatever else the reason is. */
    final TargetingConditions.Selector swimming(TargetingConditions.Selector when) {
        return (target, level) -> target.isInWater() && when.test(target, level);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    protected void travelInWater(Vec3 input, double gravity, boolean falling, double y) {
        moveRelative(getSpeed(), input);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.9));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = getTarget();
        if (target != null && !target.isInWater()) setTarget(null);
        // Up close it needs no path, and the largest of them would not find one.
        else if (target != null && distanceTo(target) < 10.0F && hasLineOfSight(target)) getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.3);
        stranded = isInWater() ? 0 : stranded + 1;
        if (stranded > 60 && stranded % 20 == 0) hurtServer(level, level.damageSources().dryOut(), 4.0F);
    }

    /** Blocks of water above it, as far as anybody cares. */
    final int depth(int most) {
        int depth = 0;
        while (depth < most && level().getFluidState(blockPosition().above(depth + 1)).is(net.minecraft.tags.FluidTags.WATER)) depth++;
        return depth;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }
}
