package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jspecify.annotations.Nullable;

/**
 * Answers "/locate structure backrooms_level0:(name)". The names are those of the outposts, "next_exit",
 * "way_back", and "doorway_(level)". Every answer is a spot with room to stand, whatever floor one is on.
 */
final class Landmarks {
    private static final String DOORWAY = "doorway_";

    static @Nullable Pair<BlockPos, Holder<Structure>> nearest(ChunkGenerator generator, HolderSet<Structure> wanted, BlockPos from) {
        Pair<BlockPos, Holder<Structure>> best = null;
        for (Holder<Structure> structure : wanted) {
            Identifier id = structure.unwrapKey().map(key -> key.identifier()).orElse(null);
            if (id == null || !id.getNamespace().equals(BackroomsMod.MOD_ID)) continue;
            BlockPos pos = find(generator, id.getPath(), from);
            if (pos != null && (best == null || pos.distSqr(from) < best.getFirst().distSqr(from))) best = Pair.of(pos, structure);
        }
        return best;
    }

    /** The nearest thing of that name, or null. */
    static @Nullable BlockPos find(ChunkGenerator generator, String name, BlockPos from) {
        if (generator instanceof Level0ChunkGenerator lobby) {
            return doorway(lobby.layout().sites(), Level0Layout.CELL, Level0Layout.CELL / 2, Level0Layout.CELL / 2, name, from);
        }
        if (!(generator instanceof SublevelChunkGenerator sub) || sub.sublevel == Sublevel.HUB) return null;
        if (name.equals("way_back")) {
            return sub.arrival(from.getX(), from.getZ());
        }
        if (sub.sublevel.hasRealm()) {
            Realm realm = sub.realm();
            if (name.equals("next_exit")) return realm.nextExit(from.getX(), from.getZ());
            if (name.startsWith(DOORWAY) && !name.endsWith("level_0")) {
                Sublevel what = Sublevel.byId(name.substring(DOORWAY.length()));
                // Nothing needs a doorway that lies inside this very level.
                if (what.host() == sub.sublevel && realm.find(what) != null) return realm.enter(what, from.getX(), from.getZ(), null, pos -> true);
            }
            int cx = Math.floorDiv(from.getX(), Realm.SITE), cz = Math.floorDiv(from.getZ(), Realm.SITE);
            int[] cell = doorway(realm.sites(), name, cx, cz);
            return cell == null ? null : Realm.at(Realm.before(realm.doorAt(cell[0], cell[1])));
        }
        if (!sub.sublevel.hasLayout()) return null;
        LevelLayout layout = sub.layout();
        for (Outpost outpost : Outpost.values()) {
            if (outpost.feature.id.equals(name)) return outpost.level == sub.sublevel ? outpost(sub, outpost) : null;
        }
        // In the garage, the aisle in front of a doorway is clear on every floor.
        boolean garage = layout.garage != null;
        return doorway(layout.sites(), layout.size, garage ? GarageLayout.CORE_X - 2 : layout.size / 2,
                garage ? GarageLayout.CORE_Z - 4 : layout.size / 2, name, from);
    }

    static @Nullable Sites sites(ChunkGenerator generator) {
        if (generator instanceof Level0ChunkGenerator lobby) return lobby.layout().sites();
        if (!(generator instanceof SublevelChunkGenerator sub) || sub.sublevel == Sublevel.HUB) return null;
        return sub.sublevel.hasRealm() ? sub.realm().sites() : sub.sublevel.hasLayout() ? sub.layout().sites() : null;
    }

    /** Something that is hard to find. */
    record Hidden(Feature place, BlockPos at) {}

    /** Everything of that kind around here, in one of Levels 1 to 4. */
    static List<Hidden> hidden(SublevelChunkGenerator generator, BlockPos from, double reach) {
        List<Hidden> found = new ArrayList<>();
        if (!generator.sublevel.hasLayout()) return found;
        LevelLayout layout = generator.layout();
        Sites sites = layout.sites();
        int cx = layout.cell(from.getX()), cz = layout.cell(from.getZ());
        if (sites != null) {
            for (Sublevel target : sites.rareTargets()) {
                int[] cell = target == null ? null : sites.nearest(target, cx, cz);
                if (cell != null) add(found, target.feature, cell, layout.size, from, reach);
            }
        }
        for (Feature region : List.of(Feature.CONCRETE_GARDEN, Feature.LOCKED)) {
            int[] cell = layout.nearestRegion(region, cx, cz);
            if (cell != null) add(found, region, cell, layout.size, from, reach);
        }
        return found;
    }

    private static void add(List<Hidden> found, Feature place, int[] cell, int size, BlockPos from, double reach) {
        BlockPos at = at(cell[0] * size + size / 2, cell[1] * size + size / 2);
        if (Math.sqrt(at.distSqr(from)) < reach) found.add(new Hidden(place, at));
    }

    /** The middle of an outpost, or null if this world has none. */
    static @Nullable BlockPos outpost(SublevelChunkGenerator generator, Outpost outpost) {
        if (!generator.features().contains(outpost.feature)) return null;
        LevelLayout layout = generator.layout();
        int[] area = layout.outpostArea(outpost);
        int offset = layout.garage != null ? layout.size / 2 : layout.size + layout.size / 2;
        return at(area[0] + offset, area[1] + offset);
    }

    private static @Nullable BlockPos doorway(@Nullable Sites sites, int size, int dx, int dz, String name, BlockPos from) {
        if (sites == null) return null;
        int cx = Math.floorDiv(from.getX(), size), cz = Math.floorDiv(from.getZ(), size);
        int[] cell = doorway(sites, name, cx, cz);
        return cell == null ? null : at(cell[0] * size + dx, cell[1] * size + dz);
    }

    private static int @Nullable [] doorway(Sites sites, String name, int cx, int cz) {
        if (name.equals("next_exit")) return sites.nearestMain(cx, cz);
        if (!name.startsWith(DOORWAY)) return null;
        String id = name.substring(DOORWAY.length());
        return sites.nearest(id.equals(Feature.LEVEL_0.id) ? null : Sublevel.byId(id), cx, cz);
    }

    private static BlockPos at(int x, int z) {
        return new BlockPos(x, BackroomsChunkGenerator.FLOOR_Y + 1, z);
    }

    private Landmarks() {}
}
