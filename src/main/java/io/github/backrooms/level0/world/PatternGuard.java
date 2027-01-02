package io.github.backrooms.level0.world;

/**
 * Looks for one shape that must never turn up in a floor plan by accident: a cross whose four arms all bend the same way. Every
 * size, every proportion and both directions count, and it does not matter whether the shape itself or what is around it is filled.
 * No Minecraft imports.
 */
final class PatternGuard {
    interface Mask {
        boolean at(int x, int z);
    }

    private static final int LARGEST = 6;
    /** With arms of two and of three times their own thickness. */
    private static final boolean[][][] SHAPES = {shape(2), shape(3)};

    private static boolean[][] shape(int arm) {
        int size = arm * 2 + 1;
        boolean[][] shape = new boolean[size][size];
        for (int i = 0; i < size; i++) {
            shape[arm][i] = shape[i][arm] = true;
            if (i > arm) shape[i][0] = shape[0][size - 1 - i] = true;
            if (i < arm) shape[i][size - 1] = shape[size - 1][size - 1 - i] = true;
        }
        return shape;
    }

    /** Both corners are included. */
    static boolean isClean(Mask mask, int x0, int z0, int x1, int z1) {
        for (boolean[][] shape : SHAPES) {
            int size = shape.length;
            for (int sx = 1; sx <= LARGEST && size * sx <= x1 - x0 + 1; sx++) {
                // Stretched a little it is still the same thing.
                for (int sz = Math.max(1, sx / 2); sz <= Math.min(LARGEST, sx * 2) && size * sz <= z1 - z0 + 1; sz++) {
                    for (int x = x0; x + size * sx - 1 <= x1; x++) {
                        for (int z = z0; z + size * sz - 1 <= z1; z++) {
                            boolean filled = mask.at(x + size / 2 * sx, z + size / 2 * sz);
                            if (matches(mask, shape, x, z, sx, sz, filled, false) || matches(mask, shape, x, z, sx, sz, filled, true)) return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private static boolean matches(Mask mask, boolean[][] shape, int x, int z, int sx, int sz, boolean filled, boolean mirrored) {
        int size = shape.length;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                boolean wanted = shape[mirrored ? size - 1 - i : i][j] == filled;
                for (int a = 0; a < sx; a++) {
                    for (int b = 0; b < sz; b++) if (mask.at(x + i * sx + a, z + j * sz + b) != wanted) return false;
                }
            }
        }
        return true;
    }

    private PatternGuard() {}
}
