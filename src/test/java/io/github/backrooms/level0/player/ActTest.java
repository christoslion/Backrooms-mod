package io.github.backrooms.level0.player;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.backrooms.level0.world.Feature;
import org.junit.jupiter.api.Test;

class ActTest {
    private static final Path ADVANCEMENTS = Path.of("src/main/resources/data/backrooms_level0/advancement");
    private static final Pattern PARENT = Pattern.compile("\"parent\": ?\"backrooms_level0:(\\w+)\"");

    /** Sub-levels go with the level that they belong to, and the iconic places with the second act. */
    @Test
    void everyPlaceIsInTheRightAct() {
        for (Feature place : Feature.values()) {
            Matcher number = Pattern.compile("level_(\\d+)_\\d+").matcher(place.id);
            if (number.matches()) check(place, Integer.parseInt(number.group(1)) <= 4 ? Act.ONE : Act.TWO);
        }
        for (Feature place : new Feature[] {Feature.LEVEL_0, Feature.LEVEL_4, Feature.MANILA_ROOM, Feature.RED_ROOMS, Feature.HUB, Feature.BASE_ALPHA, Feature.TRADERS_VAULT}) check(place, Act.ONE);
        for (Feature place : new Feature[] {Feature.LEVEL_5, Feature.LEVEL_11, Feature.SUBLIMITY, Feature.LEVEL_FUN, Feature.CRIMSON_FOREST, Feature.KITTYS_HOUSE, Feature.LEVEL_RUN, Feature.SNACKROOMS}) check(place, Act.TWO);
        assertTrue(Act.ONE.places().size() + Act.TWO.places().size() == Feature.values().length, "a place has no act");
    }

    /** "Entered this place" hangs somewhere below the act that the place is in. */
    @Test
    void advancementsFollowTheActs() throws IOException {
        for (Feature place : Feature.values()) {
            try (var files = Files.list(ADVANCEMENTS)) {
                for (Path file : files.toList()) {
                    if (!Files.readString(file).contains("\"event\": \"entered_" + place.id + "\"")) continue;
                    String name = file.getFileName().toString().replace(".json", "");
                    if (name.equals("root")) continue;
                    while (!name.startsWith("act_")) {
                        Matcher parent = PARENT.matcher(Files.readString(ADVANCEMENTS.resolve(name + ".json")));
                        assertTrue(parent.find(), file + " is in no act");
                        name = parent.group(1);
                        if (name.equals("root")) break;
                    }
                    assertTrue(name.equals("act_" + Act.of(place).number), file.getFileName() + " is under " + name + ", but " + place + " is in " + Act.of(place));
                }
            }
        }
    }

    private static void check(Feature place, Act act) {
        assertTrue(Act.of(place) == act, place + " is in act " + Act.of(place));
    }
}
