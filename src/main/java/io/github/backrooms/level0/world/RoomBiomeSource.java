package io.github.backrooms.level0.world;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.NoiseBiomeResolver;

/**
 * Gives individual rooms a biome, and with it their own fog, hum and music. Always created by one of
 * this mod's chunk generators.
 */
final class RoomBiomeSource extends BiomeSource {
    /** Returns an index into the list of biomes for the cell (cx, cz). */
    interface Picker {
        int pick(int cx, int cz);

        /** For buildings in which the storeys differ. */
        default int pick(int cx, int y, int cz) {
            return pick(cx, cz);
        }
    }

    interface PickerFactory {
        Picker create(BackroomsChunkGenerator generator);
    }

    private final List<Holder<Biome>> biomes;
    private final PickerFactory factory;
    private BackroomsChunkGenerator generator;

    RoomBiomeSource(HolderGetter<Biome> lookup, PickerFactory factory, String... names) {
        this.biomes = Arrays.stream(names).<Holder<Biome>>map(name ->
                lookup.getOrThrow(ResourceKey.create(Registries.BIOME, BackroomsMod.id(name)))).toList();
        this.factory = factory;
    }

    void setGenerator(BackroomsChunkGenerator generator) {
        this.generator = generator;
    }

    /** Never saved: the generators rebuild this source from their own settings. */
    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return biomes.stream();
    }

    @Override
    public NoiseBiomeResolver createResolver(Climate.Sampler sampler) {
        if (biomes.size() == 1) return (quartX, quartY, quartZ) -> biomes.getFirst();
        // Minecraft asks for this once, before the level is ready, and keeps it. So look everything up late.
        // A cell is two biome samples wide.
        return (quartX, quartY, quartZ) ->
                biomes.get(factory.create(generator).pick(quartX >> 1, quartY << 2, quartZ >> 1));
    }
}
