package io.github.backrooms.level0.world;

/**
 * The places that have a dimension of their own. The Red Rooms, Level 0.2 and Level 0.3 are not
 * here: they are zones inside Level 0, see {@link Level0Layout.Zone}.
 */
public enum Sublevel {
    ZENITH("level_0_1", 1, Feature.ZENITH_STATION),
    INFIRMARY("level_0_5", 4, Feature.INFIRMARY),
    REMINISCENCE("level_0_7", 5, Feature.REMINISCENCE),
    HUB("the_hub", 7, Feature.HUB);

    /** Path of the dimension id, and the "sublevel" value in its dimension JSON. */
    public final String id;
    /** Keeps each maze different. Changing a salt changes every existing world. */
    final int salt;
    public final Feature feature;

    Sublevel(String id, int salt, Feature feature) {
        this.id = id;
        this.salt = salt;
        this.feature = feature;
    }

    public static Sublevel byId(String id) {
        for (Sublevel sublevel : values()) {
            if (sublevel.id.equals(id)) return sublevel;
        }
        throw new IllegalArgumentException("Unknown sublevel: " + id);
    }
}
