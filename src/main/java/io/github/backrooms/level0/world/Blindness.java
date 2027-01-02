package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.entity.BackroomsMonster;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModComponents;
import io.github.backrooms.level0.registry.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Level 6. Nothing glows in here, for anybody. What is left is to listen: steps come back from walls, late in a room and
 * at once in a corridor, things click when they are close, pipes clank where there is space, and waves mark the way on.
 */
public final class Blindness {
    private static final int REACH = 9, FAR = 16;
    /** What each player will hear again in a moment. */
    private record Echo(long due, SoundEvent sound, Vec3 at, float volume, float pitch) {}

    private static final Map<ServerPlayer, List<Echo>> ECHOES = new WeakHashMap<>();
    private static final Map<ServerPlayer, Vec3> LAST = new WeakHashMap<>();

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.players().isEmpty() || !(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator) || generator.sublevel != Sublevel.LEVEL_6) return;
            long time = level.getGameTime();
            for (ServerPlayer player : List.copyOf(level.players())) {
                if (player.isSpectator() || !player.isAlive()) continue;
                if ((time + player.getId()) % 4 == 0) extinguish(level, player);
                replay(player, time);
                if ((time + player.getId()) % 9 == 0) listen(level, player, time);
                if ((time + player.getId()) % 20 == 0) guide(level, generator.realm(), player);
            }
        });
    }

    // ------------------------------------------------------------------ no light

    private static void extinguish(ServerLevel level, ServerPlayer player) {
        boolean went = false;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.has(ModComponents.LIT)) continue;
            stack.remove(ModComponents.LIT);
            went = true;
        }
        if (player.hasEffect(MobEffects.NIGHT_VISION)) {
            player.removeEffect(MobEffects.NIGHT_VISION);
            went = true;
        }
        for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-REACH, -5, -REACH), player.blockPosition().offset(REACH, 6, REACH))) {
            BlockState state = level.getBlockState(pos);
            if (state.getLightEmission() == 0 || state.getBlock() instanceof ThresholdBlock) continue;
            putOut(level, pos.immutable(), state);
            went = true;
        }
        if (!went) return;
        Journal.hazard(player, "lights_out");
        level.playSound(null, player.blockPosition(), SoundEvents.CANDLE_EXTINGUISH, SoundSource.AMBIENT, 1.0F, 0.6F);
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.lights_out"));
    }

    /** Switched off where there is a switch. Everything else falls off the wall, or goes cold. */
    static void putOut(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), Block.UPDATE_ALL);
            if (level.getBlockState(pos).getLightEmission() == 0) return;
        }
        if (!state.getFluidState().isEmpty() && !state.hasProperty(BlockStateProperties.WATERLOGGED)) level.setBlock(pos, Blocks.BASALT.defaultBlockState(), Block.UPDATE_ALL);
        else if (state.is(ModBlocks.GLOW) || state.getDestroySpeed(level, pos) < 0.0F) level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        else level.destroyBlock(pos, true);
    }

    // ------------------------------------------------------------------ what there is instead

    private static void replay(ServerPlayer player, long time) {
        List<Echo> echoes = ECHOES.get(player);
        if (echoes == null) return;
        echoes.removeIf(echo -> {
            if (echo.due > time) return false;
            hear(player, echo.sound, echo.at, echo.volume, echo.pitch);
            return true;
        });
    }

    /** Blocks until there is something solid in this direction. */
    private static double space(ServerLevel level, ServerPlayer player, Vec3 way, double most) {
        Vec3 eye = player.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(way.scale(most)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS ? most : hit.getLocation().distanceTo(eye);
    }

    private static void listen(ServerLevel level, ServerPlayer player, long time) {
        Vec3 before = LAST.put(player, player.position()), eye = player.getEyePosition();
        boolean walks = before != null && before.distanceToSqr(player.position()) > 0.2 && player.onGround();
        // Whatever stands right in front of somebody, or is about to.
        Vec3 look = player.getLookAngle(), ahead = new Vec3(look.x, 0.0, look.z).normalize();
        double wall = space(level, player, ahead, 3.5);
        if (wall < 3.5 && (walks || (time / 9) % 3 == 0)) hear(player, ModSounds.CLICK, eye.add(ahead.scale(wall)), (float) (0.55 - wall * 0.12), (float) (1.7 - wall * 0.25));
        for (BackroomsMonster monster : level.getEntitiesOfClass(BackroomsMonster.class, player.getBoundingBox().inflate(11.0, 4.0, 11.0))) {
            double distance = monster.distanceTo(player);
            // Lower than a wall, and it moves.
            if (player.getRandom().nextInt(Math.max(1, (int) (distance / 3.0))) == 0) hear(player, ModSounds.CLICK, monster.getEyePosition(), (float) (0.8 - distance * 0.05), 0.55F);
        }
        if (!walks || player.isShiftKeyDown()) return;
        double sum = 0.0, most = 0.0;
        Vec3 farthest = ahead;
        for (int k = 0; k < 8; k++) {
            Vec3 way = new Vec3(Math.cos(k * Math.PI / 4.0), 0.0, Math.sin(k * Math.PI / 4.0));
            double space = space(level, player, way, FAR);
            sum += Math.min(space, 9.0);
            if (space > most) {
                most = space;
                farthest = way;
            }
        }
        List<Echo> echoes = ECHOES.computeIfAbsent(player, key -> new ArrayList<>());
        if (sum / 8.0 > 4.2) {
            // A room: late, low, and from the far side of it.
            echoes.add(new Echo(time + 5 + (int) (most / 3.0), ModSounds.PLAYER_FOOTSTEP, eye.add(farthest.scale(most * 0.8)), 0.5F, 0.62F));
            echoes.add(new Echo(time + 10 + (int) (most / 2.0), ModSounds.PLAYER_FOOTSTEP, eye.subtract(farthest.scale(3.0)), 0.25F, 0.5F));
        } else {
            // A corridor: at once, and from both ends of it.
            echoes.add(new Echo(time + 2, ModSounds.PLAYER_FOOTSTEP, eye.add(farthest.scale(Math.min(most, 6.0))), 0.35F, 1.35F));
        }
    }

    /** Pipes, wherever there is a floor to stand on, and the sound of waves from the way on. */
    private static void guide(ServerLevel level, Realm realm, ServerPlayer player) {
        RandomSource random = player.getRandom();
        int cx = Math.floorDiv(player.getBlockX(), Realm.SITE), cz = Math.floorDiv(player.getBlockZ(), Realm.SITE);
        if (random.nextInt(7) == 0) {
            int a = cx + random.nextInt(5) - 2, b = cz + random.nextInt(5) - 2;
            for (Realm.Spot spot : realm.stands(a, b)) {
                if (Math.abs(spot.y() - player.getBlockY()) > 5 || a == cx && b == cz) continue;
                hear(player, ModSounds.CLANK, new Vec3(spot.x() + 0.5, spot.y() + 2.5, spot.z() + 0.5), 1.6F, 0.8F + random.nextFloat() * 0.3F);
                break;
            }
        }
        if (level.getGameTime() / 20 % 5 != player.getId() % 5) return;
        int[] main = realm.mainNear(cx, cz);
        if (main == null) return;
        Vec3 way = new Vec3(main[0] * Realm.SITE + 8.5 - player.getX(), 0.0, main[1] * Realm.SITE + 8.5 - player.getZ());
        double distance = way.length();
        if (distance < 6.0) return;
        Vec3 from = player.position().add(way.scale(10.0 / distance));
        hear(player, ModSounds.WAVES, new Vec3(from.x, player.getEyeY(), from.z), (float) Math.clamp(1.1 - distance / 400.0, 0.12, 1.0), 1.0F);
    }

    private static void hear(ServerPlayer player, SoundEvent sound, Vec3 at, float volume, float pitch) {
        if (volume <= 0.02F) return;
        player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.AMBIENT,
                at.x, at.y, at.z, volume, pitch, player.getRandom().nextLong()));
    }

    private Blindness() {}
}
