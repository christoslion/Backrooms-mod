package io.github.backrooms.level0.block;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.world.Detour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** It works. At Kitty's it knows where its reader was going. Anywhere else it is full of pictures of cats, and sometimes a rumour. */
public class PinkComputerBlock extends PropBlock {
    private static final int PAGES = 6;

    public PinkComputerBlock(VoxelShape north, Properties properties) {
        super(north, properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(player instanceof ServerPlayer reader)) return InteractionResult.SUCCESS;
        level.playSound(null, pos, ModSounds.ITEM_SWITCH, SoundSource.BLOCKS, 0.7F, 1.4F);
        String going = Detour.destination(reader);
        boolean way = going != null && level.getRandom().nextInt(3) != 0;
        reader.sendSystemMessage((way ? Component.translatable("message.backrooms_level0.computer.way", Component.translatable("journal.backrooms_level0." + going))
                : Component.translatable("message.backrooms_level0.computer." + level.getRandom().nextInt(PAGES))).withStyle(ChatFormatting.LIGHT_PURPLE));
        if (!way && level.getRandom().nextInt(6) == 0) Journal.rumour(reader);
        return InteractionResult.SUCCESS_SERVER;
    }
}
