package io.github.backrooms.level0.world;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.backrooms.level0.registry.ModBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.level.block.state.BlockState;

/** What each sublevel does to the people inside it. */
public final class SublevelEffects {
    /** Level 0.2 behaves for this many ticks before it starts coming apart. */
    private static final int COLLAPSE_DELAY = 20 * 20;
    private static final int COLLAPSE_INTERVAL = 12;
    private static final int COLLAPSE_RADIUS = 7;
    private static final int CEILING_Y = SublevelChunkGenerator.FLOOR_Y + 5;

    /** When each player arrived in Level 0.2. Forgotten on logout, which only restarts the delay. */
    private static final Map<ServerPlayer, Long> ARRIVALS = new WeakHashMap<>();

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(SublevelEffects::tick);
    }

    private static void tick(ServerLevel level) {
        if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return;
        Sublevel sublevel = generator.sublevel;
        for (ServerPlayer player : List.copyOf(level.players())) {
            if (player.isSpectator() || !player.isAlive()) continue;
            switch (sublevel) {
                case ZENITH -> temperature(level, player);
                case REMODELED -> collapse(level, player);
                case ICY -> cold(level, player);
                case INFIRMARY -> pollutedWater(level, player);
                default -> { }
            }
        }
        if (sublevel == Sublevel.INFIRMARY && level.getGameTime() % 10 == 0) dissolveDrowned(level);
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

    private static void cold(ServerLevel level, ServerPlayer player) {
        SublevelLayout.Room room = layout(Sublevel.ICY, level).room(cell(player.getBlockX()), cell(player.getBlockZ()));
        if (room == SublevelLayout.Room.CUBE) freeze(player);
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

    private static void collapse(ServerLevel level, ServerPlayer player) {
        long now = level.getGameTime();
        long arrived = ARRIVALS.computeIfAbsent(player, key -> now);
        if (now - arrived < COLLAPSE_DELAY || (now + player.getId()) % COLLAPSE_INTERVAL != 0) return;

        int x = player.getBlockX() + player.getRandom().nextInt(COLLAPSE_RADIUS * 2 + 1) - COLLAPSE_RADIUS;
        int z = player.getBlockZ() + player.getRandom().nextInt(COLLAPSE_RADIUS * 2 + 1) - COLLAPSE_RADIUS;
        // The doorway back to Level 0 always survives.
        if (layout(Sublevel.REMODELED, level).room(cell(x), cell(z)) == SublevelLayout.Room.EXIT) return;
        BlockPos floor = new BlockPos(x, SublevelChunkGenerator.FLOOR_Y, z);

        int roll = player.getRandom().nextInt(10);
        if (roll < 5) {
            dropCeiling(level, floor.atY(CEILING_Y));
        } else if (roll < 8) {
            for (int y = CEILING_Y - 1; y > SublevelChunkGenerator.FLOOR_Y + 1; y--) {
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
                && level.getBlockState(pos.atY(SublevelChunkGenerator.FLOOR_Y + 1)).isAir();
        if (!loose || !clear) return;
        FallingBlockEntity tile = FallingBlockEntity.fall(level, pos, state);
        tile.disableDrop();
        tile.setHurtsEntities(0.5F, 4);
        level.sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() - 0.5, pos.getZ() + 0.5, 20, 0.4, 0.3, 0.4, 0.0);
    }

    /** Called when a player is sent to Level 0.2, so that every visit starts out calm. */
    static void arriveInRemodeled(ServerPlayer player) {
        ARRIVALS.remove(player);
    }

    private SublevelEffects() {}
}
