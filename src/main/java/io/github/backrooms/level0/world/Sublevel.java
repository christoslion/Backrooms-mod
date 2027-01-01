package io.github.backrooms.level0.world;

/** The places reachable from Level 0 that have a dimension of their own. */
public enum Sublevel {
    ZENITH("level_0_1"),
    REMODELED("level_0_2"),
    ICY("level_0_3"),
    INFIRMARY("level_0_5"),
    REMINISCENCE("level_0_7"),
    RED_ROOMS("red_rooms");

    /** Path of the dimension id, and the "sublevel" value in its dimension JSON. */
    public final String id;

    Sublevel(String id) {
        this.id = id;
    }

    public static Sublevel byId(String id) {
        for (Sublevel sublevel : values()) {
            if (sublevel.id.equals(id)) return sublevel;
        }
        throw new IllegalArgumentException("Unknown sublevel: " + id);
    }
}
