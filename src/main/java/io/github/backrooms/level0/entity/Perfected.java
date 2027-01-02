package io.github.backrooms.level0.entity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One of the Perfected: white rings that turn in the air over the Crimson Forest. They take no notice of people who are only
 * passing through. Anything that has come to hurt somebody is gone a moment after they have seen it.
 */
public class Perfected extends BackroomsMonster {
    private static final double SIGHT = 44.0;
    private static final int ANGER = 20 * 30;
    /** People who have attacked somebody in the forest, and until when that is remembered. */
    private static final Map<UUID, Long> OFFENDERS = new ConcurrentHashMap<>();

    private @Nullable BlockPos post;
    private int charge;

    public Perfected(EntityType<? extends Perfected> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300.0).add(Attributes.FOLLOW_RANGE, SIGHT)
                .add(Attributes.ATTACK_DAMAGE, 1.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.SCALE, 1.5);
    }

    @Override
    protected void registerGoals() {}

    /** Called when somebody raises a hand against those who live here. */
    public static void offend(ServerPlayer player) {
        OFFENDERS.put(player.getUUID(), player.level().getGameTime() + ANGER);
    }

    private static boolean isOffender(LivingEntity one) {
        Long until = OFFENDERS.get(one.getUUID());
        return until != null && until > one.level().getGameTime();
    }

    private boolean isIntruder(LivingEntity one) {
        if (!one.isAlive() || one instanceof Perfected || one instanceof Kitty) return false;
        return one instanceof ServerPlayer player ? !player.isCreative() && !player.isSpectator() && isOffender(player) : one instanceof Enemy;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (post == null) post = blockPosition();
        // A wide, slow circle, each at its own height.
        double angle = (level.getGameTime() + getId() * 97L) * 0.006, r = 16.0;
        Vec3 goal = new Vec3(post.getX() + 0.5 + Math.cos(angle) * r, post.getY() + Math.sin(angle * 2.7) * 2.0, post.getZ() + 0.5 + Math.sin(angle) * r);
        setDeltaMovement(goal.subtract(position()).scale(0.05));
        setYRot((float) (level.getGameTime() * 3 % 360));
        yBodyRot = getYRot();

        if ((level.getGameTime() + getId()) % 5 == 0) step(level);
    }

    /** Looks around, and remembers for how long it has seen somebody. */
    private void step(ServerLevel level) {
        LivingEntity intruder = null;
        for (LivingEntity one : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(SIGHT, 60.0, SIGHT), this::isIntruder)) {
            if (intruder == null || distanceToSqr(one) < distanceToSqr(intruder)) intruder = one;
        }
        setVariant(intruder == null ? 0 : 1);
        if (intruder == null) {
            charge = 0;
            return;
        }
        if (++charge < 4) {
            if (charge == 1) playSound(ModSounds.ENTITY_PERFECTED_HUM, 3.0F, 1.5F);
            return;
        }
        charge = 0;
        smite(level, intruder);
    }

    private void smite(ServerLevel level, LivingEntity intruder) {
        Vec3 from = getEyePosition(), to = intruder.getBoundingBox().getCenter();
        for (double t = 0.0; t <= 1.0; t += 1.0 / Math.max(4.0, from.distanceTo(to) * 1.5)) {
            Vec3 at = from.lerp(to, t);
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        playSound(ModSounds.ENTITY_PERFECTED_BEAM, 3.0F, 1.0F);
        if (intruder instanceof ServerPlayer player) {
            // A warning, and a serious one. Whoever stops is forgiven.
            Journal.hazard(player, "judgement");
            player.hurtServer(level, damageSources().indirectMagic(this, this), 9.0F);
            return;
        }
        level.sendParticles(ParticleTypes.WHITE_ASH, to.x, to.y, to.z, 120, intruder.getBbWidth() * 0.5, intruder.getBbHeight() * 0.5, intruder.getBbWidth() * 0.5, 0.05);
        intruder.discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer()) return super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof ServerPlayer player) offend(player);
        return false;
    }

    @Override
    public boolean isUnsettling() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (post != null) output.store("Post", BlockPos.CODEC, post);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        post = input.read("Post", BlockPos.CODEC).orElse(null);
        setNoGravity(true);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_PERFECTED_HUM;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return null;
    }
}
