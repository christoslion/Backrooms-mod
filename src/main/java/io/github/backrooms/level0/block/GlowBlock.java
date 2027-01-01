package io.github.backrooms.level0.block;

import java.util.HashMap;
import java.util.Map;

import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Lit air: where the beam of a {@link io.github.backrooms.level0.item.TorchItem} lands. Turns back by itself. */
public class GlowBlock extends AirBlock {
    public static final IntegerProperty LIGHT = BlockStateProperties.LEVEL;
    private static final int LIFETIME = 5;

    private static final Map<GlobalPos, Long> REFRESHED = new HashMap<>();

    public GlowBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIGHT, 12));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIGHT);
    }

    public static void place(ServerLevel level, BlockPos pos, int light) {
        BlockState state = level.getBlockState(pos);
        if (!state.isAir()) return;
        REFRESHED.put(GlobalPos.of(level.dimension(), pos.immutable()), level.getGameTime());
        if (state.is(ModBlocks.GLOW) && state.getValue(LIGHT) >= light) return;
        level.setBlock(pos, ModBlocks.GLOW.defaultBlockState().setValue(LIGHT, light), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, ModBlocks.GLOW, LIFETIME);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        GlobalPos key = GlobalPos.of(level.dimension(), pos.immutable());
        long age = level.getGameTime() - REFRESHED.getOrDefault(key, 0L);
        if (age >= 0 && age < LIFETIME) {
            level.scheduleTick(pos, this, LIFETIME);
        } else {
            REFRESHED.remove(key);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
