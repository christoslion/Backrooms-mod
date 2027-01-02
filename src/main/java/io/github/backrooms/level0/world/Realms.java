package io.github.backrooms.level0.world;

import java.util.Set;

/** Which class builds which level of Act 2, and the few things Minecraft wants to know before it does. */
public final class Realms {
    static Realm create(Sublevel sublevel, long seed, Set<Feature> features, Placement placement) {
        return switch (sublevel) {
            case LEVEL_5 -> new Hotel(seed, features, placement);
            case CASINO -> new Casino(seed, features, placement);
            case SCENIC_VIEWS -> new ScenicViews(seed, features, placement);
            case LIBRARY -> new Library(seed, features, placement);
            case MONASTERIES -> new Monasteries(seed, features, placement);
            default -> throw new IllegalArgumentException("Not a level of Act 2: " + sublevel);
        };
    }

    /** In the order of the numbers that {@link Realm#biome} returns. */
    static String[] biomes(Sublevel sublevel) {
        return switch (sublevel) {
            case LEVEL_5 -> new String[] {"terror_hotel", "boiler_rooms"};
            case CASINO -> new String[] {"hotel_casino"};
            case SCENIC_VIEWS -> new String[] {"scenic_views"};
            case LIBRARY -> new String[] {"promethei_bibliotheca"};
            case MONASTERIES -> new String[] {"ruined_monasteries"};
            default -> throw new IllegalArgumentException("Not a level of Act 2: " + sublevel);
        };
    }

    /** Has to match the dimension type. */
    static int height(Sublevel sublevel) {
        return switch (sublevel) {
            case SCENIC_VIEWS, LIBRARY, MONASTERIES -> 112;
            default -> 64;
        };
    }

    private Realms() {}
}
