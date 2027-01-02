package io.github.backrooms.level0.item;

import io.github.backrooms.level0.block.FlareBlock;
import io.github.backrooms.level0.entity.BackroomsMonster;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.world.Sublevel;
import io.github.backrooms.level0.world.SublevelChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Lands where one looks, up to twenty blocks away, and burns for two minutes. For the first few seconds everything nearby looks at it. */
public class FlareItem extends Item {
    private static final double RANGE = 20.0, DISTRACTS = 28.0;

    public FlareItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        BlockHitResult hit = server.clip(new ClipContext(eye, eye.add(look.scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        BlockPos pos = BlockPos.containing(hit.getLocation().subtract(look.scale(0.3)));
        for (int i = 0; i < 24 && server.getBlockState(pos.below()).getCollisionShape(server, pos.below()).isEmpty(); i++) pos = pos.below();
        // In Level 6 it goes out on the way. It still hisses, and that is heard.
        boolean dark = server.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator && generator.sublevel == Sublevel.LEVEL_6;
        if (dark) {
            server.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 1.4F);
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.lights_out"));
        } else if (!server.getBlockState(pos).canBeReplaced() || !FlareBlock.light(server, pos)) return InteractionResult.FAIL;
        for (double t = 0.1; t < 1.0 && !dark; t += 0.1) {
            Vec3 at = eye.lerp(Vec3.atCenterOf(pos), t);
            server.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
        server.playSound(null, player.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 1.0F, 0.7F);
        // Brighter and louder than any person. Whatever does not fear light goes to have a look.
        for (BackroomsMonster monster : server.getEntitiesOfClass(BackroomsMonster.class, new AABB(pos).inflate(DISTRACTS, 8.0, DISTRACTS))) monster.distract(Vec3.atCenterOf(pos), 20 * 9);
        ItemStack stack = player.getItemInHand(hand);
        if (!player.hasInfiniteMaterials()) stack.shrink(1);
        player.getCooldowns().addCooldown(stack, 15);
        return InteractionResult.SUCCESS_SERVER;
    }
}
