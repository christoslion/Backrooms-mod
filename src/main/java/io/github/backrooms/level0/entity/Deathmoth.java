package io.github.backrooms.level0.entity;

import java.util.EnumSet;

import io.github.backrooms.level0.block.FixtureBlock;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Entity 4. Males are harmless and only want the light. Females are bigger and spit something caustic. */
public class Deathmoth extends BackroomsMonster {
    private static final int FEMALE = 1;

    public Deathmoth(EntityType<? extends Deathmoth> type, Level level) {
        super(type, level);
        moveControl = new FlyingMoveControl<>(this, 20, true);
        setNoGravity(true);
        xpReward = 3;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FLYING_SPEED, 0.5).add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void hatch() {
        if (random.nextInt(2) == 0) setFemale();
    }

    void setFemale() {
        setVariant(FEMALE);
    }

    public boolean isFemale() {
        return variant() == FEMALE;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, false));
        goalSelector.addGoal(3, new SeekLightGoal());
        goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0));
        targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return isFemale() && super.canUse();
            }
        });
        targetSelector.addGoal(2, hunt((target, level) -> isFemale()));
    }

    @Override
    public boolean isUnsettling() {
        return isFemale();
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && target instanceof LivingEntity victim) victim.addEffect(new MobEffectInstance(MobEffects.POISON, 60));
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_DEATHMOTH_FLUTTER;
    }

    /** Flies to somebody carrying a light, or else to a tube light that works. */
    private final class SeekLightGoal extends Goal {
        private double x, y, z;

        SeekLightGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (getRandom().nextInt(20) != 0) return false;
            Player carrier = level().getNearestPlayer(getX(), getY(), getZ(), 14.0, player -> player instanceof Player p
                    && (p.getMainHandItem().is(Smiler.LIGHTS) || p.getOffhandItem().is(Smiler.LIGHTS)));
            if (carrier != null) {
                set(carrier.getX(), carrier.getEyeY() + 0.5, carrier.getZ());
                return true;
            }
            RandomSource random = getRandom();
            for (int i = 0; i < 40; i++) {
                BlockPos pos = blockPosition().offset(random.nextInt(17) - 8, random.nextInt(5) - 1, random.nextInt(17) - 8);
                BlockState state = level().getBlockState(pos);
                if (!(state.getBlock() instanceof FixtureBlock) || !state.getValue(FixtureBlock.LIT)) continue;
                set(pos.getX() + 0.5, pos.getY() - 0.6, pos.getZ() + 0.5);
                return true;
            }
            return false;
        }

        private void set(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        @Override
        public boolean canContinueToUse() {
            return !getNavigation().isDone();
        }

        @Override
        public void start() {
            getNavigation().moveTo(x, y, z, 1.0);
        }
    }
}
