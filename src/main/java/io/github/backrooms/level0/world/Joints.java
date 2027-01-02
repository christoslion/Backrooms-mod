package io.github.backrooms.level0.world;

import java.util.Set;

import io.github.backrooms.level0.block.AxisPropBlock;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.RailingBlock;
import io.github.backrooms.level0.block.SecurityGateBlock;
import io.github.backrooms.level0.block.TrimmedBlock;
import io.github.backrooms.level0.registry.Act2Blocks;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * The last step for every chunk. The layouts work on one column at a time and cannot know what will stand next to it, so
 * everything that depends on its neighbours is put right here: walls, fences, railings and gates, and shelves with their backs to the room.
 */
final class Joints {
    private static final Set<Block> SHELVES = Set.of(Act2Blocks.DUSTY_BOOKCASE, Act2Blocks.PANTRY_SHELF, ModBlocks.ARCHIVE_SHELF, ModBlocks.MEDICINE_SHELF);

    private static boolean matters(BlockState state) {
        Block block = state.getBlock();
        return block instanceof CrossCollisionBlock || block instanceof WallBlock || block instanceof RailingBlock || block instanceof SecurityGateBlock || block instanceof TrimmedBlock || SHELVES.contains(block);
    }

    static void finish(WorldGenLevel level, ChunkAccess chunk) {
        LevelChunkSection[] sections = chunk.getSections();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < sections.length; i++) {
            if (!sections[i].maybeHas(Joints::matters)) continue;
            int bottom = chunk.getSectionYFromSectionIndex(i) << 4;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        BlockState state = sections[i].getBlockState(x, y, z);
                        if (!matters(state)) continue;
                        pos.set(chunk.getPos().getMinBlockX() + x, bottom + y, chunk.getPos().getMinBlockZ() + z);
                        BlockState right = joined(level, pos, state);
                        if (right != state) level.setBlock(pos.immutable(), right, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
            }
        }
    }

    private static BlockState joined(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof TrimmedBlock) return TrimmedBlock.trimmed(state, level, pos);
        if (SHELVES.contains(state.getBlock())) return turned(level, pos, state);
        if (state.getBlock() instanceof SecurityGateBlock) {
            boolean alongX = isPost(level, pos.east()) || isPost(level, pos.west());
            return state.setValue(AxisPropBlock.AXIS, alongX ? Direction.Axis.X : Direction.Axis.Z);
        }
        return Block.updateFromNeighbourShapes(state, level, pos);
    }

    private static boolean isPost(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof SecurityGateBlock || state.isCollisionShapeFullBlock(level, pos);
    }

    /** A shelf that nobody can reach looks at the room instead, if there is one. Best of all with something behind it. */
    private static BlockState turned(WorldGenLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(PropBlock.FACING);
        if (isOpen(level, pos.relative(facing))) return state;
        Direction best = null;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!isOpen(level, pos.relative(side))) continue;
            if (best == null || !isOpen(level, pos.relative(side.getOpposite()))) best = side;
        }
        return best == null ? state : state.setValue(PropBlock.FACING, best);
    }

    private static boolean isOpen(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !SHELVES.contains(state.getBlock()) && !state.isCollisionShapeFullBlock(level, pos);
    }

    private Joints() {}
}
