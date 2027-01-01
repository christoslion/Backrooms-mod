package io.github.backrooms.level0.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.backrooms.level0.block.FixtureBlock;
import io.github.backrooms.level0.block.LeakingPipeBlock;
import io.github.backrooms.level0.block.LiveWireBlock;
import io.github.backrooms.level0.entity.WindowFigure;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The environment of Levels 1 to 4 trying to kill you: power cuts, steam, electricity, pollen and decay. */
public final class LevelHazards {
    private static final int FLOOR_Y = BackroomsChunkGenerator.FLOOR_Y;
    private static final int STAND = FLOOR_Y + 1;
    private static final int BLACKOUT_RADIUS = 28;
    private static final int BLACKOUT_MIN_PAUSE = 20 * 90;
    private static final int BLACKOUT_EXTRA_PAUSE = 20 * 180;

    /** When the power fails next in each level. */
    private static final Map<ResourceKey<Level>, Long> NEXT_BLACKOUT = new HashMap<>();
    /** Seconds each player has spent in one of Level 1.5's dark parts. */
    private static final Map<ServerPlayer, Integer> LINGERING = new WeakHashMap<>();

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(LevelHazards::tick);
    }

    private static void tick(ServerLevel level) {
        if (level.players().isEmpty() || !(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return;
        Sublevel sublevel = generator.sublevel;
        if (!sublevel.isBeyondLevel0() && sublevel != Sublevel.HUB) return;
        LevelLayout layout = sublevel == Sublevel.HUB ? null : generator.layout();
        long time = level.getGameTime();
        for (ServerPlayer player : List.copyOf(level.players())) {
            if (player.isSpectator() || player.isCreative() || !player.isAlive()) continue;
            switch (sublevel) {
                case LEVEL_1 -> {
                    if (time % 100 == 0) pollen(layout, player);
                }
                case LEVEL_2, LEVEL_3 -> {
                    if (time % 10 == 0) steam(level, player, time);
                    if (sublevel == Sublevel.LEVEL_3 && time % 20 == 0) wetFeet(level, player);
                }
                case MALIGNANCE -> {
                    if (time % 40 == 0) overheal(level, layout, player);
                }
                case ELECTROPOLIS -> {
                    storm(level, layout, player);
                    if (time % 10 == 0) windows(level, player);
                }
                case INVERTED -> {
                    if (time % 10 == 0) windows(level, player);
                    if (time % 20 == 0) mother(level, player);
                }
                case LEVEL_4 -> {
                    if (time % 20 == 0) WindowFigure.look(level, player);
                }
                case CORRIDOR -> {
                    if (time % 20 == 0) unravel(level, player);
                }
                default -> { }
            }
        }
        if (hasPowerCuts(sublevel)) powerCuts(level, time);
    }

    // ------------------------------------------------------------------ power

    private static boolean hasPowerCuts(Sublevel sublevel) {
        return switch (sublevel) {
            case LEVEL_1, LEVEL_2, LEVEL_3, LEVEL_4, CORRIDOR, HUB -> true;
            default -> false;
        };
    }

    private static void powerCuts(ServerLevel level, long time) {
        RandomSource random = level.getRandom();
        Long next = NEXT_BLACKOUT.get(level.dimension());
        // The clock can also have been set back, or belong to another world.
        boolean valid = next != null && next - time <= BLACKOUT_MIN_PAUSE + BLACKOUT_EXTRA_PAUSE;
        if (valid && time < next) return;
        NEXT_BLACKOUT.put(level.dimension(), time + BLACKOUT_MIN_PAUSE + random.nextInt(BLACKOUT_EXTRA_PAUSE));
        if (!valid) return;
        int duration = 20 * (6 + random.nextInt(8));
        for (ServerPlayer player : level.players()) {
            if (blackout(level, player.blockPosition(), duration) > 0) Journal.hazard(player, "blackout");
        }
    }

    /** Switches off every tube light around a place, and returns how many there were. */
    public static int blackout(ServerLevel level, BlockPos centre, int duration) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(centre.getX() - BLACKOUT_RADIUS, centre.getY() - 1, centre.getZ() - BLACKOUT_RADIUS,
                centre.getX() + BLACKOUT_RADIUS, centre.getY() + 8, centre.getZ() + BLACKOUT_RADIUS)) {
            if (!level.hasChunkAt(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof FixtureBlock) || !state.getValue(FixtureBlock.LIT)) continue;
            FixtureBlock.fail(level, pos.immutable(), state, duration + level.getRandom().nextInt(30));
            count++;
        }
        if (count > 0) level.playSound(null, centre, SoundEvents.BEACON_DEACTIVATE, SoundSource.AMBIENT, 1.0F, 0.5F);
        return count;
    }

    // ------------------------------------------------------------------ Level 1.1

    /** The further in, the more often a light or a sound is simply wrong. */
    private static void unravel(ServerLevel level, ServerPlayer player) {
        int corruption = LevelLayout.corruption(player.getBlockX());
        RandomSource random = player.getRandom();
        if (random.nextInt(900) < corruption) blackout(level, player.blockPosition(), 10 + random.nextInt(50));
        if (random.nextInt(700) >= corruption) return;
        SoundEvent sound = switch (random.nextInt(5)) {
            case 0 -> ModSounds.PLAYER_FOOTSTEP;
            case 1 -> ModSounds.PLAYER_TINNITUS;
            case 2 -> ModSounds.ENTITY_WINDOW_KNOCK;
            case 3 -> ModSounds.ENTITY_AUTOMATON_CLICK;
            default -> ModSounds.AMBIENT_DRAFT;
        };
        BlockPos from = player.blockPosition().offset(random.nextInt(21) - 10, random.nextInt(5), random.nextInt(9) - 4);
        // Much too low, or much too high.
        level.playSound(null, from, sound, SoundSource.AMBIENT, 0.8F, random.nextBoolean() ? 0.5F : 1.8F);
    }

    // ------------------------------------------------------------------ Levels 2 and 3

    private static void steam(ServerLevel level, ServerPlayer player, long time) {
        BlockPos feet = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-1, 1, -1), feet.offset(1, LeakingPipeBlock.REACH, 1))) {
            if (!level.getBlockState(pos).is(ModBlocks.LEAKING_PIPE) || !LeakingPipeBlock.isVenting(level.getBlockState(pos), pos, time)) continue;
            double dx = pos.getX() + 0.5 - player.getX(), dz = pos.getZ() + 0.5 - player.getZ();
            if (dx * dx + dz * dz > 1.1) continue;
            player.hurtServer(level, level.damageSources().hotFloor(), 2.0F);
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30));
            Journal.hazard(player, "steam");
            return;
        }
    }

    /** Standing in water close to a live wire is as bad as touching it. */
    private static void wetFeet(ServerLevel level, ServerPlayer player) {
        BlockPos feet = player.blockPosition();
        if (!level.getBlockState(feet).is(ModBlocks.PUDDLE) && !player.isInWater()) return;
        for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-3, 0, -3), feet.offset(3, 2, 3))) {
            if (level.getBlockState(pos).is(ModBlocks.LIVE_WIRE)) {
                LiveWireBlock.shock(level, player, 4.0F);
                return;
            }
        }
    }

    // ------------------------------------------------------------------ sub-levels

    /** Level 1.2 has no creatures, but its pollen makes people slow, dazed and unwilling to leave. */
    private static void pollen(LevelLayout layout, ServerPlayer player) {
        if (!layout.place(player.getBlockX(), player.getBlockY(), player.getBlockZ()).equals(Feature.CONCRETE_GARDEN)) return;
        Journal.hazard(player, "pollen");
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 140, 0, true, false));
        if (player.getRandom().nextInt(8) == 0) player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 160, 0, true, false));
    }

    /** Level 1.3: where the Decay has reached, healing does not stop at healthy. */
    private static void overheal(ServerLevel level, LevelLayout layout, ServerPlayer player) {
        if (!layout.isDecayed(player.getBlockX(), player.getBlockZ())) return;
        if (player.getHealth() < player.getMaxHealth() && !player.hasEffect(MobEffects.REGENERATION)) return;
        player.hurtServer(level, level.damageSources().magic(), 3.0F);
        Journal.hazard(player, "decay");
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200));
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, player.getX(), player.getY(1.0), player.getZ(), 20, 0.4, 0.6, 0.4, 0.0);
    }

    /** Level 3.5: constant lightning. Indoors it is only noise, outdoors it finds you sooner or later. */
    private static void storm(ServerLevel level, LevelLayout layout, ServerPlayer player) {
        RandomSource random = player.getRandom();
        if (random.nextInt(140) == 0) {
            strike(level, player.getBlockX() + random.nextInt(97) - 48, player.getBlockZ() + random.nextInt(97) - 48);
        }
        boolean outdoors = level.canSeeSky(player.blockPosition()) || isUncovered(level, player.blockPosition());
        if (!outdoors || random.nextInt(500) != 0) return;
        int x = player.getBlockX() + random.nextInt(5) - 2, z = player.getBlockZ() + random.nextInt(5) - 2;
        strike(level, x, z);
        LiveWireBlock.shock(level, player, 7.0F);
        Journal.hazard(player, "lightning");
        if (player.isAlive()) ModTriggers.fire(player, "struck_by_lightning");
        player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 160));
    }

    /** Entity 2. Something behind the glass calls people closer, and then reaches out. */
    private static void windows(ServerLevel level, ServerPlayer player) {
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        BlockPos nearest = null;
        for (BlockPos pos : BlockPos.betweenClosed(eye.offset(-5, -1, -5), eye.offset(5, 1, 5))) {
            if (!level.getBlockState(pos).is(ModBlocks.WATCHING_WINDOW)) continue;
            if (nearest == null || pos.distSqr(eye) < nearest.distSqr(eye)) nearest = pos.immutable();
        }
        if (nearest == null) return;
        Vec3 towards = Vec3.atCenterOf(nearest).subtract(player.getEyePosition());
        boolean looking = player.getLookAngle().dot(towards.normalize()) > 0.8;
        if (looking) {
            Journal.observe(player, "entity.window");
            Sanity.change(player, -1.0F);
            if (player.getRandom().nextInt(8) == 0) level.playSound(null, nearest, ModSounds.PLAYER_WHISPER, SoundSource.HOSTILE, 0.5F, 0.9F);
        }
        if (towards.length() > 1.9 || player.getRandom().nextInt(4) != 0) return;
        level.playSound(null, nearest, ModSounds.ENTITY_WINDOW_KNOCK, SoundSource.HOSTILE, 1.0F, 1.0F);
        Vec3 pull = towards.normalize().scale(0.5);
        player.setDeltaMovement(pull.x, 0.1, pull.z);
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
        player.hurtServer(level, level.damageSources().magic(), 4.0F);
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 3));
    }

    /**
     * Level 1.5: what people call Mother. In the wide, dark parts the air thickens around anyone who
     * lingers, until it hurts. Assumption: the page describes the feeling, not a creature, so it has none.
     */
    private static void mother(ServerLevel level, ServerPlayer player) {
        if (!LevelLayout.isDark(player.getBlockX())) {
            LINGERING.remove(player);
            return;
        }
        int seconds = LINGERING.merge(player, 1, Integer::sum);
        if (seconds == 15) player.sendOverlayMessage(Component.translatable("message.backrooms_level0.mother"));
        if (seconds < 20) return;
        Journal.hazard(player, "mother");
        Sanity.change(player, -2.0F);
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, Math.min(3, (seconds - 20) / 10), true, false));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, true, false));
        if (seconds > 30 && seconds % 3 == 0) player.hurtServer(level, level.damageSources().magic(), 2.0F);
    }

    private static boolean isUncovered(ServerLevel level, BlockPos pos) {
        for (BlockPos above = pos.above(2); above.getY() < level.getMaxY(); above = above.above()) {
            if (!level.getBlockState(above).isAir()) return false;
        }
        return true;
    }

    private static void strike(ServerLevel level, int x, int z) {
        BlockPos pos = new BlockPos(x, level.getMaxY(), z);
        if (!level.hasChunkAt(pos)) return;
        while (pos.getY() > STAND && level.getBlockState(pos.below()).isAir()) pos = pos.below();
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
        if (bolt == null) return;
        bolt.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        // No fire and no damage of its own: the storm above decides who gets hurt.
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }

    private LevelHazards() {}
}
