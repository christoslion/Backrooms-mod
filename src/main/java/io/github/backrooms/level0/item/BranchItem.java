package io.github.backrooms.level0.item;

import io.github.backrooms.level0.block.PentagramBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModTriggers;
import io.github.backrooms.level0.world.ShadyGrey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Draws in mud, one line at a time. Lasts for one drawing. What that is good for, only one place knows. */
public class BranchItem extends Item {
    public BranchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos clicked = context.getClickedPos();
        if (context.getLevel().getBlockState(clicked).is(ModBlocks.PENTAGRAM)) clicked = clicked.below();
        if (!context.getLevel().getBlockState(clicked).is(Blocks.MUD)) return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof Player player)) return InteractionResult.SUCCESS;
        BlockPos middle = clicked.above();
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, 0, 1))) if (level.getBlockState(pos).is(ModBlocks.PENTAGRAM)) middle = pos.immutable();
        BlockState state = level.getBlockState(middle);
        if (!PentagramBlock.hasRoom(level, middle)) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.grey.room"));
            return InteractionResult.FAIL;
        }
        boolean here = ShadyGrey.isIn(level);
        if (here && ShadyGrey.isNight(level.getServer())) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.grey.washed"));
            return InteractionResult.FAIL;
        }
        level.playSound(null, middle, SoundEvents.BRUSH_SAND, SoundSource.PLAYERS, 1.0F, 0.7F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), middle.getX() + 0.5, middle.getY() + 0.1, middle.getZ() + 0.5, 16, 0.9, 0.05, 0.9, 0.0);
        player.getCooldowns().addCooldown(context.getItemInHand(), 12);
        context.getItemInHand().hurtAndBreak(1, player, context.getHand());
        int lines = state.is(ModBlocks.PENTAGRAM) ? state.getValue(PentagramBlock.LINES) + 1 : 1;
        if (lines < 5) {
            level.setBlock(middle, ModBlocks.PENTAGRAM.defaultBlockState().setValue(PentagramBlock.LINES, lines), Block.UPDATE_ALL);
        } else if (here) {
            ShadyGrey.open(level, middle);
            if (player instanceof ServerPlayer artist) ModTriggers.fire(artist, "pentagram");
        } else {
            // Anywhere else it is only a drawing.
            level.removeBlock(middle, false);
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.grey.nothing"));
        }
        return InteractionResult.SUCCESS_SERVER;
    }
}
