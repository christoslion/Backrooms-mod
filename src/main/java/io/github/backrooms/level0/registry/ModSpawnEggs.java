package io.github.backrooms.level0.registry;

import java.util.ArrayList;
import java.util.List;

import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** One egg for each creature. Creative only, like every spawn egg. */
public final class ModSpawnEggs {
    public static final List<Item> EGGS = new ArrayList<>();

    public static void register() {
        for (EntityType<? extends Mob> creature : ModEntities.CREATURES) {
            String name = BuiltInRegistries.ENTITY_TYPE.getKey(creature).getPath() + "_spawn_egg";
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BackroomsMod.id(name));
            EGGS.add(Registry.register(BuiltInRegistries.ITEM, key, new SpawnEggItem(new Item.Properties().setId(key).spawns(creature))));
        }
    }

    private ModSpawnEggs() {}
}
