package io.github.backrooms.level0.registry;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;
import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.player.Act;
import io.github.backrooms.level0.world.Feature;
import io.github.backrooms.level0.world.Placement;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;

/** One on/off game rule per {@link Feature} and one for navigation, listed under "Backrooms" when creating a world. */
public final class ModGameRules {
    private static final Map<Feature, GameRule<Boolean>> RULES = new EnumMap<>(Feature.class);

    private static final GameRuleCategory CATEGORY = GameRuleCategory.register(BackroomsMod.id("generation"));
    /** One heading for each act, in which its places sort themselves. */
    private static final Map<Act, GameRuleCategory> ACTS = new EnumMap<>(Map.of(
            Act.ONE, GameRuleCategory.register(BackroomsMod.id("act_1")), Act.TWO, GameRuleCategory.register(BackroomsMod.id("act_2"))));

    /** On: compasses spin and the debug screen hides coordinates anywhere in the Backrooms. */
    public static final GameRule<Boolean> NAVIGATION = register("diegetic_navigation");

    /** How wide a square has to be to be sure to hold a doorway to the next level. Smaller is easier to test. */
    public static final GameRule<Integer> EXIT_WINDOW = Registry.register(BuiltInRegistries.GAME_RULE, BackroomsMod.id("main_exit_distance"),
            new GameRule<>(CATEGORY, GameRuleType.INT, new IntegerArgument(MinMaxBounds.Bounds.between(Placement.MIN_EXIT_WINDOW, 10000)),
                    GameRuleTypeVisitor::visitInteger, Codec.intRange(Placement.MIN_EXIT_WINDOW, 10000), value -> value,
                    Placement.DEFAULT_EXIT_WINDOW, FeatureFlagSet.of()));

    /** Real minutes from the morning to the evening in TH3 SH4DY GR3Y. The night takes half as long. 720 is what the clock on the wall says. */
    public static final GameRule<Integer> GREY_DAY = Registry.register(BuiltInRegistries.GAME_RULE, BackroomsMod.id("shady_grey_day_minutes"),
            new GameRule<>(CATEGORY, GameRuleType.INT, new IntegerArgument(MinMaxBounds.Bounds.between(1, 720)),
                    GameRuleTypeVisitor::visitInteger, Codec.intRange(1, 720), value -> value, 20, FeatureFlagSet.of()));

    public static void register() {
        for (Feature feature : Feature.values()) RULES.put(feature, register("generate_" + feature.id, ACTS.get(Act.of(feature))));
    }

    private static GameRule<Boolean> register(String name) {
        return register(name, CATEGORY);
    }

    private static GameRule<Boolean> register(String name, GameRuleCategory category) {
        GameRule<Boolean> rule = new GameRule<>(category, GameRuleType.BOOL, BooleanArgument.INSTANCE,
                GameRuleTypeVisitor::visitBoolean, Codec.BOOL, value -> value ? 1 : 0, true, FeatureFlagSet.of());
        return Registry.register(BuiltInRegistries.GAME_RULE, BackroomsMod.id(name), rule);
    }

    public static GameRule<Boolean> rule(Feature feature) {
        return RULES.get(feature);
    }

    public static Set<Feature> enabled(GameRules rules) {
        Set<Feature> enabled = EnumSet.noneOf(Feature.class);
        RULES.forEach((feature, rule) -> {
            if (rules.get(rule)) enabled.add(feature);
        });
        return enabled;
    }

    private ModGameRules() {}
}
