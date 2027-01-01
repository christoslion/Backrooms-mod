package io.github.backrooms.level0.block;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.world.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A computer that is somehow still on. Reading it hints at a way nobody has taken, and then it dies. */
public class TerminalBlock extends PropBlock {
    public TerminalBlock(VoxelShape north, Properties properties) {
        super(north, properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(player instanceof ServerPlayer reader)) return InteractionResult.SUCCESS;
        Feature from = Journal.rumour(reader);
        reader.sendOverlayMessage(from == null ? Component.translatable("message.backrooms_level0.rumour.none")
                : Component.translatable("message.backrooms_level0.rumour.terminal", Component.translatable("journal.backrooms_level0." + from.id)));
        level.setBlock(pos, ModBlocks.DEAD_MONITOR.defaultBlockState().setValue(FACING, state.getValue(FACING)), Block.UPDATE_ALL);
        level.playSound(null, pos, ModSounds.ITEM_SWITCH, SoundSource.BLOCKS, 1.0F, 0.5F);
        return InteractionResult.SUCCESS_SERVER;
    }
}
