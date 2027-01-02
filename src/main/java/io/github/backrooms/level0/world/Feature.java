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
