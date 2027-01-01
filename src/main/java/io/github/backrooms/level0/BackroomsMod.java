package io.github.backrooms.level0;

import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.world.Level0ChunkGenerator;
import io.github.backrooms.level0.world.NoclipHandler;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class BackroomsMod implements ModInitializer {
    public static final String MOD_ID = "backrooms_level0";
    public static final ResourceKey<Level> LEVEL_0 = ResourceKey.create(Registries.DIMENSION, id("level_0"));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModSounds.register();
        ModBlocks.register();
        ModItems.register();
        Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("level_0"), Level0ChunkGenerator.CODEC);
        NoclipHandler.register();
    }
}
