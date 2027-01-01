package io.github.backrooms.level0.world;

/**
 * The places that have a dimension of their own. The Red Rooms, Level 0.2 and Level 0.3 are not
 * here: they are zones inside Level 0, see {@link Level0Layout.Zone}. Level 1.2 is a region of Level 1
 * and Level 2.1 a region of Level 2, see {@link LevelLayout}.
 */
public enum Sublevel {
    ZENITH("level_0_1", 1, Feature.ZENITH_STATION),
    INFIRMARY("level_0_5", 4, Feature.INFIRMARY),
    REMINISCENCE("level_0_7", 5, Feature.REMINISCENCE),
    HUB("the_hub", 7, Feature.HUB),
    LEVEL_1("level_1", 11, Feature.LEVEL_1),
    CORRIDOR("level_1_1", 12, Feature.CORRUPTED_CORRIDOR),
    MALIGNANCE("level_1_3", 13, Feature.MALIGNANCE),
    INVERTED("level_1_5", 14, Feature.INVERTED),
    LEVEL_2("level_2", 15, Feature.LEVEL_2),
    LEVEL_3("level_3", 16, Feature.LEVEL_3),
    ELECTROPOLIS("level_3_5", 17, Feature.ELECTROPOLIS),
    LEVEL_4("level_4", 18, Feature.LEVEL_4);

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

    /** Level 1 and everything after it. Those are laid out by {@link LevelLayout}. */
    public boolean isBeyondLevel0() {
        return ordinal() > HUB.ordinal();
    }

    public static Sublevel byId(String id) {
        for (Sublevel sublevel : values()) {
            if (sublevel.id.equals(id)) return sublevel;
        }
        throw new IllegalArgumentException("Unknown sublevel: " + id);
    }
}
