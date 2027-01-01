package io.github.backrooms.level0.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;

import org.junit.jupiter.api.Test;

class Level0LayoutTest {
    /** Every cell centre in a large area must be walkable from every other. */
    @Test
    void allCellCentresAreConnected() {
        for (long seed = 0; seed < 40; seed++) {
            Level0Layout layout = new Level0Layout(seed * 7919L - 100);
            int min = -256, size = 512;
            boolean[] seen = new boolean[size * size];
            ArrayDeque<int[]> queue = new ArrayDeque<>();
            queue.add(new int[] {4 - min, 4 - min});
            seen[(4 - min) * size + 4 - min] = true;
            int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            while (!queue.isEmpty()) {
                int[] at = queue.poll();
                for (int[] step : steps) {
                    int x = at[0] + step[0], z = at[1] + step[1];
                    if (x < 0 || z < 0 || x >= size || z >= size || seen[x * size + z]) continue;
                    if (layout.isWall(x + min, z + min) || layout.isPit(x + min, z + min)) continue;
                    seen[x * size + z] = true;
                    queue.add(new int[] {x, z});
                }
            }
            for (int x = 4; x < size; x += Level0Layout.CELL) {
                for (int z = 4; z < size; z += Level0Layout.CELL) {
                    assertTrue(seen[x * size + z], "sealed cell at " + (x + min) + "," + (z + min) + " seed " + seed);
                }
            }
        }
    }
}
