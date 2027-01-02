package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/** Which class builds which level of Act 2, and the few things Minecraft wants to know before it does. */
public final class Realms {
    static Realm create(Sublevel sublevel, long seed, Set<Feature> features, Placement placement) {
        Realm realm = alone(sublevel, seed, features, placement);
        // The old dimensions of levels that have moved stay as they were.
        if (sublevel.host() == null) realm.contain(zones(realm, seed, features, placement));
        return realm;
    }

    /** Where everything starts. Old worlds have been explored here, so there it starts further out. */
    static int home(Placement placement) {
        return placement.isOld() ? 2500 : 0;
    }

    /** The same for levels that consist of a single place. */
    static int farHome(Placement placement) {
        return placement.isOld() ? 20000 : 0;
    }

    private static int[] around(Realm realm, Placement placement, String id, int salt, int near, int far) {
        double angle = realm.of(salt, 1, 950) % 3600 / 1800.0 * Math.PI;
        int distance = near + realm.of(salt, 2, 951) % (far - near), middle = 0;
        // Around the house in Level 7, and around where people have always arrived everywhere else.
        if (realm.sublevel == Sublevel.LEVEL_7) middle = home(placement);
        else distance += home(placement);
        return placement.unique(id, new int[] {middle + (int) (Math.cos(angle) * distance), (int) (Math.sin(angle) * distance)});
    }

    private static List<Zone> zones(Realm realm, long seed, Set<Feature> features, Placement placement) {
        List<Zone> zones = new ArrayList<>();
        Placement inside = new Zone.Inside(placement);
        switch (realm.sublevel) {
            case LEVEL_7 -> {
                if (features.contains(Feature.IMPALED_OCEAN)) {
                    int[] at = around(realm, placement, Feature.IMPALED_OCEAN.id, 1, 1100, 1600);
                    zones.add(Zone.circle(alone(Sublevel.IMPALED_OCEAN, seed, features, inside), at[0], at[1], 240, StiltSea.LIFT, StiltSea.TOP));
                }
            }
            case LEVEL_8 -> {
                if (features.contains(Feature.DEAD_CAVERNS)) {
                    int[] at = around(realm, placement, Feature.DEAD_CAVERNS.id, 2, 430, 590);
                    zones.add(Zone.circle(alone(Sublevel.DEAD_CAVERNS, seed, features, inside), at[0], at[1], 165, 20, 79));
                }
                if (features.contains(Feature.SANCTUM)) {
                    int[] at = around(realm, placement, Feature.SANCTUM.id, 3, 1700, 2400);
                    Sanctum sanctum = (Sanctum) alone(Sublevel.SANCTUM, seed, features, inside);
                    int[] fort = sanctum.middle(at[0], at[1]);
                    zones.add(Zone.circle(sanctum, fort[0], fort[1], 108, 8, 111));
                }
            }
            case LEVEL_9 -> {
                if (features.contains(Feature.BLACK_MARKET)) {
                    int[] at = around(realm, placement, Feature.BLACK_MARKET.id, 4, 650, 1100);
                    zones.add(((City) alone(Sublevel.BLACK_MARKET, seed, features, inside)).zone(at[0], at[1], 3, 12, 108));
                }
            }
            case LEVEL_10 -> {
                @Nullable Zone city = null;
                if (features.contains(Feature.LEVEL_11)) {
                    boolean east = realm.of(5, 3, 952) % 2 == 0;
                    int away = 2000 + City.BLOCKS * 40 + realm.of(5, 2, 951) % 500 + home(placement);
                    int[] at = placement.unique(Feature.LEVEL_11.id, new int[] {east ? away : -away, realm.of(5, 4, 953) % 600 - 300});
                    City megacity = (City) alone(Sublevel.LEVEL_11, seed, features, inside);
                    city = megacity.zone(at[0], at[1], City.BLOCKS, 0, 1000);
                    city.gateX = city.x > 0 ? city.x0() : city.x1();
                    city.gateZ = megacity.streetNear(at[1]);
                    if (features.contains(Feature.REFUGE)) megacity.contain(List.of(megacity.refuge((City) alone(Sublevel.REFUGE, seed, features, inside), city)));
                    // The city ends somewhere, so one crack in it is certain.
                    if (features.contains(Feature.GREY_JUNGLE)) {
                        int wide = city.x1() - city.x0() - 480, deep = city.z1 - city.z0 - 480;
                        megacity.sites().promise(Math.floorDiv(city.x0() + 128 + realm.of(5, 5, 954) % wide, 16), Math.floorDiv(city.z0 + 128 + realm.of(5, 6, 955) % deep, 16), Sublevel.GREY_JUNGLE);
                    }
                    zones.add(city);
                }
                if (features.contains(Feature.HAY_BALE_HEAVEN)) {
                    for (int k = 0; k < 3; k++) {
                        int[] at = around(realm, placement, Feature.HAY_BALE_HEAVEN.id + "/" + k, 10 + k * 7, 500 + k * 400, 900 + k * 400);
                        // Never near the city, nor on the road to it.
                        for (int i = 0; i < 40 && city != null && (city.depth(at[0], at[1]) > -Fields.HEAVEN - 500 || Math.abs(at[1] - city.gateZ) < Fields.HEAVEN + 160); i++) {
                            at = new int[] {at[0] - Integer.signum(city.x) * (city.depth(at[0], at[1]) > -Fields.HEAVEN - 500 ? 100 : 0), at[1] + (at[1] < city.gateZ ? -40 : 40)};
                        }
                        zones.add(Zone.circle(alone(Sublevel.HAY_BALE_HEAVEN, seed, features, inside), at[0], at[1], Fields.HEAVEN, 0, 1000));
                    }
                }
            }
            default -> {}
        }
        return zones;
    }

