package io.github.backrooms.level0.world;

import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/**
 * Pure maze logic (no Minecraft imports, so it is unit tested).
 * The world is a grid of 8x8 cells, 2x2 per chunk. Each cell owns its west wall
 * (local x = 0) and north wall (local z = 0).
 *
 * Navigability rules:
 * 1. At least 3 of the 4 walls inside a chunk are open, so its cells are connected.
 * 2. At least one of the 2 wall segments on a chunk's west and north edge is open,
 *    so neighbouring chunks are connected.
 * 3. Every doorway covers offsets 3..5, and nothing is built on the centre cross
 *    (x in 3..5 or z in 3..5), so a walk from doorway to doorway always exists.
 *    The one exception is the Manila Room, which fills a whole chunk and keeps a corridor
 *    around itself instead, and ice cubes, which leave a walkway around their edge.
 *
 * On top of the maze lie zones: patches of a few hundred blocks where Level 0 turns into the
 * Red Rooms, Level 0.2 or Level 0.3. They keep the maze's walls, so they never seal anything off.
 */
public final class Level0Layout {
    public static final int CELL = 8;

    /** Zones live in squares of this many cells, at most one in each. */
    private static final int ZONE_TILE = 32;

    public enum ZoneType {
        NONE(null), RED(Feature.RED_ROOMS), REMODELED(Feature.REMODELED_MESS), ICY(Feature.ICY_ROOMS);

        final Feature feature;

        ZoneType(Feature feature) {
            this.feature = feature;
        }
    }

    /** A zone's type and the cell in its north-west corner (red) or its centre (the others). */
    public record Zone(ZoneType type, int cx, int cz, int radius) {
        static final Zone NOTHING = new Zone(ZoneType.NONE, 0, 0, 0);
    }

    public enum Room {
        PLAIN, HALLWAY, NARROW, TILTED, PILLARS, STUB, HALL, PITFALL,
        BLIND, LOBBY, SUNKEN, SUMP, PARTITIONED, NICHES,
        MANILA,
        RED, TALLY,                                     // Red Rooms
        BATHROOM, STAIRWELL, CONSTRUCTION,              // 0.2
        CUBE, DRIFT,                                    // 0.3
        ZENITH_DOOR(Sublevel.ZENITH), INFIRMARY_DOOR(Sublevel.INFIRMARY),
        REMINISCENCE_DOOR(Sublevel.REMINISCENCE), HUB_DOOR(Sublevel.HUB), LEVEL_1_DOOR(Sublevel.LEVEL_1);

        /** Where the doorway in this room leads, or null. */
        public final Sublevel leadsTo;

        Room() {
            this(null);
        }

        Room(Sublevel leadsTo) {
            this.leadsTo = leadsTo;
        }
    }

    /** What stands in a column of a Manila Room chunk. */
    public enum ManilaTile { CORRIDOR, WALL, DOOR_NORTH_SOUTH, DOOR_EAST_WEST, FLOOR, TABLE, CUPBOARD, LAMP, CHAIR_WEST, CHAIR_EAST }

    private final long seed;
    private final Set<Feature> features;
    /** False for the mazes of other levels, which only borrow the walls. */
    private final boolean special;

    private final Placement placement;
    /** Null for bare mazes. */
    private final @Nullable Sites sites;

    /** As the seed has it, without anything that players have changed. */
    public Level0Layout(long seed, Set<Feature> features) {
        this(seed, features, Placement.SEEDED);
    }

    public Level0Layout(long seed, Set<Feature> features, Placement placement) {
        this(seed, features, placement, true);
    }

