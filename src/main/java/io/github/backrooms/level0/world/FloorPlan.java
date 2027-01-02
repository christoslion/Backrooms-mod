package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.Nullable;

/**
 * An endless floor of a building. No Minecraft imports. Every tile is cut up by hand, so to speak: unevenly, again
 * and again, with a corridor now and then, until the pieces are rooms. No two have the same outline, and every cut gets
 * at least one door, so everything stays connected.
 *
 * <p>All positions in here are inside a tile, from 0 to its size. Row and column 0 are the walls to the neighbours.
 */
final class FloorPlan {
    /**
     * @param tile     blocks per tile
     * @param min      the smallest room, in blocks
     * @param corridor how wide corridors are, or 0 for none
     * @param streets  chance in percent that a cut is a corridor
     * @param grand    chance in percent that a big piece is left as it is
     * @param lift     how many blocks higher than the lowest room others can be
     * @param tower    whether every tile has a stairwell in its corner
     * @param wide     chance in percent that an opening is three blocks wide
     * @param towerZ   how long the stairwell is. Storeys that are further apart need a longer one
     */
    record Style(int tile, int min, int corridor, int streets, int grand, int lift, boolean tower, int wide, int towerZ) {
        Style(int tile, int min, int corridor, int streets, int grand, int lift, boolean tower, int wide) {
            this(tile, min, corridor, streets, grand, lift, tower, wide, 16);
        }
    }

    /** How wide the stairwell is, without its walls. */
    static final int TOWER_X = 8;
    private static final int KEEP = 2048;

    static final class Room {
        final int index, x0, z0, x1, z1, hash;
        final boolean street, tower;
        /** Blocks above the lowest floor. */
        final int floor;

        private Room(int index, int x0, int z0, int x1, int z1, boolean street, boolean tower, int floor, int hash) {
            this.index = index;
            this.x0 = x0;
            this.z0 = z0;
            this.x1 = x1;
            this.z1 = z1;
            this.street = street;
            this.tower = tower;
            this.floor = floor;
            this.hash = hash;
        }

        int width() {
            return x1 - x0 + 1;
        }

        int depth() {
            return z1 - z0 + 1;
        }

        int area() {
            return width() * depth();
        }

        int midX() {
            return (x0 + x1) / 2;
        }

        int midZ() {
            return (z0 + z1) / 2;
        }

        /** A number that is always the same for this room. */
        int roll(int salt, int bound) {
            return Math.floorMod(hash * 31 + salt * 7919 ^ hash >>> 9 + salt % 7, bound);
        }
    }

    /** A hole in a wall, in the middle of its width. Doors through a wall along z are crossed along x. */
    private record Opening(int x, int z, boolean alongX, int floor, int reach) {}

    /** Where rooms are, before any doors. */
    private record Shell(Room[] rooms, byte[] room, List<Opening> inner) {}

    /** One finished tile. */
    final class Tile {
        final Room[] rooms;
        private final byte[] room, rise, open;
        private final boolean[] clear;
        private final boolean[] wide;

        private Tile(Shell shell, List<Opening> openings) {
            int size = style.tile;
            rooms = shell.rooms;
            room = shell.room;
            rise = new byte[size * size];
            open = new byte[size * size];
            clear = new boolean[size * size];
            wide = new boolean[size * size];
            Arrays.fill(open, (byte) -1);
            for (Opening opening : openings) carve(opening);
        }

        private void carve(Opening o) {
            int size = style.tile;
            for (int w = -o.reach; w <= o.reach; w++) {
                int x = o.alongX ? o.x : o.x + w, z = o.alongX ? o.z + w : o.z;
                if (x < size && z < size && x >= 0 && z >= 0) {
                    open[x + z * size] = (byte) o.floor;
                    wide[x + z * size] = o.reach > 0;
                }
                for (int side = -1; side <= 1; side += 2) {
                    int px = o.alongX ? x + side : x, pz = o.alongX ? z : z + side;
                    if (px < 1 || pz < 1 || px >= size || pz >= size || room[px + pz * size] < 0) continue;
                    Room r = rooms[room[px + pz * size]];
                    for (int k = 1; k < o.floor - r.floor; k++) {
                        int sx = o.alongX ? x + side * k : x, sz = o.alongX ? z : z + side * k;
                        int i = sx + sz * size;
                        rise[i] = (byte) Math.max(rise[i], o.floor - r.floor - k);
                    }
                    path(r, px, pz, o.alongX);
                }
            }
        }

