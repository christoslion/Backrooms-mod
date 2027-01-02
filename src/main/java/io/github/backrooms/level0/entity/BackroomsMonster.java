package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Places;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Everything that lives in the Backrooms. Creatures are placed by {@link EntitySpawner}, never by the
 * vanilla spawner, and wander off for good once nobody is near or they have been ignored for a while.
 */
public abstract class BackroomsMonster extends Monster implements Creature {
    /** Which of its textures a creature uses, and for some whether it is awake. Zero is the usual look. */
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(BackroomsMonster.class, EntityDataSerializers.INT);

    private static final double FORGOTTEN_DISTANCE = 72.0;
    private static final int PATIENCE = 20 * 60 * 3;

    private int boredom;
    /** Where the last noise came from, and for how many ticks that is interesting. */
    private @Nullable Vec3 noise;
    private int curious, distracted;

    protected BackroomsMonster(EntityType<? extends BackroomsMonster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0);
    }

    @Override
    public final int variant() {
        return entityData.get(VARIANT);
    }

    protected final void setVariant(int variant) {
        entityData.set(VARIANT, variant);
    }

    /** Something loud happened over there. Worth a look. */
    public void hear(Vec3 where) {
        boredom = 0;
        noise = where;
        curious = 20 * 20;
        getNavigation().moveTo(where.x, where.y, where.z, 1.15);
    }

    /** Something bright and loud that is not a person. For a while there is nothing else. */
    public void distract(Vec3 where, int ticks) {
        setTarget(null);
        hear(where);
        distracted = ticks;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        // Whoever is hit still hits back.
        if (distracted > 0 && target != null && getLastHurtByMob() != target) return;
        super.setTarget(target);
    }

    /** Long corridors take more than one attempt: paths only ever reach so far. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (distracted > 0) distracted--;
        // Behind the walls of an outpost people are safe, unless they have started it.
        if ((tickCount + getId()) % 20 == 0 && getTarget() instanceof Player player && getLastHurtByMob() != player && Places.isOutpost(Places.at(level, player.blockPosition()))) setTarget(null);
        if (curious <= 0 || noise == null) return;
        curious--;
        if (getTarget() != null || position().distanceToSqr(noise) < 9.0) curious = 0;
        else if (curious % 20 == 0 && getNavigation().isDone()) getNavigation().moveTo(noise.x, noise.y, noise.z, 1.15);
    }

    /** Whether being near it wears on people's nerves. */
    public boolean isUnsettling() {
        return true;
    }

    /** Whether the player is looking at it and could see it. */
    public final boolean isWatchedBy(Player player) {
        Vec3 towards = getEyePosition().subtract(player.getEyePosition());
        return player.getLookAngle().dot(towards.normalize()) > 0.75 && player.hasLineOfSight(this);
    }

    protected final NearestAttackableTargetGoal<Player> hunt(TargetingConditions.Selector when) {
        return new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, when);
    }

    /** Whoever uses a spawn egg wants the creature to stay. */
    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
        if (reason == EntitySpawnReason.SPAWN_ITEM_USE) {
            setPersistenceRequired();
            hatch();
        }
        return super.finalizeSpawn(level, difficulty, reason, group);
    }

    /** Called for a creature that came out of a spawn egg, once it is in place. */
    protected void hatch() {}

    @Override
    public void checkDespawn() {
        if (isPersistenceRequired() || requiresCustomPersistence()) return;
        Player nearest = level().getNearestPlayer(this, FORGOTTEN_DISTANCE);
        boolean busy = getTarget() != null || nearest != null && (distanceTo(nearest) < 12.0 || isWatchedBy(nearest));
        boredom = busy ? 0 : boredom + 1;
        if (nearest == null || boredom > PATIENCE) discard();
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return getAmbientSound();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return getHurtSound(damageSources().generic());
    }

    @Override
    public float getVoicePitch() {
        return 0.9F + random.nextFloat() * 0.2F;
    }

    /** Drags somebody towards this creature. Their own client moves them, so it has to be told. */
    protected final void pull(ServerLevel level, LivingEntity victim, double strength) {
        Vec3 towards = position().subtract(victim.position()).normalize().scale(strength);
        victim.setDeltaMovement(towards.x, 0.2, towards.z);
        if (victim instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
        }
    }
}
