package io.github.backrooms.level0.player;

import java.util.ArrayList;
import java.util.List;

import io.github.backrooms.level0.world.Feature;
import io.github.backrooms.level0.world.HubLayout;
import io.github.backrooms.level0.world.Level0Layout;
import io.github.backrooms.level0.world.LevelLayout;
import io.github.backrooms.level0.world.Outpost;
import io.github.backrooms.level0.world.Roads;
import io.github.backrooms.level0.world.Sublevel;
import org.jspecify.annotations.Nullable;

/** Every way that really exists between two places. Used for rumours, never shown outright. */
public final class Connections {
    public record Way(Feature from, Feature to) {}

    public static final List<Way> ALL = collect();

    private static List<Way> collect() {
        List<Way> ways = new ArrayList<>();
        for (Level0Layout.Room room : Level0Layout.Room.values()) {
            if (room.leadsTo != null) ways.add(new Way(Feature.LEVEL_0, room.leadsTo.feature));
        }
        for (Feature zone : List.of(Feature.MANILA_ROOM, Feature.RED_ROOMS, Feature.REMODELED_MESS, Feature.ICY_ROOMS)) {
            both(ways, Feature.LEVEL_0, zone);
        }
        both(ways, Feature.LEVEL_1, Feature.CONCRETE_GARDEN);
        both(ways, Feature.LEVEL_2, Feature.LOCKED);
        for (Outpost outpost : Outpost.values()) both(ways, outpost.level.feature, outpost.feature);
        for (Sublevel sublevel : Sublevel.values()) {
            if (sublevel == Sublevel.HUB) continue;
            if (sublevel.hasRealm()) for (Sublevel target : Roads.exits(sublevel)) add(ways, sublevel.feature, target);
            else if (!sublevel.hasLayout()) ways.add(new Way(sublevel.feature, Feature.LEVEL_0));
            else for (@Nullable Sublevel target : LevelLayout.allExits(sublevel)) add(ways, sublevel.feature, target);
        }
        for (HubLayout.Door door : HubLayout.Door.values()) {
            if (door != HubLayout.Door.SEALED) add(ways, Feature.HUB, door.destination);
        }
        return List.copyOf(ways);
    }

    private static void both(List<Way> ways, Feature a, Feature b) {
        ways.add(new Way(a, b));
        ways.add(new Way(b, a));
    }

    private static void add(List<Way> ways, Feature from, @Nullable Sublevel target) {
        Way way = new Way(from, target == null ? Feature.LEVEL_0 : target.feature);
        if (!ways.contains(way)) ways.add(way);
    }

    private Connections() {}
}
