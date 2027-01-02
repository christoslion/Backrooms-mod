package io.github.backrooms.level0.block;

import io.github.backrooms.level0.player.Places;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Turns raw bottle caps into money. The die belongs to the outposts, and a cap only counts if it was
 * stamped in front of witnesses, so it does nothing anywhere else.
 */
public class CapPressBlock extends PropBlock {
    private static final int BATCH = 8;

    public CapPressBlock(VoxelShape north, Properties properties) {
        super(north, properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (!Places.isOutpost(Places.at(server, pos))) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.press.nobody"));
            return InteractionResult.SUCCESS;
        }
        int slot = player.getInventory().findSlotMatchingItem(new ItemStack(ModItems.RAW_BOTTLE_CAP));
        if (slot < 0) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.press.empty"));
            return InteractionResult.SUCCESS;
        }
        ItemStack raw = player.getInventory().getItem(slot);
        int count = Math.min(BATCH, raw.getCount());
        raw.shrink(count);
        Block.popResourceFromFace(level, pos, Direction.UP, new ItemStack(ModItems.STAMPED_BOTTLE_CAP, count));
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, 1.6F);
        server.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 8, 0.2, 0.1, 0.2, 0.1);
        if (player instanceof ServerPlayer customer) ModTriggers.fire(customer, "stamped_caps");
        return InteractionResult.SUCCESS;
    }
}