    private Level0Layout(long seed, Set<Feature> features, Placement placement, boolean special) {
        this.seed = seed;
        this.placement = placement;
        // The Hub's door is as common as a way back would be: it is how people find their feet.
        this.sites = !special ? null : new Sites((x, z, salt) -> hash(x, z, 400 + salt), placement, features, CELL,
                (cx, cz) -> isManila(cx, cz) || zone(cx, cz).type != ZoneType.NONE || inHall(cx, cz), Sublevel.LEVEL_1,
                List.of(Sublevel.HUB), List.of(Sublevel.ZENITH, Sublevel.INFIRMARY, Sublevel.REMINISCENCE));
        this.features = features;
        this.special = special;
    }

    /** Only the maze, without zones, doorways or the Manila Room. */
    static Level0Layout bare(long seed) {
        return new Level0Layout(seed, Set.of(), Placement.SEEDED, false);
    }

    /** Where this level's doorways are. Null for bare mazes. */
    public @Nullable Sites sites() {
        return sites;
    }

    /** Deterministic non-negative hash of a position. */
    public int hash(int x, int z, int salt) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL) ^ (salt * 0x165667B19E3779F9L);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return (int) ((h ^ (h >>> 31)) >>> 33);
    }

    private boolean chance(int x, int z, int salt, int percent) {
        return hash(x, z, salt) % 100 < percent;
    }

    /** 4x4-cell zones that become big open pillar halls. */
    private boolean inHall(int cx, int cz) {
        return !isManila(cx, cz) && zone(cx, cz).type != ZoneType.RED && chance(cx >> 2, cz >> 2, 1, 8);
    }

    /** The zone that a cell belongs to. */
    public Zone zone(int cx, int cz) {
        Zone zone = zoneNear(cx, cz);
        if (zone.type == ZoneType.NONE) return zone;
        int dx = cx - zone.cx, dz = cz - zone.cz;
        boolean inside = zone.type == ZoneType.RED
                ? dx >= 0 && dz >= 0 && dx < RedRoomsLayout.CELLS && dz < RedRoomsLayout.CELLS
                // A circle with a ragged edge.
                : dx * dx + dz * dz <= zone.radius * zone.radius + hash(cx, cz, 40) % 17 - 8;
        return inside ? zone : Zone.NOTHING;
    }

    /** The zone whose square a cell is in, whether or not it reaches that cell. */
    private Zone zoneNear(int cx, int cz) {
        if (!special) return Zone.NOTHING;
        return zoneIn(Math.floorDiv(cx, ZONE_TILE), Math.floorDiv(cz, ZONE_TILE), true);
    }

    /** Only asking does not settle whether the zone is really there, see {@link Placement}. */
    private Zone zoneIn(int tx, int tz, boolean settle) {
        int r = hash(tx, tz, 41);
        ZoneType type = switch (r % 3) {
            case 0 -> ZoneType.RED;
            case 1 -> ZoneType.REMODELED;
            default -> ZoneType.ICY;
        };
        double distance = Math.hypot(tx + 0.5, tz + 0.5) * ZONE_TILE * CELL;
        if (!features.contains(type.feature) || !(settle ? placement.exists(type.feature, tx, tz, r / 3 % 1000, distance)
                : placement.wouldExist(type.feature, tx, tz, r / 3 % 1000, distance))) return Zone.NOTHING;
        int x = tx * ZONE_TILE, z = tz * ZONE_TILE;
        if (type == ZoneType.RED) {
            // Even, so the zone starts on a chunk border like the maze expects.
            return new Zone(type, x + 2 + hash(tx, tz, 42) % 6 * 2, z + 2 + hash(tx, tz, 43) % 6 * 2, 0);
        }
        return new Zone(type, x + 11 + hash(tx, tz, 42) % 10, z + 11 + hash(tx, tz, 43) % 10, 6 + hash(tx, tz, 44) % 3);
    }

    /** A cell in the middle of the closest zone or Manila Room, or null if there is none for a long way. */
    int @Nullable [] nearestRegion(Feature what, int cx, int cz) {
        if (!features.contains(what)) return null;
        if (what == Feature.MANILA_ROOM) return nearestCell(cx, cz, 128, this::isManila);
        int[] tile = nearestCell(Math.floorDiv(cx, ZONE_TILE), Math.floorDiv(cz, ZONE_TILE), 40, (tx, tz) -> zoneIn(tx, tz, false).type.feature == what);
        if (tile == null) return null;
        Zone zone = zoneIn(tile[0], tile[1], true);
        int middle = zone.type == ZoneType.RED ? RedRoomsLayout.CELLS / 2 : 0;
        return zone.type.feature != what ? null : new int[] {zone.cx + middle, zone.cz + middle};
    }

    /** Whether a zone cell touches ordinary Level 0, and so should look only half changed. */
    public boolean isZoneEdge(int cx, int cz) {
        ZoneType type = zone(cx, cz).type;
        return type != ZoneType.NONE && (zone(cx - 1, cz).type != type || zone(cx + 1, cz).type != type
                || zone(cx, cz - 1).type != type || zone(cx, cz + 1).type != type);
    }

    /** Inside the Red Rooms every cell is a copy of one in the middle; elsewhere it is itself. */
    private int canonicalX(int cx, int cz) {
        Zone zone = zone(cx, cz);
        return zone.type != ZoneType.RED ? cx
                : zone.cx + RedRoomsLayout.PERIOD + Math.floorMod(cx - zone.cx, RedRoomsLayout.PERIOD);
    }

    private int canonicalZ(int cx, int cz) {
        Zone zone = zone(cx, cz);
        return zone.type != ZoneType.RED ? cz
                : zone.cz + RedRoomsLayout.PERIOD + Math.floorMod(cz - zone.cz, RedRoomsLayout.PERIOD);
    }

    /** Like {@link #hash}, but repeats wherever the Red Rooms do. */
    public int columnHash(int x, int z, int salt) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        return hash(canonicalX(cx, cz) * CELL + Math.floorMod(x, CELL), canonicalZ(cx, cz) * CELL + Math.floorMod(z, CELL), salt);
    }

    /** About one chunk in 200 is taken over by the Manila Room. */
    public boolean isManila(int cx, int cz) {
        if (!features.contains(Feature.MANILA_ROOM) || hash(cx >> 1, cz >> 1, 31) % 200 != 0) return false;
        int x = cx & ~1, z = cz & ~1;
        return zone(x, z).type == ZoneType.NONE && zone(x + 1, z).type == ZoneType.NONE
                && zone(x, z + 1).type == ZoneType.NONE && zone(x + 1, z + 1).type == ZoneType.NONE;
    }

    /** Which of the journal's places a cell belongs to. */
    public Feature place(int cx, int cz) {
        if (isManila(cx, cz)) return Feature.MANILA_ROOM;
        return switch (zone(cx, cz).type) {
            case RED -> Feature.RED_ROOMS;
            case REMODELED -> Feature.REMODELED_MESS;
            case ICY -> Feature.ICY_ROOMS;
            case NONE -> Feature.LEVEL_0;
        };
    }

    /** 6x6-cell zones without any working lights. */
    public boolean isBlackout(int cx, int cz) {
        return chance(Math.floorDiv(cx, 6), Math.floorDiv(cz, 6), 32, 5);
    }

    public Room room(int cx, int cz) {
        if (isManila(cx, cz)) return Room.MANILA;
        Zone zone = zone(cx, cz);
        if (zone.type == ZoneType.RED) {
            return Math.floorMod(cx - zone.cx, RedRoomsLayout.PERIOD) == 2
                    && Math.floorMod(cz - zone.cz, RedRoomsLayout.PERIOD) == 3 ? Room.TALLY : Room.RED;
        }
        // At least one ladder out of every basement.
        if (zone.type == ZoneType.REMODELED && cx == zone.cx && cz == zone.cz) return Room.STAIRWELL;
        if (inHall(cx, cz)) return Room.HALL;
        int r = hash(cx, cz, 2) % 1000;
        if (zone.type == ZoneType.REMODELED) {
            return r < 120 ? Room.BATHROOM : r < 260 ? Room.STAIRWELL : r < 380 ? Room.CONSTRUCTION : Room.PLAIN;
        }
        if (zone.type == ZoneType.ICY) return r < 360 ? Room.CUBE : r < 620 ? Room.DRIFT : Room.PLAIN;

        Sites.Exit exit = sites == null ? null : sites.at(cx, cz);
        if (exit != null) {
            for (Room room : Room.values()) {
                if (room.leadsTo != null && room.leadsTo == exit.target()) return room;
            }
        }
        if (r < 3) return Room.PLAIN;
        if (r < 23) return Room.PITFALL;
        if (r < 123) return Room.HALLWAY;
        if (r < 173) return Room.NARROW;
        if (r < 203) return Room.TILTED;
        if (r < 283) return Room.PILLARS;
        if (r < 403) return Room.STUB;
        if (r < 483) return Room.SUNKEN;
        if (r < 563) return Room.LOBBY;
        if (r < 633) return Room.BLIND;
        if (r < 658) return Room.SUMP;
        if (r < 738) return Room.PARTITIONED;
        if (r < 808) return Room.NICHES;
        return Room.PLAIN;
    }

    /** Smaller furniture. Walls, pits and the Manila Room are decided elsewhere. */
    public Tile decor(int x, int z) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        Room room = room(cx, cz);
        if (isBorder(x, z) || room == Room.MANILA) return Tile.FLOOR;
        if (room == Room.CUBE) return lx >= 2 && lx <= 6 && lz >= 2 && lz <= 6 ? Tile.ICE : Tile.FLOOR;
        if (room == Room.RED || room == Room.TALLY) return columnHash(x, z, 45) % 40 == 0 ? Tile.MUSHROOM : Tile.FLOOR;
        // Interior features never touch the centre cross.
        if (lx >= 3 && lx <= 5 || lz >= 3 && lz <= 5) return Tile.FLOOR;
        int roll = hash(cx, cz, 46) % 100;
        return switch (room) {
            case DRIFT -> Tile.SNOW;
            case BATHROOM -> lz != 1 ? Tile.FLOOR : lx == 1 ? Tile.TOILET : lx == 6 ? Tile.SINK : Tile.FLOOR;
            case STAIRWELL -> lx != 6 ? Tile.FLOOR : lz == 6 ? Tile.LADDER : lz == 7 ? Tile.LADDER_POST : Tile.FLOOR;
            case CONSTRUCTION -> lx == 7 && lz == 1 && roll < 35 ? Tile.BARREL
                    : hash(x, z, 47) % 3 == 0 ? Tile.LUMBER : Tile.FLOOR;
            case PLAIN -> lx == 1 && lz == 1 && roll < (zone(cx, cz).type == ZoneType.NONE ? 2 : 8) ? Tile.BARREL : Tile.FLOOR;
            default -> room.leadsTo == null ? Tile.FLOOR : isThresholdSpot(lx, lz) ? Tile.THRESHOLD
                    : isThresholdFrame(lx, lz) ? Tile.FRAME : Tile.FLOOR;
        };
    }

    /** Level 0.2: wall that has been stripped down to its boards. */
    public boolean isBareWall(int x, int z) {
        return room(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)) == Room.CONSTRUCTION && hash(x, z, 48) % 3 == 0;
    }

    /** Whether a player can walk through the column. */
    public boolean isWalkable(int x, int z) {
        if (isWall(x, z) || isPit(x, z) || isPartition(x, z) || isSumpShaft(x, z)) return false;
        boolean manila = room(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)) == Room.MANILA
                && Math.floorMod(x, CELL * 2) != 0 && Math.floorMod(z, CELL * 2) != 0;
        if (!manila) return decor(x, z).walkable();
        return switch (manilaTile(x, z)) {
            case CORRIDOR, FLOOR, DOOR_NORTH_SOUTH, DOOR_EAST_WEST -> true;
            default -> false;
        };
    }

    public boolean westOpen(int cellX, int cellZ) {
        int cx = canonicalX(cellX, cellZ), cz = canonicalZ(cellX, cellZ);
        boolean chunkEdge = (cx & 1) == 0;
        if (chunkEdge) {
            int forced = hash(cx >> 1, cz >> 1, 3) & 1;
            if ((cz & 1) == forced) return true;
        } else if (internalOpen(cx >> 1, cz >> 1, cz & 1)) {
            return true;
        }
        return (inHall(cx, cz) && inHall(cx - 1, cz)) || chance(cx, cz, 4, 25);
    }

    public boolean northOpen(int cellX, int cellZ) {
        int cx = canonicalX(cellX, cellZ), cz = canonicalZ(cellX, cellZ);
        boolean chunkEdge = (cz & 1) == 0;
        if (chunkEdge) {
            int forced = hash(cx >> 1, cz >> 1, 5) & 1;
            if ((cx & 1) == forced) return true;
        } else if (internalOpen(cx >> 1, cz >> 1, 2 + (cx & 1))) {
            return true;
        }
        return (inHall(cx, cz) && inHall(cx, cz - 1)) || chance(cx, cz, 6, 25);
    }

    /** Internal walls 0..3 of a chunk: one is the "closed candidate", the other three are open. */
    private boolean internalOpen(int chunkX, int chunkZ, int wall) {
        return hash(chunkX, chunkZ, 7) % 4 != wall;
    }

    /** The nearest cell whose centre is safe to arrive in: no trap, pit or furniture. */
    public int[] safeCell(int cx, int cz) {
        return nearestCell(cx, cz, (x, z) -> {
            Room room = room(x, z);
            return zone(x, z).type == ZoneType.NONE && room != Room.MANILA && room != Room.PITFALL;
        });
    }

    interface CellTest {
        boolean test(int cx, int cz);
    }

    /** Like the version below, for things common enough to always be found. */
    static int[] nearestCell(int cx, int cz, CellTest test) {
        int[] cell = nearestCell(cx, cz, 128, test);
        return cell == null ? new int[] {cx, cz} : cell;
    }

    /** Searches outward in square rings. Returns null if nothing is within reach. */
    static int @Nullable [] nearestCell(int cx, int cz, int reach, CellTest test) {
        for (int radius = 0; radius < reach; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                // Only the outline of the square is new, so skip its inside.
                int step = Math.abs(dx) == radius || radius == 0 ? 1 : radius * 2;
                for (int dz = -radius; dz <= radius; dz += step) {
                    if (test.test(cx + dx, cz + dz)) return new int[] {cx + dx, cz + dz};
                }
            }
        }
        return null;
    }

    /** Only meaningful inside a Manila Room chunk: an 8x8 room, its shell, and a corridor around it. */
    public ManilaTile manilaTile(int x, int z) {
        int mx = Math.floorMod(x, CELL * 2), mz = Math.floorMod(z, CELL * 2);
        if (mx < 3 || mx > 12 || mz < 3 || mz > 12) return ManilaTile.CORRIDOR;
        if (mz == 3 && mx == 7 || mz == 12 && mx == 8) return ManilaTile.DOOR_NORTH_SOUTH;
        if (mx == 3 && mz == 8 || mx == 12 && mz == 7) return ManilaTile.DOOR_EAST_WEST;
        if (mx == 3 || mx == 12 || mz == 3 || mz == 12) return ManilaTile.WALL;
        if (mx == 5 && mz == 7) return ManilaTile.CHAIR_WEST;
        if (mx == 10 && mz == 8) return ManilaTile.CHAIR_EAST;
        boolean innerX = mx == 7 || mx == 8, innerZ = mz == 7 || mz == 8;
        if (innerX && innerZ) return mx == mz ? ManilaTile.CUPBOARD : ManilaTile.LAMP;
        // A 4x4 square without its corners: as octagonal as blocks get.
        if (innerX && (mz == 6 || mz == 9) || innerZ && (mx == 6 || mx == 9)) return ManilaTile.TABLE;
        return ManilaTile.FLOOR;
    }

    /** The one-wide doorway in the south-east corner of a room that leads to a sublevel. */
    static boolean isThresholdSpot(int lx, int lz) {
        return lx == 6 && lz == 7;
    }

    /** The solid frame that shields that doorway from the neighbouring rooms. */
    static boolean isThresholdFrame(int lx, int lz) {
        return lx == 7 && (lz == 6 || lz == 7);
    }

    /** Whether (x, z) is on the line between two cells. */
    static boolean isBorder(int x, int z) {
        return Math.floorMod(x, CELL) == 0 || Math.floorMod(z, CELL) == 0;
    }

    /** For columns where {@link #isBorder} holds: whether the wall there is solid. */
    boolean isBorderWall(int x, int z) {
        int cellX = Math.floorDiv(x, CELL), cellZ = Math.floorDiv(z, CELL);
        int cx = canonicalX(cellX, cellZ), cz = canonicalZ(cellX, cellZ);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        if (lx == 0 && lz == 0) {
            // Corner posts, removed inside halls except on a sparse pillar grid.
            boolean interior = inHall(cx, cz) && inHall(cx - 1, cz) && inHall(cx, cz - 1) && inHall(cx - 1, cz - 1);
            return !interior || ((cx & 1) == 0 && (cz & 1) == 0);
        }
        if (lx == 0) return isDoorwayWall(westOpen(cx, cz), inHall(cx, cz) && inHall(cx - 1, cz), lz, cx, cz, 8);
        return isDoorwayWall(northOpen(cx, cz), inHall(cx, cz) && inHall(cx, cz - 1), lx, cx, cz, 9);
    }

    /** Whether the column at block (x, z) is solid wall between floor and ceiling. */
    public boolean isWall(int x, int z) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        Room room = room(cx, cz);

        // The Manila Room replaces the walls inside its chunk, but not the ones around it.
        if (room == Room.MANILA && Math.floorMod(x, CELL * 2) != 0 && Math.floorMod(z, CELL * 2) != 0) {
            return manilaTile(x, z) == ManilaTile.WALL;
        }
        if (isBorder(x, z)) return isBorderWall(x, z);

        // Interior features never touch the centre cross.
        if ((lx >= 3 && lx <= 5) || (lz >= 3 && lz <= 5)) {
            // Narrow rooms squeeze the 3-wide cross down to 1 block.
            return room == Room.NARROW && lx != 4 && lz != 4;
        }
        return switch (room) {
            case HALLWAY, NARROW -> true;
            case TILTED -> lz <= lx / 3 || lz >= 6 + lx / 3;
            case PILLARS -> (lx == 2 || lx == 6) && (lz == 2 || lz == 6);
            case LOBBY -> (lx == 2 || lx == 6) && (lz == 2 || lz == 6);
            // Every corner holds a dead end, one block wide and two deep.
            case BLIND -> lz != (lz < 3 ? 2 : 6);
            // Alcoves between short pieces of wall.
            case NICHES -> lx == 2 || lx == 6;
            case STUB -> lx == (hash(cx, cz, 10) % 2 == 0 ? 2 : 6) && (hash(cx, cz, 11) % 2 == 0 ? lz <= 2 : lz >= 6);
            default -> room.leadsTo != null && isThresholdFrame(lx, lz);
        };
    }

    private boolean isDoorwayWall(boolean open, boolean hall, int offset, int cx, int cz, int salt) {
        if (!open) return true;
        if (hall || chance(cx, cz, salt, 30)) return false; // wall removed entirely
        int from = 1 + hash(cx, cz, salt + 20) % 3;  // 1..3
        int to = 5 + hash(cx, cz, salt + 40) % 3;    // 5..7
        return offset < from || offset > to;
    }

    /** Level 0 is not as flat as it looks: a pool of soaked carpet, half a block deep, with a step around it. */
    public int sunken(int x, int z) {
        if (isBorder(x, z) || room(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)) != Room.SUNKEN) return 0;
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        return lx == 1 || lx == 7 || lz == 1 || lz == 7 ? 1 : 2;
    }

    /** The shaft down into a sump, in the north-west corner of its room. */
    public boolean isSumpShaft(int x, int z) {
        return Math.floorMod(x, CELL) == 1 && Math.floorMod(z, CELL) == 1 && isSump(x, z);
    }

    public boolean isSump(int x, int z) {
        return room(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)) == Room.SUMP;
    }

    /** Waist-high walls, which block the way but not the view. */
    public boolean isPartition(int x, int z) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL), lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        if (room(cx, cz) != Room.PARTITIONED || lx == 0 || lz == 0 || lx >= 3 && lx <= 5 || lz >= 3 && lz <= 5) return false;
        return hash(cx * 2 + lx / 4, cz * 2 + lz / 4, 55) % 2 == 0 ? lx == 2 || lx == 6 : lz == 2 || lz == 6;
    }

    /** Which neighbour of an open column is wall: 0 north, 1 east, 2 south, 3 west, or -1. */
    public int wallSide(int x, int z) {
        for (int i = 0; i < 4; i++) {
            int side = (i + hash(x, z, 56)) % 4;
            if (isWall(x + LevelLayout.SIDES[side][0], z + LevelLayout.SIDES[side][1])) return side;
        }
        return -1;
    }

    /** Holes in the floor of pitfall rooms, only in the corner quadrants. */
    public boolean isPit(int x, int z) {
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        return room(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)) == Room.PITFALL
                && (lx == 1 || lx == 2 || lx == 6 || lx == 7)
                && (lz == 1 || lz == 2 || lz == 6 || lz == 7);
    }

    /** 6x6-cell zones where the lights misbehave. */
    public boolean isFlickerZone(int x, int z) {
        return chance(Math.floorDiv(x, CELL * 6), Math.floorDiv(z, CELL * 6), 12, 7);
    }

    /** Ceiling light: a two-block panel, inconsistently placed, never in pitfall rooms or blackout zones. */
    public boolean isLight(int x, int z) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        Room room = room(cx, cz);
        if (room == Room.MANILA) {
            int mx = Math.floorMod(x, CELL * 2), mz = Math.floorMod(z, CELL * 2);
            return (mx == 5 || mx == 10 || mx == 1 || mx == 14) && (mz == 5 || mz == 10);
        }
        if (room == Room.PITFALL) return false;
        // The Red Rooms are dim, and have to repeat exactly.
        if (room == Room.RED || room == Room.TALLY) return lx == 4 && lz == 4 && columnHash(x, z, 49) % 100 < 55;
        // Rooms worth noticing are always lit, even in a blackout zone.
        boolean dark = zone(cx, cz).type == ZoneType.NONE && isBlackout(cx, cz);
        if (room.leadsTo == null && (dark || !chance(cx, cz, 13, 80))) return false;
        int row = chance(cx, cz, 14, 25) ? 3 : 4;
        return lz == row && (lx == 3 || lx == 4);
    }

    public boolean isVent(int x, int z) {
        if (zone(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)).type == ZoneType.ICY) {
            return Math.floorMod(x, CELL) == 2 && Math.floorMod(z, CELL) == 2
                    && chance(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL), 15, 50);
        }
        return zone(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)).type == ZoneType.NONE
                && Math.floorMod(x, CELL) == 5 && Math.floorMod(z, CELL) == 6
                && chance(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL), 15, 8);
    }
}
