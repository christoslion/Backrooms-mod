package io.github.backrooms.level0.entity;

import java.util.UUID;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.block.ClearWindowBlock;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModEntities;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Entity 2, as it is in Level 4: a black figure behind a window that looks out on nothing. It never
 * moves, and it is its own warning. It knocks, softly, for anyone within ten blocks. Whoever comes
 * close enough to touch the glass is pulled through it and thrown into the fog, which is fatal.
 */
public class WindowFigure extends BackroomsMonster {
    public static final ResourceKey<DamageType> DEFENESTRATION = ResourceKey.create(Registries.DAMAGE_TYPE, BackroomsMod.id("defenestration"));

    public static final double WARNING = 10.0;
    /** From the middle of the glass to the middle of the victim. */
    public static final double GRAB = 1.9;
    /** Ticks until the victim is outside, and until they are dead if the fall has not done it. */
    private static final int THROUGH = 12, OVER = 70;

    private @Nullable UUID victim;
    private int grabbed;

    public WindowFigure(EntityType<? extends WindowFigure> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    /** Called for players in Level 4. Puts a figure behind the closest pane that has no glare, if there is none yet. */
    public static void look(ServerLevel level, ServerPlayer player) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        BlockPos eye = BlockPos.containing(player.getEyePosition()), nearest = null;
        int reach = (int) WARNING + 2;
        for (BlockPos pos : BlockPos.betweenClosed(eye.offset(-reach, 0, -reach), eye.offset(reach, 0, reach))) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(ModBlocks.CLEAR_WINDOW) || state.getValue(ClearWindowBlock.GLARE)) continue;
            if (nearest == null || pos.distSqr(eye) < nearest.distSqr(eye)) nearest = pos.immutable();
        }
        if (nearest == null || !level.getEntitiesOfClass(WindowFigure.class, player.getBoundingBox().inflate(WARNING + 8.0)).isEmpty()) return;
        Direction out = outside(level, nearest);
        WindowFigure figure = out == null ? null : ModEntities.WINDOW.create(level, EntitySpawnReason.EVENT);
        if (figure == null) return;
        // Floor level, one step out. There is nothing for it to stand on.
        figure.snapTo(nearest.getX() + 0.5 + out.getStepX() * 1.1, Math.floor(player.getY() + 0.01), nearest.getZ() + 0.5 + out.getStepZ() * 1.1,
                out.getOpposite().toYRot(), 0.0F);
        level.addFreshEntity(figure);
    }

    /** It only reaches forwards, so it has to face whoever put it there. */
    @Override
    protected void hatch() {
        Player nearest = level().getNearestPlayer(this, WARNING);
        if (nearest == null) return;
        Vec3 towards = nearest.position().subtract(position());
        float yaw = Direction.getApproximateNearest(towards.x, 0.0, towards.z).toYRot();
        setYRot(yaw);
        setYHeadRot(yaw);
        setYBodyRot(yaw);
    }

    /** The side of a window that has no floor. */
    private static @Nullable Direction outside(ServerLevel level, BlockPos pane) {
        boolean alongX = level.getBlockState(pane).getValue(ClearWindowBlock.AXIS) == Direction.Axis.X;
        for (Direction side : alongX ? new Direction[] {Direction.NORTH, Direction.SOUTH} : new Direction[] {Direction.WEST, Direction.EAST}) {
            boolean empty = true;
            for (int down = 0; down <= 4; down++) empty &= level.getBlockState(pane.relative(side).below(down)).isAir();
            if (empty) return side;
        }
        return null;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        setDeltaMovement(Vec3.ZERO);
        if (victim != null) {
            pullThrough(level);
            return;
        }
        Player nearest = level.getNearestPlayer(this, WARNING + 1.5);
        if (nearest == null || nearest.isSpectator()) return;
        getLookControl().setLookAt(nearest, 30.0F, 30.0F);
        if (tickCount % 50 == 0) {
            // Louder the closer they are. Never loud.
            float volume = (float) (0.7 - distanceTo(nearest) * 0.04);
            level.playSound(null, blockPosition(), ModSounds.ENTITY_WINDOW_KNOCK, SoundSource.HOSTILE, Math.max(0.2F, volume), 0.85F + random.nextFloat() * 0.2F);
        }
        Direction in = Direction.fromYRot(getYRot());
        Vec3 glass = position().relative(in, 1.1);
        if (nearest instanceof ServerPlayer player && canAttack(player) && !player.isCreative()
                && player.position().multiply(1.0, 0.0, 1.0).distanceTo(glass.multiply(1.0, 0.0, 1.0)) < GRAB
                && Math.abs(player.getY() - getY()) < 1.5) grab(level, player, in);
    }

    private void grab(ServerLevel level, ServerPlayer player, Direction in) {
        victim = player.getUUID();
        grabbed = 0;
        setPersistenceRequired();
        setAggressive(true);
        Journal.observe(player, "entity.window");
        // The whole window goes at once: whatever is left of it in front of the figure.
        BlockPos centre = blockPosition().relative(in).above();
        Direction along = in.getClockWise();
        for (int i = -1; i <= 1; i++) {
            for (int up = -1; up <= 2; up++) {
                BlockPos pane = centre.relative(along, i).above(up);
                if (level.getBlockState(pane).is(ModBlocks.CLEAR_WINDOW)) level.destroyBlock(pane, false, this);
            }
        }
        level.playSound(null, centre, ModSounds.ENTITY_WINDOW_SHATTER, SoundSource.HOSTILE, 1.6F, 1.0F);
        level.playSound(null, centre, ModSounds.ENTITY_SMILER_LUNGE, SoundSource.HOSTILE, 1.0F, 0.6F);
        level.sendParticles(ParticleTypes.CLOUD, centre.getX() + 0.5, centre.getY() + 0.5, centre.getZ() + 0.5, 30, 0.6, 0.6, 0.6, 0.05);
        player.stopRiding();
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, true, false));
    }

    private void pullThrough(ServerLevel level) {
        grabbed++;
        if (!(level.getPlayerByUUID(victim) instanceof ServerPlayer player) || !player.isAlive() || grabbed > OVER + 5) {
            discard();
            return;
        }
        Direction out = Direction.fromYRot(getYRot()).getOpposite();
        // The same shake as when being hit, over and over.
        if (grabbed % 3 == 0 && grabbed < 40) player.connection.send(new ClientboundHurtAnimationPacket(player.getId(), random.nextFloat() * 360.0F));
        if (grabbed < THROUGH) {
            Vec3 towards = position().add(0.0, 1.1, 0.0).subtract(player.position());
            throwTo(player, towards.normalize().scale(0.45));
        } else if (grabbed == THROUGH) {
            player.teleportTo(getX() + out.getStepX() * 0.4, getY() + 1.1, getZ() + out.getStepZ() * 0.4);
            throwTo(player, new Vec3(out.getStepX() * 0.35, 0.25, out.getStepZ() * 0.35));
            ModTriggers.fire(player, "through_the_window");
        } else if (grabbed >= OVER) {
            kill(level, player);
        }
    }

    private static void throwTo(ServerPlayer player, Vec3 motion) {
        player.setDeltaMovement(motion);
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
    }

    /** What the fog does to anyone who falls into it, pulled or not. */
    public static void kill(ServerLevel level, ServerPlayer player) {
        DamageSource source = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DEFENESTRATION));
        player.hurtServer(level, source, Float.MAX_VALUE);
    }

    /** It is only ever there while somebody is close enough to be warned. */
    @Override
    public void checkDespawn() {
        if (victim == null && !isPersistenceRequired() && level().getNearestPlayer(this, WARNING + 12.0) == null) discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer()) && super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }
}
