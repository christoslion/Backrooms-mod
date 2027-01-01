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
    HUB("the_hub");

    public static final Set<Feature> ALL = Collections.unmodifiableSet(EnumSet.allOf(Feature.class));

    public final String id;

    Feature(String id) {
        this.id = id;
    }
}
