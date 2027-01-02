package io.github.backrooms.level0.block;

import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Mends any tool, weapon or armour with Scrap Metal. It does not look good afterwards, but it works. */
public class RepairBenchBlock extends PropBlock {
    /** One piece of Scrap Metal gives back this much of an item. */
    private static final int SHARE = 5;

    public RepairBenchBlock(VoxelShape north, Properties properties) {
        super(north, properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.isDamaged()) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        int slot = player.getInventory().findSlotMatchingItem(new ItemStack(ModItems.SCRAP_METAL));
        if (slot < 0 && !player.hasInfiniteMaterials()) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.bench.no_scrap"));
            return InteractionResult.SUCCESS;
        }
        if (slot >= 0) player.getInventory().getItem(slot).consume(1, player);
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - Math.max(1, stack.getMaxDamage() / SHARE)));
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6F, 1.2F);
        if (player instanceof ServerPlayer settler) ModTriggers.fire(settler, "used_a_station");
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) player.sendOverlayMessage(Component.translatable("message.backrooms_level0.bench.how"));
        return InteractionResult.SUCCESS;
    }
}
