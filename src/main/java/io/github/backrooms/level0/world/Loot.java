package io.github.backrooms.level0.world;

import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Places furniture that has a block entity, which only works once a chunk is being decorated. */
final class Loot {
    static void place(WorldGenLevel level, BlockPos pos, BlockState state, String table) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(level, level.getRandom(), pos,
                ResourceKey.create(Registries.LOOT_TABLE, BackroomsMod.id("chests/" + table)));
    }

    private Loot() {}
}
