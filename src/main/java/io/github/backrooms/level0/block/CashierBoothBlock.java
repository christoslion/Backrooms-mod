package io.github.backrooms.level0.block;

import java.util.Map;

import io.github.backrooms.level0.casino.Chips;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Changes bottle caps and a few other things into Hotel Chips, and chips back into caps. The house keeps a little. */
public class CashierBoothBlock extends PropBlock {
    /** Chips for one stamped cap, and chips that have to be paid to get one back. */
    private static final int BUY = 5, SELL = 6;
    /** What else the booth accepts, and the chips it gives for one of each. */
    private static final Map<Item, Integer> ALSO = Map.of(ModItems.ALMOND_WATER, 2, ModItems.ROYAL_RATION, 20, ModItems.SUPER_ALMOND_WATER, 30);

    public CashierBoothBlock(VoxelShape north, Properties properties) {
        super(north, properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean chips = stack.is(ModItems.HOTEL_CHIP) || stack.is(ModItems.HIGH_ROLLER_CHIP);
        boolean caps = stack.is(ModItems.STAMPED_BOTTLE_CAP);
        if (!chips && !caps && !ALSO.containsKey(stack.getItem())) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        // Crouching does it all at once.
        boolean all = player.isShiftKeyDown();
        if (chips) {
            int count = all ? Chips.count(player) / SELL : Math.min(1, Chips.count(player) / SELL);
            if (count == 0) {
                player.sendOverlayMessage(Component.translatable("message.backrooms_level0.casino.few", SELL));
                return InteractionResult.SUCCESS;
            }
            Chips.take(player, count * SELL);
            for (int left = count; left > 0; left -= 64) {
                player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.STAMPED_BOTTLE_CAP, Math.min(64, left)), Prediction.SERVER_ONLY);
            }
        } else {
            int count = all ? stack.getCount() : 1, worth = caps ? BUY : ALSO.get(stack.getItem());
            stack.shrink(count);
            Chips.give(player, count * worth);
            if (player instanceof ServerPlayer guest) ModTriggers.fire(guest, "bought_chips");
        }
        level.playSound(null, pos, ModSounds.CASINO_CHIPS, SoundSource.BLOCKS, 0.8F, 1.6F);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) player.sendOverlayMessage(Component.translatable("message.backrooms_level0.casino.rates", BUY, SELL));
        return InteractionResult.SUCCESS;
    }
}
