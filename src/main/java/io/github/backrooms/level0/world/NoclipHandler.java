package io.github.backrooms.level0.world;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.entity.WindowFigure;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModGameRules;
import io.github.backrooms.level0.registry.ModTriggers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Every way of moving between levels.
 *
 * Into Level 0 (if its game rule is on): suffocate inside Yellow Wallpaper, be unlucky while suffocating in anything else in
 * the Overworld, or fall out of the bottom of any dimension outside the Backrooms.
 * Between levels: step into a doorway ({@link ThresholdBlock}), turn a Level Key, or eat Warpberries.
 * Nowhere: out of a window of Level 4.
 * Out: fall down a pitfall, or through the floor of Level 1.1, or find the grate staircase in Level 0.5. Both lead to your respawn point.
 */
public final class NoclipHandler {
    private static final int PIT_EXIT_Y = 12, STAND = BackroomsChunkGenerator.FLOOR_Y + 1;
    /** Checked once a second while suffocating, so most people slip through before they die. */
    private static final int NOCLIP_ODDS = 5;
    /** Chance of being let out of the Red Rooms, rolled whenever the loop closes. */
    private static final int RED_EXIT_ODDS = 8;
    /** Given to players who have reached the middle of a red zone, until it lets them go. */
    private static final String TRAPPED_TAG = "backrooms_level0.trapped";
    /** Followed by ":x:z", where the player was before entering the Hub. */
    private static final String HUB_TAG = "backrooms_level0.hub";
    /** Given to players who have gone far enough into Level 0.7 to be able to retrace their steps. */
    private static final String STRAYED_TAG = "backrooms_level0.strayed";
    private static final double STRAY_DISTANCE = 24.0;
    /** Ticks after an arrival during which doorways do nothing, so nobody bounces back and forth. */
    private static final int DOORWAY_COOLDOWN = 30;
    /** How far from where they should arrive people are put if that place is blocked, in blocks. */
    private static final int ARRIVAL_REACH = 12;
    private static final Map<ServerPlayer, Long> LAST_DOORWAY = new WeakHashMap<>();
    /** Where a journey counts as having begun, if that is not where the player is. */
    private static final Map<ServerPlayer, int[]> ORIGIN = new WeakHashMap<>();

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
            if (isDeadly(level, sublevel) && !player.isCreative()) {
                // There is no way out through the fog.
                Journal.hazard(player, sublevel == Sublevel.LEVEL_4 ? "fog" : "fall");
                WindowFigure.kill(level, player);
                return;
            }
            Journal.hazard(player, "pitfall");
            leave(player);
            return;
        }

        BlockState feet = level.getBlockState(player.blockPosition());
        if (feet.is(ModBlocks.THRESHOLD)) {
            Long last = LAST_DOORWAY.get(player);
            if (last != null && Math.abs(level.getGameTime() - last) < DOORWAY_COOLDOWN) return;
            ThresholdBlock.Target target = feet.getValue(ThresholdBlock.TARGET);
            if (target == ThresholdBlock.Target.OUTSIDE) leave(player);
            else if (sublevel == Sublevel.LEVEL_RUN) Run.finish(level, player);
            else travel(level, player, target.sublevel);
        } else if (level0) {
            checkRedRooms(level, player);
        } else if (sublevel == Sublevel.REMINISCENCE) {
            checkRetraced(level, player);
        }
    }

    private static boolean isDeadly(ServerLevel level, @Nullable Sublevel sublevel) {
        return sublevel == Sublevel.LEVEL_4 || sublevel != null && sublevel.hasRealm()
                && ((SublevelChunkGenerator) level.getChunkSource().getGenerator()).realm().isVoidDeadly();
    }

    private static void checkOutside(ServerLevel level, ServerPlayer player) {
        if (!isOn(level, null)) return;
        boolean noclip = player.getY() < level.getMinY() - 16;
        if (!noclip && player.isInWall()) {
            noclip = level.getBlockState(BlockPos.containing(player.getEyePosition())).is(ModBlocks.YELLOW_WALLPAPER)
                    || level.dimension().equals(Level.OVERWORLD) && player.tickCount % 20 == 0
                            && player.getRandom().nextInt(NOCLIP_ODDS) == 0;
        }
        if (noclip) travel(level, player, null);
    }

    /** Anyone who has reached the middle of a red zone is moved back, unseen, when they try to leave. */
    private static void checkRedRooms(ServerLevel level, ServerPlayer player) {
        boolean trapped = player.entityTags().contains(TRAPPED_TAG);
        Level0Layout.Zone zone = layout(level).zone(cell(player.getBlockX()), cell(player.getBlockZ()));
        if (zone.type() != Level0Layout.ZoneType.RED) {
            if (trapped) player.removeTag(TRAPPED_TAG);
            return;
        }
        int x = player.getBlockX() - zone.cx() * Level0Layout.CELL, z = player.getBlockZ() - zone.cz() * Level0Layout.CELL;
        if (SublevelEffects.isStabilised(level, player)) {
            player.removeTag(TRAPPED_TAG);
        } else if (!trapped) {
            if (RedRoomsLayout.isCore(x) && RedRoomsLayout.isCore(z)) player.addTag(TRAPPED_TAG);
        } else {
            int dx = RedRoomsLayout.wrap(x), dz = RedRoomsLayout.wrap(z);
            if (dx == 0 && dz == 0) return;
            if (player.getRandom().nextInt(RED_EXIT_ODDS) == 0) {
                // Nothing tells them. From here on, walking away simply works.
                player.removeTag(TRAPPED_TAG);
                ModTriggers.fire(player, "escaped_red_rooms");
            } else {
                player.teleportRelative(dx, 0.0, dz);
                Journal.hazard(player, "loop");
            }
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
            travel(level, player, null);
        }
    }

    private static boolean isOn(ServerLevel level, @Nullable Sublevel sublevel) {
        return level.getGameRules().get(ModGameRules.rule(sublevel == null ? Feature.LEVEL_0 : sublevel.feature));
    }

    static Level0Layout layout(ServerLevel level) {
        return ((Level0ChunkGenerator) level.getChunkSource().getGenerator()).layout();
    }

    /** Takes a player to a sublevel, or to Level 0 for null. Does nothing if that level is switched off. */
    public static boolean travel(ServerLevel from, ServerPlayer player, @Nullable Sublevel sublevel) {
        if (sublevel == Sublevel.LEVEL_RUN) {
            // A doorway from 0.10.0. Nobody gets there on foot any more.
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.run.sealed"));
            return false;
        }
        if (ShadyGrey.isShut(from, player)) return false;
        if (sublevel == Sublevel.KITTYS_HOUSE) {
            // With a key. Then the way on is the way back.
            Sublevel here = from.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator ? generator.sublevel : null;
            return here != Sublevel.KITTYS_HOUSE && Detour.visit(from, player, here == Sublevel.LEVEL_RUN ? null : here);
        }
        return Detour.divert(from, player, sublevel) || transfer(from, player, sublevel);
    }

    /** The same, as if they had started at (x, z). */
    static boolean transferFrom(ServerLevel from, ServerPlayer player, @Nullable Sublevel sublevel, int x, int z) {
        ORIGIN.put(player, new int[] {x, z});
        boolean there = transfer(from, player, sublevel);
        ORIGIN.remove(player);
        return there;
    }

    private static int[] origin(ServerPlayer player) {
        int[] origin = ORIGIN.get(player);
        return origin != null ? origin : new int[] {player.getBlockX(), player.getBlockZ()};
    }

    /** Without any detours. */
    static boolean transfer(ServerLevel from, ServerPlayer player, @Nullable Sublevel sublevel) {
        if (sublevel != null && sublevel.host() != null) return enter(from, player, sublevel, false);
        ServerLevel target = from.getServer().getLevel(sublevel == null ? BackroomsMod.LEVEL_0 : BackroomsMod.dimension(sublevel));
        if (target == null || target == from && target == player.level()) return false;
        if (!isOn(from, sublevel)) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.sealed"));
            return false;
        }

        ShadyGrey.arrive(from.getServer(), sublevel);
        int x = origin(player)[0], z = origin(player)[1];
        if (sublevel == Sublevel.HUB) {
            forgetWayBack(player);
            player.addTag(HUB_TAG + ":" + x + ":" + z);
            send(player, target, 0.5, STAND, HubLayout.MIDDLE + HubLayout.HALF_WIDTH - 0.5, 90.0F);
            return true;
        }
        int[] before = forgetWayBack(player);
        if (from.dimension().equals(BackroomsMod.dimension(Sublevel.HUB)) && before != null) {
            x = before[0];
            z = before[1];
        }
        player.removeTag(STRAYED_TAG);
        player.removeTag(TRAPPED_TAG);
        if (sublevel == null) {
            int[] cell = layout(target).safeCell(cell(x), cell(z));
            send(player, target, centre(cell[0]), STAND, centre(cell[1]), player.getYRot());
        } else {
            BlockPos spot = ((SublevelChunkGenerator) target.getChunkSource().getGenerator()).arrival(x, z);
            send(player, target, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getYRot());
        }
        return true;
    }

    /**
     * What a Level Key does: somewhere safe and random, up to a thousand blocks from where the player would
     * have been, and well away from every doorway that leads back. Otherwise the same as walking in.
     */
    public static boolean turnKey(ServerLevel from, ServerPlayer player, @Nullable Sublevel sublevel) {
        // A key only ever opens the door that is on it, except that Kitty has a hand in everything.
        if (sublevel != null && Detour.divert(from, player, sublevel)) return true;
        if (sublevel != null && sublevel.host() != null) return enter(from, player, sublevel, true);
        ServerLevel target = from.getServer().getLevel(sublevel == null ? BackroomsMod.LEVEL_0 : BackroomsMod.dimension(sublevel));
        if (sublevel == Sublevel.HUB || target == null || target == from || !isOn(from, sublevel)) return travel(from, player, sublevel);
        int[] before = forgetWayBack(player);
        int x = before == null ? player.getBlockX() : before[0], z = before == null ? player.getBlockZ() : before[1];
        player.removeTag(STRAYED_TAG);
        player.removeTag(TRAPPED_TAG);
        BlockPos landing = Landings.random(target, x, z, player.getRandom());
        if (landing == null) return travel(from, player, sublevel);
        send(player, target, landing.getX() + 0.5, landing.getY(), landing.getZ() + 0.5, player.getYRot());
        return true;
    }

    /** Into a level that lies inside another one: to its gate, or to a random place. */
    private static boolean enter(ServerLevel from, ServerPlayer player, Sublevel sublevel, boolean anywhere) {
        ServerLevel target = from.getServer().getLevel(BackroomsMod.dimension(sublevel.host()));
        BlockPos landing = target == null || !isOn(from, sublevel) ? null
                : Landings.zone(target, sublevel, origin(player)[0], origin(player)[1], anywhere ? player.getRandom() : null);
        if (landing == null) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.sealed"));
            return false;
        }
        forgetWayBack(player);
        player.removeTag(STRAYED_TAG);
        player.removeTag(TRAPPED_TAG);
        send(player, target, landing.getX() + 0.5, landing.getY(), landing.getZ() + 0.5, player.getYRot());
        return true;
    }

    /** The same for places that are only a part of a level. Works from elsewhere in that level, too. */
    public static boolean turnKey(ServerLevel from, ServerPlayer player, Feature region) {
        Sublevel sublevel = region == Feature.CONCRETE_GARDEN ? Sublevel.LEVEL_1 : region == Feature.LOCKED ? Sublevel.LEVEL_2 : null;
        ServerLevel target = from.getServer().getLevel(sublevel == null ? BackroomsMod.LEVEL_0 : BackroomsMod.dimension(sublevel));
        if (target == null) return false;
        BlockPos landing = null;
        if (isOn(from, sublevel) && from.getGameRules().get(ModGameRules.rule(region))) {
            int[] before = forgetWayBack(player);
            landing = Landings.region(target, region, before == null ? player.getBlockX() : before[0],
                    before == null ? player.getBlockZ() : before[1], player.getRandom());
        }
        if (landing == null) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.sealed"));
            return false;
        }
        player.removeTag(STRAYED_TAG);
        player.removeTag(TRAPPED_TAG);
        send(player, target, landing.getX() + 0.5, landing.getY(), landing.getZ() + 0.5, player.getYRot());
        return true;
    }

    /** Returns where the player entered the Hub from, if they did, and removes the note. */
    private static int @Nullable [] forgetWayBack(ServerPlayer player) {
        for (String tag : List.copyOf(player.entityTags())) {
            if (!tag.startsWith(HUB_TAG + ":")) continue;
            player.removeTag(tag);
            String[] parts = tag.split(":");
            return new int[] {Integer.parseInt(parts[1]), Integer.parseInt(parts[2])};
        }
        return null;
    }

    /** What Warpberries do: into Level 0 from anywhere, and from there into any other level. */
    public static void warp(ServerLevel from, ServerPlayer player) {
        if (!from.dimension().equals(BackroomsMod.LEVEL_0)) {
            travel(from, player, null);
            return;
        }
        List<Sublevel> choices = Arrays.stream(Sublevel.values())
                .filter(sublevel -> sublevel != Sublevel.HUB && sublevel != Sublevel.KITTYS_HOUSE && sublevel != Sublevel.LEVEL_RUN && isOn(from, sublevel)).toList();
        if (!choices.isEmpty()) travel(from, player, choices.get(player.getRandom().nextInt(choices.size())));
    }

    /** To an exact place, or as close to it as there is room. */
    static boolean put(ServerPlayer player, ServerLevel target, int x, int y, int z) {
        target.getChunk(new BlockPos(x, y, z));
        send(player, target, x + 0.5, y, z + 0.5, player.getYRot());
        return true;
    }

    private static void leave(ServerPlayer player) {
        player.resetFallDistance();
        player.teleport(player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING));
    }

    private static void send(ServerPlayer player, ServerLevel target, double x, int y, double z, float yRot) {
        // Half a block up, because Level 0.5's floor is half a block higher than the others.
        Vec3 arrival = clear(player, target, new Vec3(x, y + 0.5, z));
        RealmHazards.forget(player);
        player.resetFallDistance();
        LAST_DOORWAY.put(player, target.getGameTime());
        player.teleport(new TeleportTransition(target, arrival, Vec3.ZERO, yRot, player.getXRot(),
                TeleportTransition.DO_NOTHING));
        Journal.arrive(player);
    }

    /**
     * The layout only knows what an area looks like when it is new. If players, or an older version of
     * the mod, have put something there, arrive at the nearest free spot instead of inside it.
     */
    private static Vec3 clear(ServerPlayer player, ServerLevel target, Vec3 arrival) {
        for (int reach = 0; reach <= ARRIVAL_REACH; reach++) {
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != reach) continue;
                    Vec3 at = arrival.add(dx, 0.0, dz);
                    BlockPos floor = BlockPos.containing(at).below();
                    target.getChunk(floor);
                    boolean solid = !target.getBlockState(floor).getCollisionShape(target, floor).isEmpty();
                    if (solid && target.noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(at))) return at;
                }
            }
        }
        return arrival;
    }

    private static int cell(int block) {
        return Math.floorDiv(block, Level0Layout.CELL);
    }

    private static double centre(int cell) {
        return cell * Level0Layout.CELL + 4.5;
    }

    private NoclipHandler() {}
}
