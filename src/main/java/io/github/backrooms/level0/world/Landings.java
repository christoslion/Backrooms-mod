package io.github.backrooms.level0.world;

import io.github.backrooms.level0.player.Places;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Finds random places where somebody can appear without falling, suffocating or being sent straight back. */
final class Landings {
    private static final int RADIUS = 1000, TRIES = 60;
    /** Further than one can stumble by accident, in blocks. */
    private static final int AWAY_FROM_DOORWAYS = 40;

    static @Nullable BlockPos random(ServerLevel level, int x, int z, RandomSource random) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        for (int i = 0; i < TRIES; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0, distance = Math.sqrt(random.nextDouble()) * RADIUS;
            int px = x + (int) (Math.cos(angle) * distance), pz = z + (int) (Math.sin(angle) * distance);
            BlockPos pos;
            if (generator instanceof SublevelChunkGenerator sub && sub.sublevel.hasRealm()) {
                pos = realm(sub.realm(), px, pz);
            } else {
                int[] spot = plan(generator, px, pz);
                pos = spot == null ? null : new BlockPos(spot[0], BackroomsChunkGenerator.FLOOR_Y + 1, spot[1]);
            }
            if (pos == null) continue;
            level.getChunk(pos);
            if (isSafe(level, pos)) return pos;
        }
        return null;
    }

    /** In the closest place of a kind that is only a part of this level: the Red Rooms, a garden and the like. */
    static @Nullable BlockPos region(ServerLevel level, Feature what, int x, int z, RandomSource random) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        LevelLayout layout = generator instanceof SublevelChunkGenerator sub && sub.sublevel.hasLayout() ? sub.layout() : null;
        Level0Layout lobby = generator instanceof Level0ChunkGenerator first ? first.layout() : null;
        if (layout == null && lobby == null) return null;
        int size = layout == null ? Level0Layout.CELL : layout.size;
        int cx = Math.floorDiv(x, size), cz = Math.floorDiv(z, size);
        int[] middle = layout == null ? lobby.nearestRegion(what, cx, cz) : layout.nearestRegion(what, cx, cz);
        if (middle == null) return null;
        boolean small = what == Feature.MANILA_ROOM || what == Feature.CONCRETE_GARDEN;
        for (int i = 0; i < TRIES * 4; i++) {
            // The middle of a cell is always connected to the rest. These two are open, or a single room.
            int px, pz;
            if (what == Feature.MANILA_ROOM) {
                px = (middle[0] & ~1) * size + 4 + random.nextInt(8);
                pz = (middle[1] & ~1) * size + 4 + random.nextInt(8);
            } else if (small) {
                px = middle[0] * size + random.nextInt(size);
                pz = middle[1] * size + random.nextInt(size);
            } else {
                px = (middle[0] + random.nextInt(9) - 4) * size + size / 2;
                pz = (middle[1] + random.nextInt(9) - 4) * size + size / 2;
            }
            BlockPos pos = new BlockPos(px, BackroomsChunkGenerator.FLOOR_Y + 1, pz);
            if (Places.at(level, pos) != what) continue;
            level.getChunk(pos);
            if (isSafe(level, pos)) return pos;
        }
        return null;
    }

    /** In a level that lies inside this one. At its gate, or anywhere with a source of chance. */
    static @Nullable BlockPos zone(ServerLevel level, Sublevel what, int x, int z, @Nullable RandomSource random) {
        if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return null;
        return generator.realm().enter(what, x, z, random, pos -> {
            level.getChunk(pos);
            return isSafe(level, pos);
        });
    }

    private static @Nullable BlockPos realm(Realm realm, int x, int z) {
        int cx = Math.floorDiv(x, Realm.SITE), cz = Math.floorDiv(z, Realm.SITE);
        if (realm.zoneNear(x, z, 20) != null) return null;
        Realm.Spot spot = realm.stand(cx, cz);
        return spot == null || isNearDoorway(realm.sites(), cx, cz, Realm.SITE) ? null : Realm.at(spot);
    }

    private static boolean isNearDoorway(Sites sites, int cx, int cz, int size) {
        int reach = AWAY_FROM_DOORWAYS / size + 1;
        for (int a = -reach; a <= reach; a++) {
            for (int b = -reach; b <= reach; b++) {
                Sites.Exit exit = sites.at(cx + a, cz + b);
                if (exit != null && exit.kind() != Sites.Kind.MAIN) return true;
            }
        }
        return false;
    }

    /** The middle of the room at this position, if the layout has nothing against it. */
    private static int @Nullable [] plan(ChunkGenerator generator, int x, int z) {
        Sites sites;
        int size, dx, dz;
        if (generator instanceof Level0ChunkGenerator lobby) {
            Level0Layout layout = lobby.layout();
            size = Level0Layout.CELL;
            int[] cell = layout.safeCell(Math.floorDiv(x, size), Math.floorDiv(z, size));
            x = cell[0] * size;
            z = cell[1] * size;
            sites = layout.sites();
            dx = dz = size / 2;
        } else if (generator instanceof SublevelChunkGenerator sub && sub.sublevel.hasLayout() && sub.layout().sites() != null) {
            LevelLayout layout = sub.layout();
            size = layout.size;
            boolean garage = layout.garage != null;
            dx = garage ? 24 : size / 2;
            dz = garage ? 24 : size / 2;
            int cx = Math.floorDiv(x, size), cz = Math.floorDiv(z, size);
            if (layout.outpostAt(x, z) != null || layout.isGarden(cx, cz) || layout.isLocked(cx, cz)) return null;
            if (!garage && !layout.spot(cx * size + dx, cz * size + dz).walkable) return null;
            sites = layout.sites();
        } else {
            return null;
        }
        int cx = Math.floorDiv(x, size), cz = Math.floorDiv(z, size);
        if (sites != null && isNearDoorway(sites, cx, cz, size)) return null;
        return new int[] {cx * size + dx, cz * size + dz};
    }

    static boolean isSafe(ServerLevel level, BlockPos pos) {
        BlockState floor = level.getBlockState(pos.below());
        if (floor.getCollisionShape(level, pos.below()).isEmpty() || !level.getFluidState(pos).isEmpty()) return false;
        AABB body = EntityTypes.PLAYER.getDimensions().makeBoundingBox(Vec3.atBottomCenterOf(pos).add(0.0, 0.5, 0.0));
        return level.noCollision(body);
    }

    private Landings() {}
}
