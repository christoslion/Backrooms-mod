package io.github.backrooms.level0;

import io.github.backrooms.level0.entity.ArgosSentinel;
import io.github.backrooms.level0.entity.EntitySpawner;
import io.github.backrooms.level0.item.CalmingConsumeEffect;
import io.github.backrooms.level0.item.CapConsumeEffect;
import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.PlayerData;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.player.SecondAct;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModComponents;
import io.github.backrooms.level0.registry.ModEffects;
import io.github.backrooms.level0.registry.ModEntities;
import io.github.backrooms.level0.registry.ModGameRules;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModMenus;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModSpawnEggs;
import io.github.backrooms.level0.registry.ModTabs;
import io.github.backrooms.level0.registry.Woods;
import io.github.backrooms.level0.registry.ModTriggers;
import io.github.backrooms.level0.world.Level0ChunkGenerator;
import io.github.backrooms.level0.world.ExitClues;
import io.github.backrooms.level0.world.HubDoors;
import io.github.backrooms.level0.world.LevelHazards;
import io.github.backrooms.level0.world.Outposts;
import io.github.backrooms.level0.world.Jobs;
import io.github.backrooms.level0.world.NoclipHandler;
import io.github.backrooms.level0.world.PlaceStructure;
import io.github.backrooms.level0.world.Fold;
import io.github.backrooms.level0.world.Keepsake;
import io.github.backrooms.level0.world.RealmHazards;
import io.github.backrooms.level0.world.Run;
import io.github.backrooms.level0.world.ShadyGrey;
import io.github.backrooms.level0.world.Slides;
import io.github.backrooms.level0.world.Sublevel;
import io.github.backrooms.level0.world.SublevelChunkGenerator;
import io.github.backrooms.level0.world.SublevelEffects;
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

    public static ResourceKey<Level> dimension(Sublevel sublevel) {
        return ResourceKey.create(Registries.DIMENSION, id(sublevel.id));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModGameRules.register();
        ModSounds.register();
        ModComponents.register();
        CalmingConsumeEffect.register();
        CapConsumeEffect.register();
        ModEffects.register();
        ModTriggers.register();
        PlayerData.register();
        ModBlocks.register();
        ModEntities.register();
        ModItems.register();
        ModSpawnEggs.register();
        Woods.register();
        ModTabs.register();
        ModMenus.register();
        Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("level_0"), Level0ChunkGenerator.CODEC);
        Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("sublevel"), SublevelChunkGenerator.CODEC);
        PlaceStructure.register();
        NoclipHandler.register();
        SublevelEffects.register();
        LevelHazards.register();
        HubDoors.register();
        ShadyGrey.register();
        RealmHazards.register();
        Run.register();
        Keepsake.register();
        Fold.register();
        Slides.register();
        ArgosSentinel.register();
        EntitySpawner.register();
        ExitClues.register();
        Outposts.register();
        Jobs.register();
        Sanity.register();
        Journal.register();
        SecondAct.register();
        Injuries.register();
    }
}
