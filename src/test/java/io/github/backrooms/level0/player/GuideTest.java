package io.github.backrooms.level0.player;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import io.github.backrooms.level0.world.Feature;
import org.junit.jupiter.api.Test;

class GuideTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/backrooms_level0");

    /** Every place needs a square of its own, a picture and something to read. */
    @Test
    void everyPlaceHasAPage() throws IOException {
        String language = Files.readString(ASSETS.resolve("lang/en_us.json"));
        Set<String> positions = new HashSet<>();
        for (Feature place : Feature.values()) {
            Guide guide = Guide.of(place);
            assertTrue(positions.add(guide.x() + "," + guide.y()), place + " is on top of another place");
            assertTrue(Files.exists(ASSETS.resolve("textures/gui/journal/" + place.id + ".png")), place + " has no picture");
            for (String part : new String[] {"", ".number", ".name", ".text"}) {
                assertTrue(language.contains("\"journal.backrooms_level0." + place.id + part + "\""), place + " is missing its text " + part);
            }
            for (String note : guide.notes) {
                assertTrue(language.contains("\"journal.backrooms_level0." + note + "\""), note + " has no name");
            }
        }
    }

    /** From Level 0 it is possible to get everywhere, and from everywhere back to Level 0. */
    @Test
    void everythingIsConnected() {
        for (boolean outwards : new boolean[] {true, false}) {
            Set<Feature> reached = new HashSet<>(Set.of(Feature.LEVEL_0));
            for (boolean changed = true; changed;) {
                changed = false;
                for (Connections.Way way : Connections.ALL) {
                    Feature from = outwards ? way.from() : way.to(), to = outwards ? way.to() : way.from();
                    if (reached.contains(from) && reached.add(to)) changed = true;
                }
            }
            // Two places stand apart.
            for (Feature place : new Feature[] {Feature.KITTYS_HOUSE, Feature.LEVEL_RUN}) assertTrue(reached.add(place), place + " has a way");
            assertTrue(reached.size() == Feature.values().length, (outwards ? "cannot reach all: " : "no way back from all: ") + reached);
        }
    }
}
