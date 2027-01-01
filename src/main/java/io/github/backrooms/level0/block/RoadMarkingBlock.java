package io.github.backrooms.level0.block;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Paint on the floor. Arrows point where it faces. Right-click changes the symbol. */
public class RoadMarkingBlock extends PropBlock {
    public enum Kind implements StringRepresentable {
        LINE, ARROW, TWO_WAY, WORN_ARROW, BLUE_ARROW;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Kind> KIND = EnumProperty.create("kind", Kind.class);

    public RoadMarkingBlock(Properties properties) {
        super(box(0, 0, 0, 16, 0.25, 16), properties);
        registerDefaultState(defaultBlockState().setValue(KIND, Kind.LINE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(KIND);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        level.setBlock(pos, state.cycle(KIND), Block.UPDATE_ALL);
        return InteractionResult.SUCCESS;
    }
}
