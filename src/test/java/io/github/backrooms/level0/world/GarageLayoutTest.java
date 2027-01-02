package io.github.backrooms.level0.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class GarageLayoutTest {
    private static final int MIN = -240, SIZE = 480, FLOORS = GarageLayout.FLOORS;

    private static int index(int x, int floor, int z) {
        return ((x - MIN) * SIZE + z - MIN) * FLOORS + floor - GarageLayout.LOWEST;
    }

    private static boolean isRamp(GarageLayout garage, int x, int floor, int z) {
        return floor >= GarageLayout.LOWEST && garage.spot(x, floor, z) == GarageLayout.Spot.RAMP;
    }

    /** Where one step leads: {x, floor, z}, or null. Ramps are entered at their foot and left at their head. */
    private static int[] step(GarageLayout garage, int[] at, int[] side) {
        int x = at[0] + side[0], floor = at[1], z = at[2] + side[1];
        int from = Math.floorMod(at[2], GarageLayout.MODULE), to = Math.floorMod(z, GarageLayout.MODULE);
        boolean onRamp = isRamp(garage, at[0], floor, at[2]);
        if (onRamp && from == GarageLayout.RAMP_HIGH && to == from - 1) return new int[] {x, floor + 1, z};
        if (!onRamp && from == GarageLayout.RAMP_HIGH - 1 && to == from + 1 && isRamp(garage, x, floor - 1, z)) return new int[] {x, floor - 1, z};
        boolean next = isRamp(garage, x, floor, z);
        if (onRamp != next && !(from == GarageLayout.RAMP_LOW && to == from + 1 || to == GarageLayout.RAMP_LOW && from == to + 1)) return null;
        return new int[] {x, floor, z};
    }

    @Test
    void everyFloorAndDoorwayIsReachable() {
        Set<GarageLayout.Spot> found = EnumSet.noneOf(GarageLayout.Spot.class);
        for (long seed = 0; seed < 6; seed++) {
            LevelLayout level = new LevelLayout(Sublevel.LEVEL_1, seed * 7919L - 100, Feature.ALL);
            GarageLayout garage = level.garage;
            int[] start = level.arrival(0, 0);
            assertTrue(garage.spot(start[0], 0, start[1]).walkable, "blocked arrival");
            boolean[] seen = new boolean[SIZE * SIZE * FLOORS];
            ArrayDeque<int[]> queue = new ArrayDeque<>();
            queue.add(new int[] {start[0], 0, start[1]});
            seen[index(start[0], 0, start[1])] = true;
            while (!queue.isEmpty()) {
                int[] at = queue.poll();
                for (int[] side : LevelLayout.SIDES) {
                    int[] to = step(garage, at, side);
                    if (to == null || to[0] < MIN || to[2] < MIN || to[0] >= MIN + SIZE || to[2] >= MIN + SIZE) continue;
                    if (seen[index(to[0], to[1], to[2])] || !garage.spot(to[0], to[1], to[2]).walkable) continue;
                    seen[index(to[0], to[1], to[2])] = true;
                    queue.add(to);
                }
            }
            for (int floor = GarageLayout.LOWEST; floor <= GarageLayout.HIGHEST; floor++) {
                for (int x = MIN + 48; x < MIN + SIZE - 48; x++) {
                    for (int z = MIN + 48; z < MIN + SIZE - 48; z++) {
                        GarageLayout.Spot spot = garage.spot(x, floor, z);
                        found.add(spot);
                        int lx = Math.floorMod(x, GarageLayout.MODULE), lz = Math.floorMod(z, GarageLayout.MODULE);
                        boolean garden = floor > 0 && garage.isGarden(Math.floorDiv(x, GarageLayout.MODULE), Math.floorDiv(z, GarageLayout.MODULE));
                        boolean crossing = lx == 24 && lz % 16 == 7 && !garden;
                        boolean tiled = spot == GarageLayout.Spot.TILE_FLOOR;
                        boolean important = spot == GarageLayout.Spot.THRESHOLD || crossing || tiled;
                        assertTrue(!important || seen[index(x, floor, z)], spot + " cut off at " + x + "," + floor + "," + z + " seed " + seed);
                        // Nobody may walk off an upper floor by accident.
                        if (!spot.walkable || spot == GarageLayout.Spot.RAMP) continue;
                        for (int[] side : LevelLayout.SIDES) {
                            int[] to = step(garage, new int[] {x, floor, z}, side);
                            if (to == null) continue;
                            GarageLayout.Spot next = garage.spot(to[0], to[1], to[2]);
                            assertTrue(next != GarageLayout.Spot.SHAFT, "no railing at " + x + "," + floor + "," + z + " seed " + seed);
                            assertTrue(next != GarageLayout.Spot.HOLE, "open ramp shaft at " + x + "," + floor + "," + z + " seed " + seed);
                        }
                    }
                }
            }
        }
        assertTrue(found.contains(GarageLayout.Spot.CAR) && found.contains(GarageLayout.Spot.CART) && found.contains(GarageLayout.Spot.BUMP), "only found " + found);
    }

    /** Every car is complete: two by four blocks with one of each part. */
    @Test
    void carsAreNeverCutInHalf() {
        GarageLayout garage = new LevelLayout(Sublevel.LEVEL_1, 12, Feature.ALL).garage;
        int cars = 0;
        for (int floor = GarageLayout.LOWEST; floor <= GarageLayout.HIGHEST; floor++) {
            for (int x = -300; x < 300; x++) {
                for (int z = -300; z < 300; z++) {
                    if (garage.spot(x, floor, z) != GarageLayout.Spot.CAR) continue;
                    GarageLayout.CarPart part = garage.car(x, floor, z);
                    if (part.along() != 0 || part.across() != 0) continue;
                    cars++;
                    for (int across = 0; across < 2; across++) {
                        for (int along = 0; along < 4; along++) {
                            int px = x + across, pz = z + (part.frontSouth() ? -along : along);
                            assertTrue(garage.spot(px, floor, pz) == GarageLayout.Spot.CAR, "half a car at " + x + "," + floor + "," + z);
                            GarageLayout.CarPart other = garage.car(px, floor, pz);
                            assertTrue(other.across() == across && other.along() == along && other.model() == part.model(), "jumbled car at " + x + "," + z);
                        }
                    }
                }
            }
        }
        assertTrue(cars > 500, "only " + cars + " cars");
    }
}
