package io.github.backrooms.level0.registry;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;
import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.world.Feature;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;

/** One on/off game rule per {@link Feature}, listed under "Backrooms" when creating a world. */
public final class ModGameRules {
    private static final Map<Feature, GameRule<Boolean>> RULES = new EnumMap<>(Feature.class);

    public static void register() {
        GameRuleCategory category = GameRuleCategory.register(BackroomsMod.id("generation"));
        for (Feature feature : Feature.values()) {
            GameRule<Boolean> rule = new GameRule<>(category, GameRuleType.BOOL, BooleanArgument.INSTANCE,
                    GameRuleTypeVisitor::visitBoolean, Codec.BOOL, value -> value ? 1 : 0, true, FeatureFlagSet.of());
            RULES.put(feature, Registry.register(BuiltInRegistries.GAME_RULE, BackroomsMod.id("generate_" + feature.id), rule));
        }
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
