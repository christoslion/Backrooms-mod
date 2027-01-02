package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Running water, as much as anybody wants: fills buckets and bottles, and puts out whoever is on fire. */
public class SinkBlock extends PropBlock {
    public SinkBlock(VoxelShape north, Properties properties) {
        super(north, properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack filled = stack.is(Items.BUCKET) ? new ItemStack(Items.WATER_BUCKET) : stack.is(Items.GLASS_BOTTLE) ? PotionContents.createItemStack(Items.POTION, Potions.WATER) : ItemStack.EMPTY;
        if (filled.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
        run(server, pos);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        player.clearFire();
        run(server, pos);
        return InteractionResult.SUCCESS_SERVER;
    }

    private static void run(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 0.8F);
        level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.15, 0.05, 0.15, 0.0);
    }
}
