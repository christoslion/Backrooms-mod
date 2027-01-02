package io.github.backrooms.level0.world;

/**
 * Where rare things are. No Minecraft imports. The real one, {@link WorldRecords}, remembers every
 * answer it has given, because chunks that exist must never disagree with chunks that do not.
 */
public interface Placement {
    /** Any square of this many blocks holds a main exit, wherever it lies. */
    int DEFAULT_EXIT_WINDOW = 1000;
    int MIN_EXIT_WINDOW = 200;

    /** In thousandths: the chance at the origin, the most it grows to, and what is left once one has been found. */
    int CHANCE_NEAR = 50, CHANCE_FAR = 600, CHANCE_FOUND = 15;
    /** Blocks from the origin at which the chance stops growing. */
    int FAR = 6000;

    /** Blue arrows lead to an outpost from this far away, measured from its middle. */
    int OUTPOST_ARROWS = 170;

    /** Outposts are this far from the origin, in blocks. */
    int OUTPOST_MIN = 600, OUTPOST_MAX = 1500;

    /**
     * Whether one possible spot for a sub-level is really used.
     *
     * @param roll     0 to 999, always the same for this spot
     * @param distance blocks from the origin
     */
    boolean exists(Feature what, int tileX, int tileZ, int roll, double distance);

    /** The same answer, but without making it final. For questions about places that nobody has been near. */
    default boolean wouldExist(Feature what, int tileX, int tileZ, int roll, double distance) {
        return exists(what, tileX, tileZ, roll, distance);
    }

    /** The north-west cell of an outpost, given the position its seed suggests. */
    int[] outpost(Outpost outpost, int[] suggested);

    /** The middle of something there is only one of, given the position its seed suggests. */
    default int[] unique(String id, int[] suggested) {
        return suggested;
    }

    /**
     * Whether this world is older than the places that exist only once. Those keep clear of what people have
     * already explored then, because nothing can be built into chunks that exist.
     */
    default boolean isOld() {
        return false;
    }

    /** See {@link #DEFAULT_EXIT_WINDOW}. */
    int exitWindow();

    static int chance(double distance, boolean found) {
        if (found) return CHANCE_FOUND;
        return CHANCE_NEAR + (int) ((CHANCE_FAR - CHANCE_NEAR) * Math.min(1.0, distance / FAR));
    }

    /** Depends on nothing but the seed, as if nobody ever found anything. */
    Placement SEEDED = new Placement() {
        @Override
        public boolean exists(Feature what, int tileX, int tileZ, int roll, double distance) {
            return roll < chance(distance, false);
        }

        @Override
        public int[] outpost(Outpost outpost, int[] suggested) {
            return suggested;
        }

        @Override
        public int exitWindow() {
            return DEFAULT_EXIT_WINDOW;
        }
    };
}
