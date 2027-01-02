package io.github.backrooms.level0.block;

import io.github.backrooms.level0.entity.BackroomsMonster;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Wire and tape across a gap. Holds whatever runs into it for a while, and does not last forever. */
public class BarbedWireBlock extends ShapedBlock {
    private static final Vec3 STUCK = new Vec3(0.18, 0.3, 0.18);

    public BarbedWireBlock(VoxelShape shape, Properties properties) {
        super(shape, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (!(entity instanceof LivingEntity victim)) return;
        victim.makeStuckInBlock(state, STUCK);
        if (!(level instanceof ServerLevel server) || (level.getGameTime() + entity.getId()) % 20 != 0) return;
        if (victim instanceof BackroomsMonster || victim.getKnownMovement().horizontalDistanceSqr() > 1.0E-4) victim.hurtServer(server, level.damageSources().cactus(), 1.0F);
        // The larger it is, the sooner it is through.
        if (victim instanceof BackroomsMonster && level.getRandom().nextFloat() < 0.04F + victim.getBbWidth() * 0.06F) level.destroyBlock(pos, false);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
