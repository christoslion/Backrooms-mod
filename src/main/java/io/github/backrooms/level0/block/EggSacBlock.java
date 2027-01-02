package io.github.backrooms.level0.block;

import io.github.backrooms.level0.entity.BackroomsMonster;
import io.github.backrooms.level0.entity.EntitySpawner;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Full of Brood. Bursts when somebody brushes against it, or breaks it without care. */
public class EggSacBlock extends ShapedBlock {
    public EggSacBlock(VoxelShape shape, Properties properties) {
        super(shape, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (level instanceof ServerLevel server && entity instanceof Player player && !player.isSpectator() && !player.isShiftKeyDown()) burst(server, pos, player);
    }

    /** Crouching, they can be taken down without waking anything. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server && !player.isShiftKeyDown() && !player.isCreative()) hatch(server, pos, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    private static void burst(ServerLevel level, BlockPos pos, Player player) {
        level.destroyBlock(pos, false);
        hatch(level, pos, player);
    }

    private static void hatch(ServerLevel level, BlockPos pos, Player player) {
        Journal.hazard(player, "egg_sacs");
        level.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 1.0F, 0.6F);
        for (int i = 0; i < 3; i++) {
            BackroomsMonster brood = EntitySpawner.spawn(level, ModEntities.BROOD, pos);
            if (brood != null) brood.setTarget(player);
        }
    }
}
