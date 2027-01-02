package io.github.backrooms.level0.block;

import io.github.backrooms.level0.entity.Partygoer;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Use it, and it bursts. Every Partygoer within thirty blocks wants to know who that was. */
public class BalloonBlock extends ShapedBlock {
    private static final double HEARD = 30.0;

    public BalloonBlock(VoxelShape shape, Properties properties) {
        super(shape, properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        server.removeBlock(pos, false);
        Vec3 middle = Vec3.atCenterOf(pos);
        server.sendParticles(ParticleTypes.POOF, middle.x, middle.y, middle.z, 6, 0.1, 0.1, 0.1, 0.05);
        server.playSound(null, pos, ModSounds.BALLOON_POP, SoundSource.BLOCKS, 1.5F, 0.9F + server.getRandom().nextFloat() * 0.3F);
        for (Partygoer host : server.getEntitiesOfClass(Partygoer.class, new AABB(pos).inflate(HEARD, 8.0, HEARD))) host.hear(middle);
        return InteractionResult.SUCCESS_SERVER;
    }
}
