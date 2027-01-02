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
            case LEVEL_6 -> new LightsOut(seed, features, placement);
            case SNACKROOMS -> new Snackrooms(seed, features, placement);
            case NEON_MAZE -> new NeonMaze(seed, features, placement);
            case VANTABLACK -> new VantablackHalls(seed, features, placement);
            case PIERCE_THE_VEIL -> new Veil(seed, features, placement);
            case LEVEL_7 -> new Ocean(seed, features, placement);
            case EVACUATION -> new Evacuation(seed, features, placement);
            case FORSAKEN_DEBRIS -> new Debris(seed, features, placement);
            case IMPALED_OCEAN -> new StiltSea(seed, features, placement);
            case HADAL_ZONE, TARTAREAL_ZONE -> new Trench(sublevel, seed, features, placement);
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
            case LEVEL_6 -> new String[] {"lights_out"};
            case SNACKROOMS -> new String[] {"snackrooms"};
            case NEON_MAZE -> new String[] {"neon_maze"};
            case VANTABLACK -> new String[] {"vantablack"};
            case PIERCE_THE_VEIL -> new String[] {"pierce_the_veil"};
            case LEVEL_7 -> new String[] {"thalassophobia", "midnight_zone"};
            case EVACUATION -> new String[] {"evacuation"};
            case FORSAKEN_DEBRIS -> new String[] {"forsaken_debris"};
            case IMPALED_OCEAN -> new String[] {"impaled_ocean"};
            case HADAL_ZONE -> new String[] {"hadal_zone"};
            case TARTAREAL_ZONE -> new String[] {"tartareal_zone"};
            default -> throw new IllegalArgumentException("Not a level of Act 2: " + sublevel);
        };
    }

    /** Has to match the dimension type. */
    static int height(Sublevel sublevel) {
        return switch (sublevel) {
            case SCENIC_VIEWS, LIBRARY, MONASTERIES -> 112;
            case LEVEL_7, HADAL_ZONE, TARTAREAL_ZONE -> 176;
            case EVACUATION -> 80;
            case FORSAKEN_DEBRIS -> 128;
            case IMPALED_OCEAN -> 96;
            default -> 64;
        };
    }

    private Realms() {}
}
