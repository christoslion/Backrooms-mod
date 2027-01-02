package io.github.backrooms.level0.block;

import io.github.backrooms.level0.world.Slides;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One block of a slide. It goes down to where it faces. Use any of them to slide down the rest. */
public class SlideBlock extends PropBlock {
    public SlideBlock(VoxelShape north, Properties properties) {
        super(north, properties);
    }

    /** Away from whoever builds it, so that they stand at the top. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer rider)) return InteractionResult.SUCCESS;
        return Slides.ride(server, rider, pos) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
    }
}
