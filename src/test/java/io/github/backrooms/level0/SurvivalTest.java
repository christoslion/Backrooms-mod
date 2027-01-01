package io.github.backrooms.level0;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

/** Every item needs a survival source. This reads the JSON only, so it runs without starting the game. */
class SurvivalTest {
    private static final String PREFIX = "backrooms_level0:";
    private static final Path RESOURCES = Path.of("src/main/resources");
    private static final Path DATA = RESOURCES.resolve("data/backrooms_level0");

    private record Recipe(Set<String> ingredients, String result) {}

    private static List<Path> json(Path folder) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(file -> file.toString().endsWith(".json")).sorted().toList();
        }
    }

    private static String name(Path file) {
        return file.getFileName().toString().replace(".json", "");
    }

    private static JsonObject read(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    }

    private static Set<String> items() throws IOException {
        Set<String> items = new TreeSet<>();
        for (Path file : json(RESOURCES.resolve("assets/backrooms_level0/items"))) items.add(PREFIX + name(file));
        return items;
    }

    /** Crafting alone, starting from nothing but vanilla items, has to reach every item. */
    @Test
    void everyItemCanBeCraftedFromVanillaItems() throws IOException {
        List<Recipe> recipes = new ArrayList<>();
        for (Path file : json(DATA.resolve("recipe"))) {
            JsonObject recipe = read(file);
            Set<String> ingredients = new TreeSet<>();
            if (recipe.has("key")) {
                for (var entry : recipe.getAsJsonObject("key").entrySet()) ingredients.add(entry.getValue().getAsString());
            } else {
                for (JsonElement element : recipe.getAsJsonArray("ingredients")) ingredients.add(element.getAsString());
            }
            recipes.add(new Recipe(ingredients, recipe.getAsJsonObject("result").get("id").getAsString()));
        }

        Set<String> owned = new TreeSet<>();
        boolean progress = true;
        while (progress) {
            progress = false;
            for (Recipe recipe : recipes) {
                boolean craftable = recipe.ingredients.stream().allMatch(id -> !id.startsWith(PREFIX) || owned.contains(id));
                if (craftable && owned.add(recipe.result)) progress = true;
            }
        }
        Set<String> missing = new TreeSet<>(items());
        missing.removeAll(owned);
        assertTrue(missing.isEmpty(), "not obtainable in survival: " + missing);
    }

    /** Without the tags a block drops nothing and players do not suffocate (or noclip) in it. */
    @Test
    void everyBlockDropsSomethingAndIsTagged() throws IOException {
        Path tags = RESOURCES.resolve("data/minecraft/tags/block");
        String mineable = Files.readString(tags.resolve("mineable/pickaxe.json"));
        String solid = Files.readString(tags.resolve("blocks_motion_no_leaves.json"));
        for (Path file : json(RESOURCES.resolve("assets/backrooms_level0/blockstates"))) {
            String block = name(file);
            if (block.equals("threshold")) continue; // a portal
            assertTrue(Files.exists(DATA.resolve("loot_table/blocks/" + block + ".json")), block + " drops nothing");
            assertTrue(mineable.contains('"' + PREFIX + block + '"'), block + " is not mineable");
            assertTrue(solid.contains('"' + PREFIX + block + '"'), block + " is not solid");
        }
    }
}
