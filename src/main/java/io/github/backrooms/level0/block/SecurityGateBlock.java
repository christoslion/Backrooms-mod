package io.github.backrooms.level0.block;

import io.github.backrooms.level0.entity.BackroomsMonster;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A row of light beams between two posts. People walk through. Creatures run into it as if it were a wall. */
public class SecurityGateBlock extends AxisPropBlock {
    public SecurityGateBlock(Properties properties) {
        super(Shapes.block(), properties);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean creature = context instanceof EntityCollisionContext body && body.getEntity() instanceof BackroomsMonster;
        return creature ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
