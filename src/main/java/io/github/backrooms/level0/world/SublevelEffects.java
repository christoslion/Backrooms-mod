package io.github.backrooms.level0.world;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.WeakHashMap;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.registry.ModBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** What each level does to the people inside it. */
public final class SublevelEffects {
    /** Level 0.2 behaves for this many ticks before it starts coming apart. */
    private static final int COLLAPSE_DELAY = 20 * 20;
    private static final int COLLAPSE_INTERVAL = 12;
    private static final int COLLAPSE_RADIUS = 7;
    private static final int FLOOR_Y = BackroomsChunkGenerator.FLOOR_Y;
    private static final int CEILING_Y = Level0ChunkGenerator.CEILING_Y;

    /** Chunks of Level 0.2 repaired per tick. */
    private static final int REPAIRS_PER_TICK = 2;
    private static final int STABLE_TICKS = 20 * 60;
    private static final double STABLE_RADIUS = 12.0;

    /** When each player arrived in Level 0.2. Forgotten on logout, which only restarts the delay. */
    private static final Map<ServerPlayer, Long> ARRIVALS = new WeakHashMap<>();
    /** Until when a Reality Freshener keeps a player's surroundings solid. */
    private static final Map<ServerPlayer, Long> STABLE_UNTIL = new WeakHashMap<>();
    /** Chunks of Level 0.2 that are due to be put back together. */
    private static final Queue<ChunkPos> REPAIRS = new ArrayDeque<>();

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(SublevelEffects::tick);
    }

    private static void tick(ServerLevel level) {
        if (level.dimension().equals(BackroomsMod.LEVEL_0)) {
            tickLevel0(level);
            return;
        }
        if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return;
        Sublevel sublevel = generator.sublevel;
        for (ServerPlayer player : List.copyOf(level.players())) {
            if (player.isSpectator() || !player.isAlive()) continue;
            if (sublevel == Sublevel.ZENITH) temperature(level, player);
            else if (sublevel == Sublevel.INFIRMARY) pollutedWater(level, player);
        }
        if (sublevel == Sublevel.INFIRMARY && level.getGameTime() % 10 == 0) dissolveDrowned(level);
    }

    private static void tickLevel0(ServerLevel level) {
        if (level.players().isEmpty()) return;
        Level0Layout layout = NoclipHandler.layout(level);
        for (ServerPlayer player : List.copyOf(level.players())) {
            if (player.isSpectator() || !player.isAlive()) continue;
            int cx = cell(player.getBlockX()), cz = cell(player.getBlockZ());
            Level0Layout.Zone zone = layout.zone(cx, cz);
            if (zone.type() == Level0Layout.ZoneType.ICY && layout.room(cx, cz) == Level0Layout.Room.CUBE) freeze(player);
            if (zone.type() == Level0Layout.ZoneType.REMODELED) {
                if (!ARRIVALS.containsKey(player)) arriveInRemodeled(level, layout, zone, player);
                collapse(level, layout, player);
            } else {
                ARRIVALS.remove(player);
            }
        }
        repair(level, layout);
    }

    /** What a Reality Freshener does: nothing around you collapses, loops or moves for a while. */
    public static boolean stabilise(ServerLevel level, ServerPlayer player) {
        STABLE_UNTIL.put(player, level.getGameTime() + STABLE_TICKS);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(STABLE_RADIUS))) {
            if (mob instanceof Enemy) mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20 * 20, 3));
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY(0.5), player.getZ(), 30, 1.5, 0.8, 1.5, 0.0);
        return true;
    }

    static boolean isStabilised(ServerLevel level, ServerPlayer player) {
        Long until = STABLE_UNTIL.get(player);
        return until != null && level.getGameTime() < until;
    }

    private static SublevelLayout layout(Sublevel sublevel, ServerLevel level) {
        return new SublevelLayout(sublevel, level.getSeed());
    }

    private static int cell(int block) {
        return Math.floorDiv(block, Level0Layout.CELL);
    }

    private static void temperature(ServerLevel level, ServerPlayer player) {
        switch (layout(Sublevel.ZENITH, level).climate(cell(player.getBlockX()), cell(player.getBlockZ()))) {
            // Fire Resistance protects, like it would from a magma block.
            case HOT -> {
                if (level.getGameTime() % 60 == 0) player.hurtServer(level, level.damageSources().hotFloor(), 1.0F);
            }
            case COLD -> freeze(player);
            default -> { }
        }
    }

    /** Slightly faster than players thaw. One piece of leather armour is enough to prevent it. */
    private static void freeze(ServerPlayer player) {
        if (player.canFreeze() && !player.isCreative()) {
            player.setTicksFrozen(Math.min(player.getTicksRequiredToFreeze() + 2, player.getTicksFrozen() + 3));
        }
    }

    private static void pollutedWater(ServerLevel level, ServerPlayer player) {
        if (player.isCreative() || !player.isInWater() || level.getGameTime() % 200 != 0 || player.getRandom().nextInt(4) != 0) return;
        player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 8));
        player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * 15));
    }

    private static void dissolveDrowned(ServerLevel level) {
        for (Drowned drowned : level.getEntities(EntityTypes.DROWNED,
                mob -> mob.entityTags().contains(SublevelChunkGenerator.DROWNED_TAG) && mob.isInWater())) {
            drowned.hurtServer(level, level.damageSources().dryOut(), 3.0F);
            level.sendParticles(ParticleTypes.BUBBLE_POP, drowned.getX(), drowned.getY(0.5), drowned.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
        }
    }

    /** Level 0.2 is as good as new whenever somebody walks in and nobody else is there to have seen it. */
    private static void arriveInRemodeled(ServerLevel level, Level0Layout layout, Level0Layout.Zone zone, ServerPlayer player) {
        boolean occupied = ARRIVALS.keySet().stream().anyMatch(other -> other.level() == level
                && zone.equals(layout.zone(cell(other.getBlockX()), cell(other.getBlockZ()))));
        ARRIVALS.put(player, level.getGameTime());
        if (occupied) return;
        // The ragged edge can reach one cell past the radius.
        int reach = (zone.radius() + 2) * Level0Layout.CELL;
        int x = zone.cx() * Level0Layout.CELL + 4, z = zone.cz() * Level0Layout.CELL + 4;
        for (int cx = x - reach >> 4; cx <= x + reach >> 4; cx++) {
            for (int cz = z - reach >> 4; cz <= z + reach >> 4; cz++) {
                if (level.hasChunk(cx, cz)) REPAIRS.add(new ChunkPos(cx, cz));
            }
        }
    }

    private static void repair(ServerLevel level, Level0Layout layout) {
        for (int i = 0; i < REPAIRS_PER_TICK && !REPAIRS.isEmpty(); i++) {
            ChunkPos chunk = REPAIRS.remove();
            if (!level.hasChunk(chunk.x(), chunk.z())) continue;
            for (int x = chunk.getMinBlockX(); x < chunk.getMinBlockX() + 16; x++) {
                for (int z = chunk.getMinBlockZ(); z < chunk.getMinBlockZ() + 16; z++) {
                    if (layout.zone(cell(x), cell(z)).type() == Level0Layout.ZoneType.REMODELED) repairColumn(level, layout, x, z);
                }
            }
        }
    }

    /** Only fills gaps and removes rubble. Anything that players have built stays. */
    private static void repairColumn(ServerLevel level, Level0Layout layout, int x, int z) {
        BlockState[] column = Level0ChunkGenerator.column(layout, x, z);
        for (int y = FLOOR_Y; y <= CEILING_Y; y++) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState current = level.getBlockState(pos), wanted = column[y];
            boolean missing = current.isAir() && isFragile(wanted);
            boolean rubble = y == FLOOR_Y + 1 && wanted.isAir() && isFragile(current);
            if (missing || rubble) level.setBlock(pos, wanted, Block.UPDATE_CLIENTS);
        }
        BlockPos fallen = new BlockPos(x, Level0ChunkGenerator.BASEMENT_Y + 1, z);
        if (isFragile(level.getBlockState(fallen)) && column[fallen.getY()].isAir()) {
            level.setBlock(fallen, column[fallen.getY()], Block.UPDATE_CLIENTS);
        }
    }

    private static boolean isFragile(BlockState state) {
        return state.is(ModBlocks.DROP_CEILING_TILE) || state.is(ModBlocks.FLUORESCENT_LIGHT)
                || state.is(ModBlocks.PAINTED_WALL) || state.is(ModBlocks.DRY_RED_CARPET);
    }

    private static void collapse(ServerLevel level, Level0Layout layout, ServerPlayer player) {
        long now = level.getGameTime();
        if (now - ARRIVALS.get(player) < COLLAPSE_DELAY || (now + player.getId()) % COLLAPSE_INTERVAL != 0
                || isStabilised(level, player)) return;

        int x = player.getBlockX() + player.getRandom().nextInt(COLLAPSE_RADIUS * 2 + 1) - COLLAPSE_RADIUS;
        int z = player.getBlockZ() + player.getRandom().nextInt(COLLAPSE_RADIUS * 2 + 1) - COLLAPSE_RADIUS;
        // The edge, where the basement ends, always survives.
        if (layout.zone(cell(x), cell(z)).type() != Level0Layout.ZoneType.REMODELED || layout.isZoneEdge(cell(x), cell(z))) return;
        BlockPos floor = new BlockPos(x, FLOOR_Y, z);

        int roll = player.getRandom().nextInt(10);
        if (roll < 5) {
            dropCeiling(level, floor.atY(CEILING_Y));
        } else if (roll < 8) {
            for (int y = CEILING_Y - 1; y > FLOOR_Y + 1; y--) {
                if (level.getBlockState(floor.atY(y)).is(ModBlocks.PAINTED_WALL)) level.destroyBlock(floor.atY(y), false);
            }
        } else if (level.getBlockState(floor).is(ModBlocks.DRY_RED_CARPET) && level.getBlockState(floor.below()).isAir()
                && level.getBlockState(floor.above()).isAir()) {
            FallingBlockEntity.fall(level, floor, level.getBlockState(floor)).disableDrop();
        }
    }

    private static void dropCeiling(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        boolean loose = state.is(ModBlocks.DROP_CEILING_TILE) || state.is(ModBlocks.FLUORESCENT_LIGHT);
        // Never stack rubble, so nobody gets walled in.
        boolean clear = level.getBlockState(pos.below()).isAir()
                && level.getBlockState(pos.atY(FLOOR_Y + 1)).isAir();
        if (!loose || !clear) return;
        FallingBlockEntity tile = FallingBlockEntity.fall(level, pos, state);
        tile.disableDrop();
        tile.setHurtsEntities(0.5F, 4);
        level.sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() - 0.5, pos.getZ() + 0.5, 20, 0.4, 0.3, 0.4, 0.0);
    }

    private SublevelEffects() {}
}
