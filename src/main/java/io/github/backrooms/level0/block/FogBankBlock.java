package io.github.backrooms.level0.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Fog so thick and bright that it could be a sky. It looks solid. It is not. */
public class FogBankBlock extends Block {
    /** Whether it gives light. A large bank only needs a few blocks that do. */
    public static final BooleanProperty BRIGHT = BooleanProperty.create("bright");

    public FogBankBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(BRIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BRIGHT);
    }

    /** Only the surface of a bank is ever drawn. */
    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbour, Direction direction) {
        return neighbour.is(this) || super.skipRendering(state, neighbour, direction);
    }
}
