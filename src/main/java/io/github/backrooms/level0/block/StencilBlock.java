package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Concrete with a faded sector sign, such as B2: a letter for the area, and a number for the floor. */
public class StencilBlock extends Block {
    public static final IntegerProperty LETTER = IntegerProperty.create("letter", 0, 3);
    public static final IntegerProperty NUMBER = IntegerProperty.create("number", 1, 5);

    public StencilBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LETTER, 0).setValue(NUMBER, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LETTER, NUMBER);
    }

    /** Right-click for the next number, crouching for the next letter. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        level.setBlock(pos, state.cycle(player.isShiftKeyDown() ? LETTER : NUMBER), Block.UPDATE_ALL);
        return InteractionResult.SUCCESS;
    }
}
