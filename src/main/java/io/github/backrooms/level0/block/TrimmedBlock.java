package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** A wall that knows where the room ends: it has a skirting board at the bottom, and an edge under the ceiling. */
public class TrimmedBlock extends Block {
    public enum Trim implements StringRepresentable {
        NONE("none"), BASE("base"), CROWN("crown"), BOTH("both");

        private final String name;

        Trim(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<Trim> TRIM = EnumProperty.create("trim", Trim.class);

    public TrimmedBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TRIM, Trim.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRIM);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return trimmed(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos neighbour, BlockState other, RandomSource random) {
        return trimmed(state, level, pos);
    }

    /** Looks for a floor and a ceiling next to it, on any side on which there is room to stand. */
    public static BlockState trimmed(BlockState state, BlockGetter level, BlockPos pos) {
        boolean base = false, crown = false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos next = pos.relative(side);
            if (level.getBlockState(next).isCollisionShapeFullBlock(level, next)) continue;
            base |= level.getBlockState(next.below()).isCollisionShapeFullBlock(level, next.below());
            crown |= level.getBlockState(next.above()).isCollisionShapeFullBlock(level, next.above());
        }
        return state.setValue(TRIM, base ? crown ? Trim.BOTH : Trim.BASE : crown ? Trim.CROWN : Trim.NONE);
    }
}
