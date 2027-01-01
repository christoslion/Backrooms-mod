package io.github.backrooms.level0.entity;

import java.util.Comparator;
import java.util.EnumSet;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Entity 3. Teeth and eyes in the dark. It is drawn to light, and to people who run. Keep looking at
 * it, walk away slowly, or throw it a light to chase instead.
 */
public class Smiler extends BackroomsMonster {
    /** Items that count as carrying, or throwing, a light. */
    public static final TagKey<Item> LIGHTS = TagKey.create(Registries.ITEM, BackroomsMod.id("light_sources"));

    public Smiler(EntityType<? extends Smiler> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new ChaseLightGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.5));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F, 0.5F));
        targetSelector.addGoal(1, hunt((target, level) -> target instanceof Player player && provokes(player)));
    }

    private boolean provokes(Player player) {
        double distance = distanceTo(player);
        return distance < 3.0 || player.isSprinting() && distance < 16.0 || carriesLight(player) && !isWatchedBy(player);
    }

    private static boolean carriesLight(Player player) {
        return player.getMainHandItem().is(LIGHTS) || player.getOffhandItem().is(LIGHTS);
    }

    /** Holding its gaze without running can talk it out of a chase. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (tickCount % 20 == 0 && getTarget() instanceof Player player && !player.isSprinting()
                && distanceTo(player) > 4.0F && isWatchedBy(player) && random.nextInt(3) == 0) {
            setTarget(null);
            getNavigation().stop();
        }
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && getTarget() == null) playSound(ModSounds.ENTITY_SMILER_LUNGE, 1.0F, 1.0F);
        super.setTarget(target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_SMILER_HISS;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    /** Light on the floor is more interesting than whoever threw it. It swallows what it catches. */
    private final class ChaseLightGoal extends Goal {
        private @Nullable ItemEntity light;

        ChaseLightGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            light = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(16.0, 4.0, 16.0), item -> item.getItem().is(LIGHTS))
                    .stream().min(Comparator.comparingDouble(Smiler.this::distanceToSqr)).orElse(null);
            return light != null;
        }

        @Override
        public boolean canContinueToUse() {
            return light != null && light.isAlive();
        }

        @Override
        public void start() {
            setTarget(null);
        }

        @Override
        public void tick() {
            if (light == null) return;
            getLookControl().setLookAt(light);
            getNavigation().moveTo(light, 1.2);
            if (distanceTo(light) < 1.6F) {
                light.discard();
                playSound(ModSounds.ENTITY_SMILER_HISS, 1.0F, 0.7F);
            }
        }
    }
}
