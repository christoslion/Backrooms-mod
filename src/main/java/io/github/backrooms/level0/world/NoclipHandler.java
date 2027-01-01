package io.github.backrooms.level0.world;

import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.registry.ModBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/**
 * Ways in: suffocate inside Yellow Wallpaper, or fall out of the bottom of any other dimension.
 * Way out: fall down a pitfall, which returns you to your respawn point.
 */
public final class NoclipHandler {
    private static final int PIT_EXIT_Y = 12;

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            // Copy: teleporting removes players from the level's list.
            for (ServerPlayer player : List.copyOf(level.players())) {
                if (!player.isSpectator() && player.isAlive()) {
                    check(level, player);
                }
            }
        });
    }

    private static void check(ServerLevel level, ServerPlayer player) {
        if (level.dimension().equals(BackroomsMod.LEVEL_0)) {
            if (player.getY() < PIT_EXIT_Y) {
                player.resetFallDistance();
                player.teleport(player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING));
            }
            return;
        }

        boolean inWallpaper = player.isInWall()
                && level.getBlockState(BlockPos.containing(player.getEyePosition())).is(ModBlocks.YELLOW_WALLPAPER);
        if (inWallpaper || player.getY() < level.getMinY() - 16) {
            enter(level, player);
        }
    }

    private static void enter(ServerLevel from, ServerPlayer player) {
        ServerLevel target = from.getServer().getLevel(BackroomsMod.LEVEL_0);
        if (target == null) return;

        // Every cell centre is guaranteed clear and solid underfoot.
        int x = Math.floorDiv(player.getBlockX(), Level0Layout.CELL) * Level0Layout.CELL + 4;
        int z = Math.floorDiv(player.getBlockZ(), Level0Layout.CELL) * Level0Layout.CELL + 4;
        Vec3 arrival = new Vec3(x + 0.5, Level0ChunkGenerator.FLOOR_Y + 1, z + 0.5);

        player.resetFallDistance();
        player.teleport(new TeleportTransition(target, arrival, Vec3.ZERO, player.getYRot(), player.getXRot(),
                TeleportTransition.DO_NOTHING));
    }

    private NoclipHandler() {}
}
