package io.github.backrooms.level0.block;

import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.world.ShadyGrey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A wall clock that shows the time in TH3 SH4DY GR3Y, wherever it hangs. At night it glows, and runs backwards. */
public class GreyClockBlock extends PropBlock {
    public static final IntegerProperty HOUR = IntegerProperty.create("hour", 0, 11);
    public static final BooleanProperty NIGHT = BooleanProperty.create("night");

    public GreyClockBlock(VoxelShape shape, Properties properties) {
        super(shape, properties);
        registerDefaultState(defaultBlockState().setValue(HOUR, 0).setValue(NIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HOUR, NIGHT);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState before, boolean moved) {
        super.onPlace(state, level, pos, before, moved);
        if (!before.is(this)) level.scheduleTick(pos, this, 20);
    }

    /** Once a second, and audibly so. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, 20);
        BlockState now = state.setValue(HOUR, ShadyGrey.shown(level.getServer()) / 60).setValue(NIGHT, ShadyGrey.isNight(level.getServer()));
        if (now != state) level.setBlock(pos, now, Block.UPDATE_CLIENTS);
        level.playSound(null, pos, ModSounds.BLOCK_GREY_CLOCK_TICK, SoundSource.BLOCKS, 0.35F, now.getValue(NIGHT) ? 0.8F : 1.0F);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            int shown = ShadyGrey.shown(server.getServer()), hour = shown / 60;
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.grey.clock." + (ShadyGrey.isNight(server.getServer()) ? "night" : "day"),
                    (hour == 0 ? 12 : hour) + ":" + (shown % 60 < 10 ? "0" : "") + shown % 60));
        }
        return InteractionResult.SUCCESS;
    }
}
