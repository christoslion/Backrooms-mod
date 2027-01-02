package io.github.backrooms.level0.block;

import io.github.backrooms.level0.world.Slides;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One piece of a closed tube. It goes down to where it faces. Walk into it or use it, and it is a ride down all of the rest. */
public class SlideBlock extends PropBlock {
    public SlideBlock(VoxelShape north, Properties properties) {
        super(north, properties);
    }

    /** Away from whoever builds it, so that they stand at the top. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    /** Sneaking is for people who want to stand on it. */
    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel server && entity instanceof ServerPlayer rider && !rider.isShiftKeyDown() && !rider.isSpectator()) Slides.ride(server, rider, pos);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer rider)) return InteractionResult.SUCCESS;
        return Slides.ride(server, rider, pos) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
    }
}
