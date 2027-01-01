package io.github.backrooms.level0.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Fog so thick and bright that it could be a sky. It looks solid. It is not. */
public class FogBankBlock extends Block {
    public FogBankBlock(Properties properties) {
        super(properties);
    }

    /** Only the surface of a bank is ever drawn. */
    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbour, Direction direction) {
        return neighbour.is(this) || super.skipRendering(state, neighbour, direction);
    }
}
