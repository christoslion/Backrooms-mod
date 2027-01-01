package io.github.backrooms.level0.block;

import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Turning the wheel shuts off every leak nearby for a minute. */
public class ValvePipeBlock extends ConnectingPipeBlock {
    private static final int REACH = 10, MINUTE = 20 * 60;

    public ValvePipeBlock(float width, Properties properties) {
        super(width, PIPES, properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        int count = 0;
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-REACH, -2, -REACH), pos.offset(REACH, 2, REACH))) {
            BlockState leak = server.getBlockState(at);
            if (!(leak.getBlock() instanceof LeakingPipeBlock) || leak.getValue(LeakingPipeBlock.CLOSED)) continue;
            server.setBlock(at, leak.setValue(LeakingPipeBlock.CLOSED, true), Block.UPDATE_CLIENTS);
            server.scheduleTick(at.immutable(), leak.getBlock(), MINUTE);
            count++;
        }
        server.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 0.6F);
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.valve." + (count > 0 ? "closed" : "nothing")));
        if (count > 0 && player instanceof ServerPlayer plumber) ModTriggers.fire(plumber, "closed_valve");
        return InteractionResult.SUCCESS;
    }
}