        /** Keeps a way free from a door to the middle of the room. */
        private void path(Room r, int x, int z, boolean alongX) {
            int mx = r.midX(), mz = r.midZ();
            if (alongX) {
                line(x, z, mx, z);
                line(mx, z, mx, mz);
            } else {
                line(x, z, x, mz);
                line(x, mz, mx, mz);
            }
        }

        private void line(int x0, int z0, int x1, int z1) {
            for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
                for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) clear[x + z * style.tile] = true;
            }
        }

        /** Null inside a wall. */
        @Nullable Room room(int lx, int lz) {
            int index = room[lx + lz * style.tile];
            return index < 0 ? null : rooms[index];
        }

        /** Steps in front of a door that is higher than the room. */
        int rise(int lx, int lz) {
            return rise[lx + lz * style.tile];
        }

        /** The floor of the opening in this piece of wall, or -1. */
        int opening(int lx, int lz) {
            return open[lx + lz * style.tile];
        }

        int size() {
            return style.tile;
        }

        boolean isWide(int lx, int lz) {
            return wide[lx + lz * style.tile];
        }

        /** Whether furniture would be in the way. */
        boolean isClear(int lx, int lz) {
            return clear[lx + lz * style.tile] || rise[lx + lz * style.tile] > 0;
        }
    }

    final Style style;
    private final Sites.Hash hash;
    private final int salt;
    private final ConcurrentHashMap<Long, Shell> shells = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Tile> tiles = new ConcurrentHashMap<>();

    FloorPlan(Style style, Sites.Hash hash, int salt) {
        this.style = style;
        this.hash = hash;
        this.salt = salt;
    }

    Tile at(int x, int z) {
        return tile(Math.floorDiv(x, style.tile), Math.floorDiv(z, style.tile));
    }

    int local(int v) {
        return Math.floorMod(v, style.tile);
    }

    Tile tile(int tx, int tz) {
        long key = key(tx, tz);
        Tile known = tiles.get(key);
        if (known != null) return known;
        Shell shell = shell(tx, tz);
        List<Opening> openings = new ArrayList<>(shell.inner);
        // The walls shared with the neighbours. West and north belong to this tile, the others only bring steps.
        border(openings, shell(tx - 1, tz), shell, true, 0, tx, tz);
        border(openings, shell, shell(tx + 1, tz), true, style.tile, tx + 1, tz);
        border(openings, shell(tx, tz - 1), shell, false, 0, tx, tz);
        border(openings, shell, shell(tx, tz + 1), false, style.tile, tx, tz + 1);
        Tile tile = new Tile(shell, openings);
        if (tiles.size() > KEEP) tiles.clear();
        tiles.put(key, tile);
        return tile;
    }

    private static long key(int tx, int tz) {
        return (long) tx << 32 ^ tz & 0xFFFFFFFFL;
    }

    private Shell shell(int tx, int tz) {
        long key = key(tx, tz);
        Shell known = shells.get(key);
        if (known != null) return known;
        Shell shell = new Cutter(tx, tz).cut();
        if (shells.size() > KEEP) shells.clear();
        shells.put(key, shell);
        return shell;
    }

    /** Two or three doors between neighbouring tiles. Both of them work this out, and get the same answer. */
    private void border(List<Opening> openings, Shell low, Shell high, boolean alongX, int at, int tx, int tz) {
        int size = style.tile, salt = this.salt + (alongX ? 40 : 50);
        int found = 0;
        for (int part = 0; part < 3; part++) {
            int from = 2 + part * (size - 4) / 3, length = (size - 4) / 3;
            for (int i = 0; i < length; i++) {
                int t = from + (hash.of(tx * 8 + part, tz, salt) + i) % length;
                Room a = roomAt(low, alongX ? size - 1 : t, alongX ? t : size - 1), b = roomAt(high, alongX ? 1 : t, alongX ? t : 1);
                if (a == null || b == null || a.tower || b.tower) continue;
                // The middle one is not always there.
                if (part == 1 && found > 0 && hash.of(tx, tz, salt + 2) % 2 == 0) break;
                int reach = reach(low, high, alongX, t, a, b, tx, tz);
                openings.add(new Opening(alongX ? at : t, alongX ? t : at, alongX, Math.max(a.floor, b.floor), reach));
                found++;
                break;
            }
        }
    }

    private int reach(Shell low, Shell high, boolean alongX, int t, Room a, Room b, int tx, int tz) {
        if (hash.of(tx * 97 + t, tz, salt + 60) % 100 >= style.wide) return 0;
        int size = style.tile;
        for (int w = -2; w <= 2; w++) {
            if (t + w < 1 || t + w >= size) return 0;
            if (roomAt(low, alongX ? size - 1 : t + w, alongX ? t + w : size - 1) != a || roomAt(high, alongX ? 1 : t + w, alongX ? t + w : 1) != b) return 0;
        }
        return 1;
    }

    private @Nullable Room roomAt(Shell shell, int x, int z) {
        int index = shell.room[x + z * style.tile];
        return index < 0 ? null : shell.rooms[index];
    }

    /** Cuts one tile into rooms. */
    private final class Cutter {
        private final int tx, tz, size = style.tile;
        private final List<Room> rooms = new ArrayList<>();
        private final byte[] grid = new byte[size * size];
        private final List<int[]> cuts = new ArrayList<>();
        private int step;

        private Cutter(int tx, int tz) {
            this.tx = tx;
            this.tz = tz;
            Arrays.fill(grid, (byte) -1);
        }

        private int roll(int bound) {
            return hash.of(tx * 4099 + step++, tz, salt) % bound;
        }

        private Shell cut() {
            if (style.tower) {
                int wx = TOWER_X + 1, wz = style.towerZ + 1;
                room(1, 1, TOWER_X, style.towerZ, false, true);
                split(1, wz + 1, TOWER_X, size - 1, 2);
                cuts.add(new int[] {0, wz, 1, TOWER_X, 1});
                split(wx + 1, 1, size - 1, size - 1, 0);
                cuts.add(new int[] {1, wx, 1, size - 1, 1});
                cuts.add(new int[] {1, wx, 1, style.towerZ, 0});
            } else {
                split(1, 1, size - 1, size - 1, 0);
            }
            List<Opening> openings = new ArrayList<>();
            Shell shell = new Shell(rooms.toArray(new Room[0]), grid, openings);
            for (int[] cut : cuts) doors(shell, openings, cut);
            return shell;
        }

        private void room(int x0, int z0, int x1, int z1, boolean street, boolean tower) {
            int index = rooms.size();
            int lift = style.lift == 0 || tower || roll(100) < (street ? 75 : 45) ? 0 : 1 + roll(style.tower ? Math.min(2, style.lift) : style.lift);
            rooms.add(new Room(index, x0, z0, x1, z1, street, tower, lift, hash.of(tx * 131 + index, tz, salt + 7) & 0xFFFFFF));
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) grid[x + z * size] = (byte) index;
            }
        }

        private void split(int x0, int z0, int x1, int z1, int level) {
            int w = x1 - x0 + 1, d = z1 - z0 + 1, min = style.min;
            boolean canX = w >= min * 2 + 1, canZ = d >= min * 2 + 1;
            boolean big = Math.max(w, d) > min * 5 || w * d > min * min * 14;
            boolean thin = Math.max(w, d) > Math.min(w, d) * 3;
            if (!canX && !canZ || !big && !thin && level > 0 && roll(100) < style.grand || rooms.size() > 110) {
                room(x0, z0, x1, z1, false, false);
                return;
            }
            boolean alongX = canX && (!canZ || (w > d * 1.3 || d <= w * 1.3 && roll(2) == 0));
            int length = alongX ? w : d, start = alongX ? x0 : z0;
            int lane = style.corridor;
            if (lane > 0 && length >= min * 2 + lane + 2 && level < 4 && roll(100) < style.streets) {
                // A corridor right through, off centre.
                int at = start + min + 1 + roll(length - min * 2 - lane - 1);
                if (alongX) {
                    split(x0, z0, at - 2, z1, level + 1);
                    split(at + lane + 1, z0, x1, z1, level + 1);
                    room(at, z0, at + lane - 1, z1, true, false);
                } else {
                    split(x0, z0, x1, at - 2, level + 1);
                    split(x0, at + lane + 1, x1, z1, level + 1);
                    room(x0, at, x1, at + lane - 1, true, false);
                }
                cuts.add(new int[] {alongX ? 1 : 0, at - 1, alongX ? z0 : x0, alongX ? z1 : x1, 2});
                cuts.add(new int[] {alongX ? 1 : 0, at + lane, alongX ? z0 : x0, alongX ? z1 : x1, 2});
                return;
            }
            int at = start + min + roll(length - min * 2);
            if (alongX) {
                split(x0, z0, at - 1, z1, level + 1);
                split(at + 1, z0, x1, z1, level + 1);
            } else {
                split(x0, z0, x1, at - 1, level + 1);
                split(x0, at + 1, x1, z1, level + 1);
            }
            cuts.add(new int[] {alongX ? 1 : 0, at, alongX ? z0 : x0, alongX ? z1 : x1, 1});
        }

        /** cut: {1 if the wall runs along z, its position, from, to, 2 if it is the wall of a corridor}. */
        private void doors(Shell shell, List<Opening> openings, int[] cut) {
            boolean alongX = cut[0] == 1;
            int at = cut[1];
            // Pieces of the wall with the same two rooms on either side.
            List<int[]> runs = new ArrayList<>();
            int from = -1;
            Room a = null, b = null;
            for (int t = cut[2]; t <= cut[3] + 1; t++) {
                Room low = t > cut[3] ? null : roomAt(shell, alongX ? at - 1 : t, alongX ? t : at - 1);
                Room high = t > cut[3] ? null : roomAt(shell, alongX ? at + 1 : t, alongX ? t : at + 1);
                boolean usable = low != null && high != null;
                if (from >= 0 && (!usable || low != a || high != b)) {
                    runs.add(new int[] {from, t - 1});
                    from = -1;
                }
                if (usable && from < 0) {
                    from = t;
                    a = low;
                    b = high;
                }
            }
            if (runs.isEmpty()) return;
            int sure = roll(runs.size());
            for (int i = 0; i < runs.size(); i++) {
                int[] run = runs.get(i);
                int length = run[1] - run[0] + 1;
                int chance = cut[4] == 2 ? (length < 3 ? 0 : 82) : 38;
                if (i != sure && roll(100) >= chance) continue;
                // Long walls of corridors get a door every so often.
                int count = cut[4] == 2 || cut[4] == 1 ? 1 + (length > 26 ? 1 : 0) : 1;
                for (int k = 0; k < count; k++) {
                    int part = length / count, margin = part > 6 ? 2 : part > 2 ? 1 : 0;
                    int t = run[0] + k * part + margin + roll(Math.max(1, part - margin * 2));
                    Room low = roomAt(shell, alongX ? at - 1 : t, alongX ? t : at - 1), high = roomAt(shell, alongX ? at + 1 : t, alongX ? t : at + 1);
                    boolean wide = t - 2 >= run[0] && t + 2 <= run[1] && roll(100) < style.wide;
                    openings.add(new Opening(alongX ? at : t, alongX ? t : at, alongX, Math.max(low.floor, high.floor), wide ? 1 : 0));
                }
            }
        }
    }
}
