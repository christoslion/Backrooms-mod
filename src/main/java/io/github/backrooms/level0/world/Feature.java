package io.github.backrooms.level0.world;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Everything that can be switched off when creating a world. Each one is a game rule. */
public enum Feature {
    LEVEL_0("level_0"),
    MANILA_ROOM("manila_room"),
    RED_ROOMS("red_rooms"),
    ZENITH_STATION("level_0_1"),
    REMODELED_MESS("level_0_2"),
    ICY_ROOMS("level_0_3"),
    INFIRMARY("level_0_5"),
    REMINISCENCE("level_0_7"),
    HUB("the_hub"),
    LEVEL_1("level_1"),
    CORRUPTED_CORRIDOR("level_1_1"),
    CONCRETE_GARDEN("level_1_2"),
    MALIGNANCE("level_1_3"),
    INVERTED("level_1_5"),
    LEVEL_2("level_2"),
    LOCKED("level_2_1"),
    LEVEL_3("level_3"),
    ELECTROPOLIS("level_3_5"),
    LEVEL_4("level_4"),
    LEVEL_5("level_5"),
    CASINO("level_5_1"),
    SCENIC_VIEWS("level_5_2"),
    LIBRARY("level_5_3"),
    MONASTERIES("level_5_5"),
    LEVEL_6("level_6"),
    SNACKROOMS("level_6_1"),
    NEON_MAZE("level_6_2"),
    VANTABLACK("level_6_3"),
    PIERCE_THE_VEIL("level_6_31"),
    LEVEL_7("level_7"),
    EVACUATION("level_7_6"),
    FORSAKEN_DEBRIS("level_7_7"),
    IMPALED_OCEAN("level_7_8"),
    HADAL_ZONE("hadal_zone"),
    TARTAREAL_ZONE("tartareal_zone"),
    LEVEL_8("level_8"),
    DEAD_CAVERNS("level_8_1"),
    SANCTUM("sanctum_subterraneous"),
    LEVEL_9("level_9"),
    BLACK_MARKET("level_9_2"),
    LEVEL_10("level_10"),
    HAY_BALE_HEAVEN("level_10_2"),
    LEVEL_11("level_11"),
    REFUGE("level_11_2"),
    SUBLIMITY("sublimity"),
    LEVEL_FUN("level_fun"),
    CRIMSON_FOREST("crimson_forest"),
    KITTYS_HOUSE("level_974"),
    LEVEL_RUN("level_run"),
    GREY_JUNGLE("level_0zero"),
    BASE_ALPHA("base_alpha"),
    TRADERS_VAULT("traders_vault"),
    EL3A("el3a"),
    OFFICE_MARKET("office_market");

    public static final Set<Feature> ALL = Collections.unmodifiableSet(EnumSet.allOf(Feature.class));

    public final String id;

    Feature(String id) {
        this.id = id;
    }
}
