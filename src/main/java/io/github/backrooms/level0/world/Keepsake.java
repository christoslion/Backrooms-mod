package io.github.backrooms.level0.world;

import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.registry.Act2Blocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

/**
 * Patches, the plush octopus upstairs at Kitty's. There is one in each world, and {@link WorldRecords} remembers that it has been
 * put there. So it is not part of how the house is built: that could happen twice. It means nothing to Kitty.
 */
public final class Keepsake {
    private static final String PLACED = "keepsake/patches";
    /** In the bedroom, by the window between the lamp and the wardrobe. The others are for houses in which something stands there. */
    private static final BlockPos[] SPOTS = {new BlockPos(-7, 31, -8), new BlockPos(-8, 31, -8), new BlockPos(-6, 31, -8), new BlockPos(-6, 31, -6), new BlockPos(-10, 31, -7)};

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (!level.players().isEmpty() && level.getGameTime() % 20 == 0 && Detour.isIn(level, Sublevel.KITTYS_HOUSE)) place(level);
        });
    }

    /** As soon as somebody is there. Does nothing the second time, even if the house has been built anew. */
    static void place(ServerLevel level) {
        WorldRecords records = WorldRecords.of(level.getServer());
        if (records.tally(PLACED) > 0) return;
        for (BlockPos pos : SPOTS) {
            if (!level.isLoaded(pos) || !level.getBlockState(pos).isAir() || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) continue;
            records.tally(PLACED, 1);
            level.setBlock(pos, Act2Blocks.PATCHES_PLUSH.defaultBlockState().setValue(PropBlock.FACING, Direction.SOUTH), Block.UPDATE_ALL);
            return;
        }
    }

    private Keepsake() {}
}
