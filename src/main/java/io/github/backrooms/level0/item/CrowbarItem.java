package io.github.backrooms.level0.item;

import io.github.backrooms.level0.block.CarBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Opens locked iron doors, and gets some scrap out of containers that have nothing else left in them. */
public class CrowbarItem extends Item {
    public CrowbarItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        boolean door = state.is(Blocks.IRON_DOOR), container = state.getBlock() instanceof SearchableBlock && state.getValue(SearchableBlock.SEARCHED);
        if (!door && !container) return InteractionResult.PASS;
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        ItemStack stack = context.getItemInHand();
        if (door) {
            ((DoorBlock) state.getBlock()).setOpen(context.getPlayer(), level, state, pos, !state.getValue(DoorBlock.OPEN));
            level.playSound(null, pos, SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.BLOCKS, 0.6F, 1.3F);
        } else {
            level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.4F, 1.5F);
            Block.popResource(level, pos.above(), new ItemStack(ModItems.SCRAP_METAL, 1 + level.getRandom().nextInt(2)));
            server.destroyBlock(pos, !(state.getBlock() instanceof CarBlock), context.getPlayer());
        }
        if (context.getPlayer() != null) stack.hurtAndBreak(1, context.getPlayer(), EquipmentSlot.MAINHAND);
        return InteractionResult.SUCCESS_SERVER;
    }
}
