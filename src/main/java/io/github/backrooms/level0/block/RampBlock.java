package io.github.backrooms.level0.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A quarter of a ramp: four of them in a row climb one block. Faces uphill. */
public class RampBlock extends PropBlock {
    public static final IntegerProperty STEP = IntegerProperty.create("step", 0, 3);

    private static final List<Map<Direction, VoxelShape>> SHAPES = new ArrayList<>();

    static {
        // Two flat treads per block are smooth to walk on and cheap to collide with.
        for (int step = 0; step < 4; step++) {
            SHAPES.add(Shapes.rotateHorizontal(Shapes.or(box(0, 0, 8, 16, step * 4 + 1, 16), box(0, 0, 0, 16, step * 4 + 3, 8))));
        }
    }

    public RampBlock(Properties properties) {
        super(Shapes.block(), properties);
        registerDefaultState(defaultBlockState().setValue(STEP, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STEP);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(STEP)).get(state.getValue(FACING));
    }

    /** Using one on itself, like a repeater, is how builders choose the step. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        level.setBlock(pos, state.cycle(STEP), Block.UPDATE_ALL);
        return InteractionResult.SUCCESS;
    }
}
