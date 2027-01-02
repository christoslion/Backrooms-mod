package io.github.backrooms.level0.block;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Takes a stamped cap and drops something to eat. Holds only a few snacks, and somebody fills it up again when nobody looks. */
public class SnackMachineBlock extends PropBlock {
    public static final int FULL = 4;
    public static final IntegerProperty STOCK = IntegerProperty.create("stock", 0, FULL);
    /** With about one random tick a minute, one more snack every seven minutes. */
    private static final int REFILL_ODDS = 6;

    public SnackMachineBlock(VoxelShape north, Properties properties) {
        super(north, properties);
        registerDefaultState(defaultBlockState().setValue(STOCK, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STOCK);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.STAMPED_BOTTLE_CAP)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (state.getValue(STOCK) == 0) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.snacks.sold_out"));
            return InteractionResult.SUCCESS;
        }
        stack.consume(1, player);
        level.setBlock(pos, state.setValue(STOCK, state.getValue(STOCK) - 1), Block.UPDATE_ALL);
        level.playSound(null, pos, ModSounds.CASINO_CHIPS, SoundSource.BLOCKS, 0.7F, 0.8F);
        level.playSound(null, pos, SoundEvents.DISPENSER_DISPENSE, SoundSource.BLOCKS, 0.7F, 0.7F);
        LootParams params = new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).create(LootContextParamSets.CHEST);
        var table = server.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, BackroomsMod.id("vending/snacks")));
        for (ItemStack snack : table.getRandomItems(params)) {
            if (player instanceof ServerPlayer customer) Journal.loot(customer, snack);
            Block.popResourceFromFace(level, pos, state.getValue(FACING), snack);
        }
        if (player instanceof ServerPlayer customer) ModTriggers.fire(customer, "bought_a_snack");
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(state.getValue(STOCK) == 0 ? Component.translatable("message.backrooms_level0.snacks.sold_out")
                    : Component.translatable("message.backrooms_level0.snacks.price", state.getValue(STOCK)));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STOCK) < FULL && random.nextInt(REFILL_ODDS) == 0) level.setBlock(pos, state.setValue(STOCK, state.getValue(STOCK) + 1), Block.UPDATE_ALL);
    }
}
