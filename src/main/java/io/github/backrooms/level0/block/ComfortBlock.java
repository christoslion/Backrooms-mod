package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

import io.github.backrooms.level0.registry.Act2Blocks;
import io.github.backrooms.level0.registry.ModSounds;

/**
 * Something that makes a fort feel like a home while it is switched on: a boombox or a lamp. What that does is in
 * {@link io.github.backrooms.level0.player.Sanity}.
 */
public class ComfortBlock extends PropBlock {
    public static final BooleanProperty ON = BlockStateProperties.LIT;

    public ComfortBlock(VoxelShape north, Properties properties) {
        super(north, properties);
        registerDefaultState(defaultBlockState().setValue(ON, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ON);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(ON, !state.getValue(ON)), Block.UPDATE_ALL);
            level.playSound(null, pos, ModSounds.ITEM_SWITCH, SoundSource.BLOCKS, 0.7F, state.getValue(ON) ? 0.9F : 1.1F);
        }
        return InteractionResult.SUCCESS;
    }

    /** The music: a few bars at a time, never the same ones twice in a row. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.is(Act2Blocks.BOOMBOX) && state.getValue(ON) && random.nextInt(90) == 0) {
            level.playLocalSound(pos, ModSounds.BLOCK_BOOMBOX, SoundSource.RECORDS, 0.6F, 0.9F + random.nextInt(3) * 0.1F, false);
        }
    }
}
