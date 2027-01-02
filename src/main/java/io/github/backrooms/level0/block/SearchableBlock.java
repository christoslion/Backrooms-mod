package io.github.backrooms.level0.block;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.entity.ArgosSentinel;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Places;
import io.github.backrooms.level0.world.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Can be searched once. Only the world generator places unsearched ones, so picking one up and
 * putting it down again gives nothing. Needs no block entity. The loot table is
 * "search/(block)/(place)", "search/(block)/(dimension)", or "search/(block)" where a level has none of its own.
 */
public class SearchableBlock extends PropBlock {
    public static final BooleanProperty SEARCHED = BooleanProperty.create("searched");

    private final String table;
    private final SoundEvent sound;

    public SearchableBlock(VoxelShape north, String table, SoundEvent sound, Properties properties) {
        super(north, properties);
        this.table = table;
        this.sound = sound;
        registerDefaultState(defaultBlockState().setValue(SEARCHED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SEARCHED);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (state.getValue(SEARCHED)) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.empty"));
            return InteractionResult.SUCCESS;
        }
        markSearched(state, level, pos);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.8F, 0.8F + level.getRandom().nextFloat() * 0.3F);
        LootParams params = new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player).create(LootContextParamSets.CHEST);
        if (player instanceof ServerPlayer finder && !finder.isCreative()) ArgosSentinel.offend(finder);
        boolean found = false;
        for (ItemStack stack : lootTable(server, pos, table(state)).getRandomItems(params)) {
            if (stack.isEmpty()) continue;
            if (player instanceof ServerPlayer finder) Journal.loot(finder, stack);
            Block.popResourceFromFace(level, pos, state.getValue(FACING), stack);
            found = true;
        }
        if (!found) player.sendOverlayMessage(Component.translatable("message.backrooms_level0.empty"));
        return InteractionResult.SUCCESS;
    }

    protected void markSearched(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(SEARCHED, true), Block.UPDATE_ALL);
    }

    /** Which loot table to use, for blocks that hold different things in different places. */
    protected String table(BlockState state) {
        return table;
    }

    private static LootTable lootTable(ServerLevel level, BlockPos pos, String table) {
        // Some places are only a part of a dimension, and have things of their own all the same.
        Feature place = Places.at(level, pos);
        LootTable here = place == null ? LootTable.EMPTY : find(level, "search/" + table + "/" + place.id);
        if (here != LootTable.EMPTY) return here;
        LootTable own = find(level, "search/" + table + "/" + level.dimension().identifier().getPath());
        return own != LootTable.EMPTY ? own : find(level, "search/" + table);
    }

    private static LootTable find(ServerLevel level, String path) {
        return level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, BackroomsMod.id(path)));
    }
}
