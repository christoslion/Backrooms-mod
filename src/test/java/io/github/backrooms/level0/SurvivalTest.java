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
    /** Portals, the Hub's signs, and marks left by the Sticky Tape item. */
    private static final Set<String> NO_ITEM = Set.of("static", "pentagram", "rosewood_wall_sign", "rosewood_wall_hanging_sign", "threshold", "level_sign", "tape", "glow", "rusted_car", "blue_car", "white_van", "flare");
    /** Money is earned, or it would not be money: raw caps are stamped in an outpost. Slips are torn off a notice board there, and one item is creative only. Patches is found, once. */
    private static final Set<String> EARNED = Set.of("backrooms_level0:stamped_bottle_cap", "backrooms_level0:job_slip", "backrooms_level0:creative_journal", "backrooms_level0:patches_plush");
    private static final Path RESOURCES = Path.of("src/main/resources");
    private static final Path DATA = RESOURCES.resolve("data/backrooms_level0");

    /** Each ingredient is a set of alternatives. */
    private record Recipe(List<Set<String>> ingredients, String result) {}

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

    private static Set<String> alternatives(JsonElement ingredient) {
        Set<String> options = new TreeSet<>();
        if (ingredient.isJsonArray()) ingredient.getAsJsonArray().forEach(option -> options.add(option.getAsString()));
        else options.add(ingredient.getAsString());
        return options;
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
            List<Set<String>> ingredients = new ArrayList<>();
            if (recipe.has("key")) {
                for (var entry : recipe.getAsJsonObject("key").entrySet()) ingredients.add(alternatives(entry.getValue()));
            } else if (recipe.has("ingredient")) {
                ingredients.add(alternatives(recipe.get("ingredient")));
            } else {
                for (JsonElement element : recipe.getAsJsonArray("ingredients")) ingredients.add(alternatives(element));
            }
            recipes.add(new Recipe(ingredients, recipe.getAsJsonObject("result").get("id").getAsString()));
        }

        // An axe takes the bark off.
        recipes.add(new Recipe(List.of(Set.of(PREFIX + "rosewood_log")), PREFIX + "stripped_rosewood_log"));
        recipes.add(new Recipe(List.of(Set.of(PREFIX + "rosewood_wood")), PREFIX + "stripped_rosewood_wood"));
        Set<String> owned = new TreeSet<>();
        boolean progress = true;
        while (progress) {
            progress = false;
            for (Recipe recipe : recipes) {
                boolean craftable = recipe.ingredients.stream().allMatch(options ->
                        options.stream().anyMatch(id -> !id.startsWith(PREFIX) || owned.contains(id)));
                if (craftable && owned.add(recipe.result)) progress = true;
            }
        }
        Set<String> missing = new TreeSet<>(items());
        missing.removeAll(owned);
        missing.removeAll(EARNED);
        // Creative only, like every spawn egg.
        missing.removeIf(item -> item.endsWith("_spawn_egg"));
        assertTrue(missing.isEmpty(), "not obtainable in survival: " + missing);
    }

    /** A face that reaches outside its texture shows something else, and a see-through one makes the game refuse the whole model. */
    @Test
    void everyFaceStaysInsideItsTexture() throws IOException {
        for (Path file : json(RESOURCES.resolve("assets/backrooms_level0/models/block"))) {
            JsonObject model = read(file);
            if (!model.has("elements")) continue;
            for (JsonElement part : model.getAsJsonArray("elements")) {
                JsonObject element = part.getAsJsonObject();
                for (var face : element.getAsJsonObject("faces").entrySet()) {
                    JsonObject side = face.getValue().getAsJsonObject();
                    List<Float> edges = new ArrayList<>();
                    if (side.has("uv")) {
                        for (JsonElement edge : side.getAsJsonArray("uv")) edges.add(edge.getAsFloat());
                    } else {
                        for (int axis = 0; axis < 3; axis++) {
                            if (axis == ("east west".contains(face.getKey()) ? 0 : "up down".contains(face.getKey()) ? 1 : 2)) continue;
                            edges.add(element.getAsJsonArray("from").get(axis).getAsFloat());
                            edges.add(element.getAsJsonArray("to").get(axis).getAsFloat());
                        }
                    }
                    assertTrue(edges.stream().allMatch(edge -> edge >= 0.0F && edge <= 16.0F), name(file) + " " + face.getKey() + " " + edges);
                }
            }
        }
    }

    /** Without the tags a block drops nothing and players do not suffocate (or noclip) in it. */
    @Test
    void everyBlockDropsSomethingAndIsTagged() throws IOException {
        Path tags = RESOURCES.resolve("data/minecraft/tags/block");
        // Wood is for axes. Vanilla's axe tag contains all of these tags.
        StringBuilder mineable = new StringBuilder(Files.readString(tags.resolve("mineable/pickaxe.json")));
        for (String wood : List.of("planks", "fence_gates", "wooden_stairs", "wooden_slabs", "wooden_fences", "wooden_doors", "wooden_trapdoors", "wooden_pressure_plates",
                "wooden_buttons", "standing_signs", "ceiling_hanging_signs")) mineable.append(Files.readString(tags.resolve(wood + ".json")));
        mineable.append(Files.readString(DATA.resolve("tags/block/rosewood_logs.json")));
        String solid = Files.readString(tags.resolve("blocks_motion_no_leaves.json"));
        for (Path file : json(RESOURCES.resolve("assets/backrooms_level0/blockstates"))) {
            String block = name(file);
            if (NO_ITEM.contains(block)) continue;
            assertTrue(Files.exists(DATA.resolve("loot_table/blocks/" + block + ".json")), block + " drops nothing");
            assertTrue(mineable.indexOf('"' + PREFIX + block + '"') >= 0, block + " is not mineable");
            // Furniture, pipes and the like are not full cubes, so nobody can suffocate in them.
            Path model = RESOURCES.resolve("assets/backrooms_level0/models/block/" + block + ".json");
            boolean cube = Files.exists(model) && Files.readString(model).contains("minecraft:block/cube");
            assertTrue(!cube || solid.contains('"' + PREFIX + block + '"'), block + " is not solid");
        }
    }
}
