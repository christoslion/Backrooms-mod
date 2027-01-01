package io.github.backrooms.level0.world;

import java.util.List;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/**
 * Every way of moving between levels.
 *
 * Into Level 0: suffocate inside Yellow Wallpaper, be unlucky while suffocating in anything else in
 * the Overworld, or fall out of the bottom of any dimension outside the Backrooms.
 * Between levels: step into a doorway ({@link ThresholdBlock}), or into the middle of a red room.
 * Out: fall down a pitfall, or find the grate staircase in Level 0.5. Both lead to your respawn point.
 */
public final class NoclipHandler {
    private static final int PIT_EXIT_Y = 12;
    /** Checked once a second while suffocating, so most people slip through before they die. */
    private static final int NOCLIP_ODDS = 5;
    /** Chance of being let out of the Red Rooms, rolled when the loop closes. */
    private static final int RED_EXIT_ODDS = 6;
    /** Level 0.2 is pristine on every visit because every visit is this far from the last one. */
    private static final int REMODEL_SPACING = 1 << 16;
    private static final int REMODEL_VISITS = 64;
    /** Given to players who have gone far enough into Level 0.7 to be able to retrace their steps. */
    private static final String STRAYED_TAG = "backrooms_level0.strayed";
    private static final double STRAY_DISTANCE = 24.0;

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
        boolean level0 = level.dimension().equals(BackroomsMod.LEVEL_0);
        Sublevel sublevel = level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator
                ? generator.sublevel : null;

        if (!level0 && sublevel == null) {
            checkOutside(level, player);
            return;
        }
        if (player.getY() < PIT_EXIT_Y) {
            leave(player);
            return;
        }

        BlockState feet = level.getBlockState(player.blockPosition());
        if (feet.is(ModBlocks.THRESHOLD)) {
            ThresholdBlock.Target target = feet.getValue(ThresholdBlock.TARGET);
            if (target == ThresholdBlock.Target.OUTSIDE) {
                leave(player);
            } else if (target.sublevel != null) {
                enterSublevel(level, player, target.sublevel);
            } else {
                enterLevel0(level, player);
            }
        } else if (level0) {
            checkRedRoom(level, player);
        } else if (sublevel == Sublevel.RED_ROOMS) {
            closeLoop(level, player);
        } else if (sublevel == Sublevel.REMINISCENCE) {
            checkRetraced(level, player);
        }
    }

    private static void checkOutside(ServerLevel level, ServerPlayer player) {
        boolean noclip = player.getY() < level.getMinY() - 16;
        if (!noclip && player.isInWall()) {
            noclip = level.getBlockState(BlockPos.containing(player.getEyePosition())).is(ModBlocks.YELLOW_WALLPAPER)
                    || level.dimension().equals(Level.OVERWORLD) && player.tickCount % 20 == 0
                            && player.getRandom().nextInt(NOCLIP_ODDS) == 0;
        }
        if (noclip) enterLevel0(level, player);
    }

    private static void checkRedRoom(ServerLevel level, ServerPlayer player) {
        int x = player.getBlockX(), z = player.getBlockZ();
        int lx = Math.floorMod(x, Level0Layout.CELL), lz = Math.floorMod(z, Level0Layout.CELL);
        // The doorways still show yellow; only going right inside is a mistake.
        if (lx < 3 || lx > 5 || lz < 3 || lz > 5) return;
        Level0Layout layout = new Level0Layout(level.getSeed());
        if (layout.room(cell(x), cell(z)) == Level0Layout.Room.RED) {
            enterSublevel(level, player, Sublevel.RED_ROOMS);
        }
    }

    private static void closeLoop(ServerLevel level, ServerPlayer player) {
        int shift = RedRoomsLayout.wrap(player.getX());
        if (shift == 0) return;
        if (player.getRandom().nextInt(RED_EXIT_ODDS) == 0) {
            enterLevel0(level, player);
        } else {
            player.teleportRelative(shift, 0.0, 0.0);
        }
    }

    private static void checkRetraced(ServerLevel level, ServerPlayer player) {
        int[] home = new SublevelLayout(Sublevel.REMINISCENCE, level.getSeed())
                .arrivalCell(cell(player.getBlockX()), cell(player.getBlockZ()));
        double dx = player.getX() - centre(home[0]), dz = player.getZ() - centre(home[1]);
        double distance = Math.max(Math.abs(dx), Math.abs(dz));
        if (distance > STRAY_DISTANCE) {
            player.addTag(STRAYED_TAG);
        } else if (distance < 1.5 && player.removeTag(STRAYED_TAG)) {
            enterLevel0(level, player);
        }
    }

    /** Puts the player in a safe Level 0 room at their current x and z. */
    private static void enterLevel0(ServerLevel from, ServerPlayer player) {
        ServerLevel target = from.getServer().getLevel(BackroomsMod.LEVEL_0);
        if (target == null) return;
        int x = player.getBlockX(), z = player.getBlockZ();
        if (from.dimension().equals(BackroomsMod.dimension(Sublevel.REMODELED))) {
            z = Math.floorMod(z + REMODEL_SPACING / 2, REMODEL_SPACING) - REMODEL_SPACING / 2;
        }
        int[] cell = new Level0Layout(target.getSeed()).safeCell(cell(x), cell(z));
        send(player, target, centre(cell[0]), centre(cell[1]), player.getYRot());
    }

    private static void enterSublevel(ServerLevel from, ServerPlayer player, Sublevel sublevel) {
        ServerLevel target = from.getServer().getLevel(BackroomsMod.dimension(sublevel));
        if (target == null) return;
        int x = player.getBlockX(), z = player.getBlockZ();

        if (sublevel == Sublevel.RED_ROOMS) {
            int pocket = Math.floorDiv(x, RedRoomsLayout.POCKET) * RedRoomsLayout.POCKET;
            int lane = Math.floorDiv(z, RedRoomsLayout.LANE) * RedRoomsLayout.LANE;
            send(player, target, pocket + RedRoomsLayout.PERIOD * 2 + RedRoomsLayout.START_U + 0.5,
                    lane + RedRoomsLayout.START_V + 0.5, player.getYRot());
            return;
        }

        if (sublevel == Sublevel.REMODELED) {
            z += REMODEL_SPACING * (1 + player.getRandom().nextInt(REMODEL_VISITS));
            SublevelEffects.arriveInRemodeled(player);
        }
        player.removeTag(STRAYED_TAG);
        int[] cell = new SublevelLayout(sublevel, target.getSeed()).arrivalCell(cell(x), cell(z));
        send(player, target, centre(cell[0]), centre(cell[1]), player.getYRot());
    }

    private static void leave(ServerPlayer player) {
        player.resetFallDistance();
        player.teleport(player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING));
    }

    private static void send(ServerPlayer player, ServerLevel target, double x, double z, float yRot) {
        // Half a block up, because Level 0.5's floor is half a block higher than the others.
        Vec3 arrival = new Vec3(x, Level0ChunkGenerator.FLOOR_Y + 1.5, z);
        player.resetFallDistance();
        player.teleport(new TeleportTransition(target, arrival, Vec3.ZERO, yRot, player.getXRot(),
                TeleportTransition.DO_NOTHING));
    }

    private static int cell(int block) {
        return Math.floorDiv(block, Level0Layout.CELL);
    }

    private static double centre(int cell) {
        return cell * Level0Layout.CELL + 4.5;
    }

    private NoclipHandler() {}
}
