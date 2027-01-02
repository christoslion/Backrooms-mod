package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.SlideBlock;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

/**
 * Going down a slide, all of it, from wherever it was clicked. The rider sits on something invisible that follows the
 * blocks. Slides may turn corners, and end in whatever is in front of their last block.
 */
public final class Slides {
    private static final String TAG = "backrooms_level0.slide";
    private static final int LONGEST = 400;
    /** Blocks per tick, at first and at most. */
    private static final double SLOW = 0.22, FAST = 0.85;

    private static final class Ride {
        final Display seat;
        final List<Vec3> path;
        double at, speed = SLOW;

        Ride(Display seat, List<Vec3> path) {
            this.seat = seat;
            this.path = path;
        }
    }

    private static final Map<UUID, Ride> RIDES = new HashMap<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(Slides::tick);
        // Seats from a game that was closed in the middle of it.
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity.entityTags().contains(TAG) && RIDES.values().stream().noneMatch(ride -> ride.seat == entity)) entity.discard();
        });
    }

    /** The middle of the surface of each block, and then the place in front of the last one. */
    static List<Vec3> path(ServerLevel level, BlockPos from) {
        List<Vec3> path = new ArrayList<>();
        BlockPos pos = from;
        BlockState state = level.getBlockState(pos);
        while (state.getBlock() instanceof SlideBlock && path.size() < LONGEST) {
            path.add(new Vec3(pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5));
            Direction down = state.getValue(PropBlock.FACING);
            BlockPos below = pos.relative(down).below(), ahead = pos.relative(down);
            BlockState next = level.getBlockState(below);
            if (!(next.getBlock() instanceof SlideBlock)) {
                next = level.getBlockState(ahead);
                below = ahead;
            }
            if (!(next.getBlock() instanceof SlideBlock)) {
                path.add(new Vec3(ahead.getX() + 0.5, pos.getY() + 0.1, ahead.getZ() + 0.5));
                break;
            }
            pos = below;
            state = next;
        }
        return path;
    }

    public static boolean ride(ServerLevel level, ServerPlayer player, BlockPos from) {
        if (RIDES.containsKey(player.getUUID()) || player.isPassenger()) return false;
        List<Vec3> path = path(level, from);
        Display seat = EntityTypes.ITEM_DISPLAY.create(level, EntitySpawnReason.TRIGGERED);
        if (path.size() < 2 || seat == null) return false;
        // Otherwise it would jump from tick to tick, and the rider with it.
        CompoundTag smooth = new CompoundTag();
        smooth.putInt(Display.TAG_POS_ROT_INTERPOLATION_DURATION, 2);
        seat.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), smooth));
        seat.addTag(TAG);
        seat.snapTo(path.getFirst());
        Ride ride = new Ride(seat, path);
        RIDES.put(player.getUUID(), ride);
        level.addFreshEntity(seat);
        player.startRiding(seat, true, true);
        level.playSound(null, from, ModSounds.SLIDE, SoundSource.PLAYERS, 0.9F, 1.0F);
        return true;
    }

    private static void tick(MinecraftServer server) {
        if (RIDES.isEmpty()) return;
        for (Map.Entry<UUID, Ride> entry : Map.copyOf(RIDES).entrySet()) {
            Ride ride = entry.getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || player.getVehicle() != ride.seat || !player.isAlive()) {
                ride.seat.discard();
                RIDES.remove(entry.getKey());
                continue;
            }
            ride.speed = Math.min(FAST, ride.speed + 0.03);
            ride.at += ride.speed;
            player.resetFallDistance();
            int last = ride.path.size() - 1;
            if (ride.at >= last) {
                RIDES.remove(entry.getKey());
                Vec3 end = ride.path.get(last), before = ride.path.get(last - 1);
                player.stopRiding();
                ride.seat.discard();
                player.teleportTo(end.x, end.y, end.z);
                // With a little of the momentum left.
                Vec3 out = new Vec3(end.x - before.x, 0.0, end.z - before.z).normalize().scale(Math.min(0.7, ride.speed));
                player.setDeltaMovement(out.x, 0.12, out.z);
                player.connection.send(new ClientboundSetEntityMotionPacket(player));
                if (last > 4) ModTriggers.fire(player, "slide");
                continue;
            }
            int k = (int) ride.at;
            Vec3 now = ride.path.get(k).lerp(ride.path.get(k + 1), ride.at - k);
            ride.seat.setPos(now.x, now.y - 0.25, now.z);
        }
    }

    private Slides() {}
}
