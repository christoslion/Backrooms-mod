package io.github.backrooms.level0.world;

import java.util.EnumMap;
import java.util.Map;

/** Reads {@link OutpostPlans}. No Minecraft imports. Positions count from an outpost's north-west corner. */
final class OutpostPlan {
    /** Everything one can walk over or through. All other letters are in the way. */
    private static final String WALKABLE = "GPWTX.,D";
    private static final Map<Outpost, String[]> PLANS = new EnumMap<>(Outpost.class);

    static {
        PLANS.put(Outpost.BASE_ALPHA, OutpostPlans.BASE_ALPHA.split("\n"));
        PLANS.put(Outpost.TRADERS_VAULT, OutpostPlans.TRADERS_VAULT.split("\n"));
        PLANS.put(Outpost.EL3A, OutpostPlans.EL3A.split("\n"));
        PLANS.put(Outpost.OFFICE_MARKET, OutpostPlans.OFFICE_MARKET.split("\n"));
    }

    static char at(Outpost outpost, int x, int z) {
        String[] plan = PLANS.get(outpost);
        return z < 0 || z >= plan.length || x < 0 || x >= plan[z].length() ? '.' : plan[z].charAt(x);
    }

    static boolean isWalkable(Outpost outpost, int x, int z) {
        return WALKABLE.indexOf(at(outpost, x, z)) >= 0;
    }

    /** Who starts out here: 0 nobody, 1 a resident, 2 a trader, 3 a guard, 4 somebody who walks around. */
    static int resident(Outpost outpost, int x, int z) {
        return switch (at(outpost, x, z)) {
            case 'P' -> 1;
            case 'T' -> 2;
            case 'X' -> 3;
            case 'W' -> 4;
            default -> 0;
        };
    }

    /** Which way furniture faces: away from what is behind it, or else towards open floor. An index into SIDES. */
    static int front(Outpost outpost, int x, int z) {
        int open = -1;
        for (int i = 0; i < 4; i++) {
            int[] side = LevelLayout.SIDES[i];
            if (!isWalkable(outpost, x + side[0], z + side[1])) continue;
            char behind = at(outpost, x - side[0], z - side[1]);
            if (behind == '#' || behind == '=') return i;
            if (open < 0) open = i;
        }
        return Math.max(open, 0);
    }

    private OutpostPlan() {}
}
