package io.github.backrooms.level0.world;

import java.util.Set;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.registry.ModBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Keeps the doors of a Hub that already exists up to date. An update that adds a dimension opens one of the sealed doors, and so does a
 * game rule that is switched on again. Only looks at doors near a player, and only touches those that still have their symbol.
 */
public final class HubDoors {
    /** Followed by the id of a place. Counted in {@link WorldRecords} when somebody gets there. */
    static final String VISITED = "visited/";
    private static final int INTERVAL = 40, REACH = 5;

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % INTERVAL != 0 || !level.dimension().equals(BackroomsMod.dimension(Sublevel.HUB))) return;
            for (ServerPlayer player : level.players()) refresh(level, player.blockPosition());
        });
    }

    /** Returns how many doors were changed. */
    public static int refresh(ServerLevel level, BlockPos around) {
        if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator) || !HubLayout.isInside(around.getX(), around.getZ())) return 0;
        Set<Feature> features = generator.features();
        int middle = HubLayout.slot(around.getX()), changed = 0;
        for (int slot = Math.max(HubLayout.firstSlot(), middle - REACH); slot <= Math.min(HubLayout.lastSlot(), middle + REACH); slot++) {
            if (update(level, features, slot, true)) changed++;
            if (update(level, features, slot, false)) changed++;
        }
        return changed;
    }

    private static boolean update(ServerLevel level, Set<Feature> features, int slot, boolean north) {
        int x = slot * HubLayout.SPACING, inward = north ? 1 : -1;
        BlockPos beyond = new BlockPos(x, Furniture.STAND, HubLayout.behind(slot, north)), sign = beyond.offset(0, HubBuilder.SIGN - Furniture.STAND, inward);
        if (!level.hasChunkAt(beyond) || !level.hasChunkAt(beyond.offset(1, 0, inward * 2)) || !level.hasChunkAt(beyond.offset(-1, 0, inward * 2))) return false;
        HubLayout.Door door = HubBuilder.door(features, x, north), planned = HubLayout.door(x, north);
        if (planned.isSecret() && features.contains(planned.feature()) && WorldRecords.of(level.getServer()).tally(VISITED + planned.destination().id) > 0) door = planned;
        BlockState now = level.getBlockState(sign), right = HubBuilder.sign(door);
        if (!now.is(ModBlocks.LEVEL_SIGN) || now == right) return false;
        level.setBlock(sign, right, Block.UPDATE_ALL);
        level.setBlock(beyond, HubBuilder.beyond(door), Block.UPDATE_ALL);
        level.setBlock(beyond.above(), HubBuilder.beyond(door), Block.UPDATE_ALL);
        level.setBlock(sign.offset(1, -1, inward), HubBuilder.control(door, north), Block.UPDATE_ALL);
        level.setBlock(sign.offset(-1, 0, inward), HubBuilder.beacon(door, north), Block.UPDATE_ALL);
        return true;
    }

    private HubDoors() {}
}
