package io.github.backrooms.level0.block;

import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A door plate with a name on it. Whoever puts a hand on it wakes up next to it after dying, as long as it stands. */
public class HomeMarkerBlock extends PropBlock {
    public HomeMarkerBlock(VoxelShape north, Properties properties) {
        super(north, properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(player instanceof ServerPlayer settler)) return InteractionResult.SUCCESS;
        settler.setRespawnPosition(home(level, pos, state), false);
        settler.sendOverlayMessage(Component.translatable("message.backrooms_level0.home.set"));
        level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 0.7F, 1.3F);
        ModTriggers.fire(settler, "came_home");
        return InteractionResult.SUCCESS;
    }

    private static ServerPlayer.RespawnConfig home(Level level, BlockPos pos, BlockState state) {
        BlockPos front = pos.relative(state.getValue(FACING));
        return new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(level.dimension(), front, state.getValue(FACING).toYRot(), 0.0F), true);
    }

    /** Without the plate it is just another place. */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        ServerPlayer.RespawnConfig home = home(level, pos, state);
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            if (player.getRespawnConfig() != null && player.getRespawnConfig().isSamePosition(home)) player.setRespawnPosition(null, false);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
    }
}
