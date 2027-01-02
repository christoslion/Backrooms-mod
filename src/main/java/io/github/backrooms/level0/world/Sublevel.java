package io.github.backrooms.level0.world;

import org.jspecify.annotations.Nullable;

/**
 * The places that have a dimension of their own. The Red Rooms, Level 0.2 and Level 0.3 are not
 * here: they are zones inside Level 0, see {@link Level0Layout.Zone}. Level 1.2 is a region of Level 1
 * and Level 2.1 a region of Level 2, see {@link LevelLayout}. Since 0.9.3 some of these lie inside another one,
 * see {@link #host}. Their old dimensions still exist, for whatever people have built there.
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
    LEVEL_4("level_4", 18, Feature.LEVEL_4),
    LEVEL_5("level_5", 21, Feature.LEVEL_5),
    CASINO("level_5_1", 22, Feature.CASINO),
    SCENIC_VIEWS("level_5_2", 23, Feature.SCENIC_VIEWS),
    LIBRARY("level_5_3", 24, Feature.LIBRARY),
    MONASTERIES("level_5_5", 25, Feature.MONASTERIES),
    LEVEL_6("level_6", 31, Feature.LEVEL_6),
    SNACKROOMS("level_6_1", 32, Feature.SNACKROOMS),
    NEON_MAZE("level_6_2", 33, Feature.NEON_MAZE),
    VANTABLACK("level_6_3", 34, Feature.VANTABLACK),
    PIERCE_THE_VEIL("level_6_31", 35, Feature.PIERCE_THE_VEIL),
    LEVEL_7("level_7", 41, Feature.LEVEL_7),
    EVACUATION("level_7_6", 42, Feature.EVACUATION),
    FORSAKEN_DEBRIS("level_7_7", 43, Feature.FORSAKEN_DEBRIS),
    IMPALED_OCEAN("level_7_8", 44, Feature.IMPALED_OCEAN),
    HADAL_ZONE("hadal_zone", 45, Feature.HADAL_ZONE),
    TARTAREAL_ZONE("tartareal_zone", 46, Feature.TARTAREAL_ZONE),
    LEVEL_8("level_8", 51, Feature.LEVEL_8),
    DEAD_CAVERNS("level_8_1", 52, Feature.DEAD_CAVERNS),
    SANCTUM("sanctum_subterraneous", 53, Feature.SANCTUM),
    LEVEL_9("level_9", 61, Feature.LEVEL_9),
    BLACK_MARKET("level_9_2", 62, Feature.BLACK_MARKET),
    LEVEL_10("level_10", 71, Feature.LEVEL_10),
    HAY_BALE_HEAVEN("level_10_2", 72, Feature.HAY_BALE_HEAVEN),
    LEVEL_11("level_11", 81, Feature.LEVEL_11),
    REFUGE("level_11_2", 82, Feature.REFUGE),
    SUBLIMITY("sublimity", 91, Feature.SUBLIMITY),
    LEVEL_FUN("level_fun", 92, Feature.LEVEL_FUN),
    CRIMSON_FOREST("crimson_forest", 93, Feature.CRIMSON_FOREST),
    KITTYS_HOUSE("level_974", 94, Feature.KITTYS_HOUSE),
    LEVEL_RUN("level_run", 95, Feature.LEVEL_RUN),
    /** The first part of TH3 SH4DY GR3Y, see {@link ShadyGrey}. */
    GREY_JUNGLE("level_0zero", 101, Feature.GREY_JUNGLE);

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

    /** Levels 1 to 4 and what belongs to them. Those are laid out by {@link LevelLayout}. For the acts of the story, see {@link io.github.backrooms.level0.player.Act}. */
    public boolean hasLayout() {
        return ordinal() > HUB.ordinal() && ordinal() < LEVEL_5.ordinal();
    }

    /** The level that this one has been moved into, as a {@link Zone}, or null if it is a dimension of its own. */
    public @Nullable Sublevel host() {
        return switch (this) {
            case IMPALED_OCEAN -> LEVEL_7;
            case DEAD_CAVERNS, SANCTUM -> LEVEL_8;
            case BLACK_MARKET -> LEVEL_9;
            case LEVEL_11, HAY_BALE_HEAVEN, REFUGE -> LEVEL_10;
            default -> null;
        };
    }

    /** Level 5 and everything after it in this list. Each of those is a {@link Realm}. */
    public boolean hasRealm() {
        return ordinal() >= LEVEL_5.ordinal();
    }

    public static Sublevel byId(String id) {
        for (Sublevel sublevel : values()) {
            if (sublevel.id.equals(id)) return sublevel;
        }
        throw new IllegalArgumentException("Unknown sublevel: " + id);
    }
}
