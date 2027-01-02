package io.github.backrooms.level0.world;

import java.util.concurrent.ConcurrentHashMap;

/** An endless maze of cells. No Minecraft imports. Every block of cells is a real maze of its own, and has a way into each of its neighbours. */
final class Labyrinth {
    private static final int BLOCK = 6, KEEP = 2048;
    /** Bit 1: open to the west. Bit 2: open to the north. */
    private final ConcurrentHashMap<Long, byte[]> blocks = new ConcurrentHashMap<>();
    private final Sites.Hash hash;
    private final int salt, loops;

    /** loops: how many more walls are missing than necessary, in percent. */
    Labyrinth(Sites.Hash hash, int salt, int loops) {
        this.hash = hash;
        this.salt = salt;
        this.loops = loops;
    }

    boolean westOpen(int cx, int cz) {
        return (cell(cx, cz) & 1) != 0;
    }

    boolean northOpen(int cx, int cz) {
        return (cell(cx, cz) & 2) != 0;
    }

    private int cell(int cx, int cz) {
        int bx = Math.floorDiv(cx, BLOCK), bz = Math.floorDiv(cz, BLOCK);
        long key = (long) bx << 32 ^ bz & 0xFFFFFFFFL;
        byte[] cells = blocks.get(key);
        if (cells == null) {
            cells = dig(bx, bz);
            if (blocks.size() > KEEP) blocks.clear();
            blocks.put(key, cells);
        }
        return cells[Math.floorMod(cx, BLOCK) + Math.floorMod(cz, BLOCK) * BLOCK];
    }

    private byte[] dig(int bx, int bz) {
        byte[] cells = new byte[BLOCK * BLOCK];
        boolean[] seen = new boolean[BLOCK * BLOCK];
        int[] path = new int[BLOCK * BLOCK];
        int depth = 0, step = 0;
        path[0] = hash.of(bx, bz, salt) % path.length;
        seen[path[0]] = true;
        while (depth >= 0) {
            int at = path[depth], x = at % BLOCK, z = at / BLOCK, first = hash.of(bx * 977 + step++, bz, salt + 1) % 4, next = -1;
            for (int i = 0; i < 4 && next < 0; i++) {
                int side = (first + i) % 4, nx = x + (side == 0 ? -1 : side == 1 ? 1 : 0), nz = z + (side == 2 ? -1 : side == 3 ? 1 : 0);
                if (nx < 0 || nz < 0 || nx >= BLOCK || nz >= BLOCK || seen[nx + nz * BLOCK]) continue;
                next = nx + nz * BLOCK;
                // The wall belongs to the cell on its east or south side.
                if (side < 2) cells[side == 0 ? at : next] |= 1;
                else cells[side == 2 ? at : next] |= 2;
            }
            if (next < 0) {
                depth--;
            } else {
                seen[next] = true;
                path[++depth] = next;
            }
        }
        cells[hash.of(bx, bz, salt + 2) % BLOCK * BLOCK] |= 1;
        cells[hash.of(bx, bz, salt + 3) % BLOCK] |= 2;
        for (int i = 0; i < cells.length; i++) {
            if (hash.of(bx * BLOCK + i, bz, salt + 4) % 100 < loops) cells[i] |= 1;
            if (hash.of(bx * BLOCK + i, bz, salt + 5) % 100 < loops) cells[i] |= 2;
        }
        return cells;
    }
}
