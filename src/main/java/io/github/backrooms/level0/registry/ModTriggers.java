package io.github.backrooms.level0.registry;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * One trigger for everything the vanilla ones cannot see: "backrooms_level0:event", whose condition
 * is the name of something that happened, such as "sanity_zero" or "escaped_red_rooms".
 */
public final class ModTriggers extends SimpleCriterionTrigger<ModTriggers.Instance> {
    private static final ModTriggers EVENT = Registry.register(BuiltInRegistries.TRIGGER_TYPES, BackroomsMod.id("event"), new ModTriggers());

    public record Instance(Optional<Holder<LootItemCondition>> player, String event) implements SimpleInstance {
        static final Codec<Instance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                LootItemCondition.CODEC.optionalFieldOf("player").forGetter(Instance::player),
                Codec.STRING.fieldOf("event").forGetter(Instance::event)).apply(instance, Instance::new));
    }

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public static void fire(ServerPlayer player, String event) {
        EVENT.trigger(player, instance -> instance.event.equals(event));
    }

    /** Calling this loads the class, which registers the trigger. */
    public static void register() {}

    private ModTriggers() {}
}