    private static Realm alone(Sublevel sublevel, long seed, Set<Feature> features, Placement placement) {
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
            case LEVEL_8, DEAD_CAVERNS -> new Caves(sublevel, seed, features, placement);
            case SANCTUM -> new Sanctum(seed, features, placement);
            case LEVEL_9 -> new Suburbs(seed, features, placement);
            case LEVEL_10, HAY_BALE_HEAVEN -> new Fields(sublevel, seed, features, placement);
            case LEVEL_11, BLACK_MARKET, REFUGE -> new City(sublevel, seed, features, placement);
            case SUBLIMITY -> new Pools(seed, features, placement);
            case LEVEL_FUN -> new PartyRooms(seed, features, placement);
            case CRIMSON_FOREST -> new CrimsonForest(seed, features, placement);
            case KITTYS_HOUSE -> new PinkHouse(seed, features, placement);
            case LEVEL_RUN -> new LongCorridor(seed, features, placement);
            case GREY_JUNGLE -> new GreyJungle(seed, features, placement);
            default -> throw new IllegalArgumentException("Not a level of Act 2: " + sublevel);
        };
    }

    /** In the order of the numbers that {@link Realm#biome} returns. */
    static String[] biomes(Sublevel sublevel) {
        List<String> names = new ArrayList<>(List.of(ownBiomes(sublevel)));
        for (Sublevel zone : Roads.zones(sublevel)) names.addAll(List.of(biomes(zone)));
        return names.toArray(String[]::new);
    }

    /** Where the biomes of a zone start in that list. */
    static int firstBiome(Sublevel sublevel, Sublevel inside) {
        int first = ownBiomes(sublevel).length;
        for (Sublevel zone : Roads.zones(sublevel)) {
            if (zone == inside) return first;
            first += biomes(zone).length;
        }
        throw new IllegalArgumentException(inside + " is not in " + sublevel);
    }

    private static String[] ownBiomes(Sublevel sublevel) {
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
            case LEVEL_8 -> new String[] {"cave_systems", "lower_caves"};
            case DEAD_CAVERNS -> new String[] {"dead_caverns", "dead_caverns"};
            case SANCTUM -> new String[] {"sanctum_subterraneous"};
            case LEVEL_9 -> new String[] {"the_suburbs"};
            case BLACK_MARKET -> new String[] {"black_market"};
            case LEVEL_10 -> new String[] {"bumper_crop"};
            case HAY_BALE_HEAVEN -> new String[] {"hay_bale_heaven"};
            case LEVEL_11 -> new String[] {"city_that_never_sleeps"};
            case REFUGE -> new String[] {"the_refuge"};
            case SUBLIMITY -> new String[] {"sublimity"};
            case LEVEL_FUN -> new String[] {"level_fun"};
            case CRIMSON_FOREST -> new String[] {"crimson_forest"};
            case KITTYS_HOUSE -> new String[] {"kittys_house"};
            case LEVEL_RUN -> new String[] {"run_for_your_life"};
            case GREY_JUNGLE -> new String[] {"grey_jungle"};
            default -> throw new IllegalArgumentException("Not a level of Act 2: " + sublevel);
        };
    }

    /** Has to match the dimension type. */
    static int height(Sublevel sublevel) {
        return switch (sublevel) {
            case SCENIC_VIEWS, LIBRARY, MONASTERIES -> 112;
            // As high as the towers of the city in it.
            case LEVEL_10, LEVEL_11, HAY_BALE_HEAVEN, CRIMSON_FOREST -> 192;
            case LEVEL_8, LEVEL_9, GREY_JUNGLE -> 128;
            case DEAD_CAVERNS, SUBLIMITY -> 80;
            case SANCTUM, BLACK_MARKET, REFUGE -> 112;
            case LEVEL_7 -> 208;
            case HADAL_ZONE, TARTAREAL_ZONE -> 176;
            case EVACUATION -> 112;
            case FORSAKEN_DEBRIS -> 128;
            case IMPALED_OCEAN -> 96;
            default -> 64;
        };
    }

    private Realms() {}
}
