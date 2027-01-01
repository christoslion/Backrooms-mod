package io.github.backrooms.level0.item;

import io.github.backrooms.level0.block.TapeBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Marks the clicked face. Clicking an existing mark changes it. */
public class StickyTapeItem extends Item {
    public StickyTapeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos wall = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockPos pos = wall.relative(face);

        BlockState clicked = level.getBlockState(wall);
        if (clicked.is(ModBlocks.TAPE)) {
            pos = wall;
            face = clicked.getValue(TapeBlock.FACING);
            wall = pos.relative(face.getOpposite());
        }
        BlockState current = level.getBlockState(pos);
        BlockState tape = ModBlocks.TAPE.defaultBlockState().setValue(TapeBlock.FACING, face)
                .setValue(TapeBlock.MARK, TapeBlock.markAt(face, wall, context.getClickLocation()));
        boolean free = current.isAir() || current.is(ModBlocks.TAPE);
        if (!free || current == tape || !tape.canSurvive(level, pos)
                || player != null && !player.mayUseItemAt(pos, face, context.getItemInHand())) {
            return InteractionResult.FAIL;
        }

        level.setBlock(pos, tape, Block.UPDATE_ALL);
        level.playSound(player, pos, SoundEvents.PAINTING_PLACE, SoundSource.BLOCKS, 0.8F, 1.6F);
        if (player != null) context.getItemInHand().hurtAndBreak(1, player, context.getHand());
        return InteractionResult.SUCCESS;
    }
}
