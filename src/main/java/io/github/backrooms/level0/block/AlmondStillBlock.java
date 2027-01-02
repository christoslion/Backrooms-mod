package io.github.backrooms.level0.block;

import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Drips Almond Water into a tank, one bottle at a time, for as long as it touches water. */
public class AlmondStillBlock extends PropBlock {
    public static final int FULL = 3;
    public static final IntegerProperty BOTTLES = IntegerProperty.create("bottles", 0, FULL);

    public AlmondStillBlock(VoxelShape north, Properties properties) {
        super(north, properties);
        registerDefaultState(defaultBlockState().setValue(BOTTLES, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BOTTLES);
    }

    private static boolean isFed(Level level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (level.getFluidState(pos.relative(side)).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** About one bottle every five minutes. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(BOTTLES) < FULL && random.nextInt(4) == 0 && isFed(level, pos)) level.setBlock(pos, state.setValue(BOTTLES, state.getValue(BOTTLES) + 1), Block.UPDATE_ALL);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.GLASS_BOTTLE) || state.getValue(BOTTLES) == 0) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        stack.consume(1, player);
        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.ALMOND_WATER), Prediction.SERVER_ONLY);
        level.setBlock(pos, state.setValue(BOTTLES, state.getValue(BOTTLES) - 1), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (player instanceof ServerPlayer settler) ModTriggers.fire(settler, "used_a_station");
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) player.sendOverlayMessage(isFed(level, pos) ? Component.translatable("message.backrooms_level0.still.bottles", state.getValue(BOTTLES)) : Component.translatable("message.backrooms_level0.still.dry"));
        return InteractionResult.SUCCESS;
    }
}
