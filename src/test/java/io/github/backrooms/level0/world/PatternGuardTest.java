package io.github.backrooms.level0.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PatternGuardTest {
    private static final String[] BENT = {"X.XXX", "X.X..", "XXXXX", "..X.X", "XXX.X"}, PLUS = {"..X..", "..X..", "XXXXX", "..X..", "..X.."};

    /** Every size, stretched, mirrored, and inside out. */
    @Test
    void bentCrossesAreFound() {
        for (int sx = 1; sx <= 4; sx++) {
            for (int sz = Math.max(1, sx / 2); sz <= Math.min(4, sx * 2); sz++) {
                for (boolean mirrored : new boolean[] {false, true}) {
                    for (boolean inverted : new boolean[] {false, true}) {
                        assertTrue(!clean(BENT, sx, sz, mirrored, inverted), "missed " + sx + "x" + sz + (mirrored ? " mirrored" : "") + (inverted ? " inverted" : ""));
                        assertTrue(clean(PLUS, sx, sz, mirrored, inverted), "a plain cross is fine");
                    }
                }
            }
        }
    }

    private static boolean clean(String[] shape, int sx, int sz, boolean mirrored, boolean inverted) {
        return PatternGuard.isClean((x, z) -> {
            int i = Math.floorDiv(x - 6, sx), j = Math.floorDiv(z - 5, sz);
            boolean filled = i >= 0 && j >= 0 && i < 5 && j < 5 && shape[j].charAt(mirrored ? 4 - i : i) == 'X';
            return filled != inverted;
        }, 0, 0, 32, 32);
    }
}
