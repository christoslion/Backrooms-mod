package io.github.backrooms.level0.world;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.NoiseBiomeResolver;

/**
 * Gives individual rooms a biome, and with it their own fog, hum and music. Always created by one of
 * this mod's chunk generators, which tells it the world seed before the first chunk is generated.
 */
final class RoomBiomeSource extends BiomeSource {
    /** Returns an index into the list of biomes for the block column (x, z). */
    interface Picker {
        int pick(long seed, int x, int z);
    }

    private final List<Holder<Biome>> biomes;
    private final Picker picker;
    private volatile long seed;

    RoomBiomeSource(HolderGetter<Biome> lookup, Picker picker, String... names) {
        this.biomes = Arrays.stream(names).<Holder<Biome>>map(name ->
                lookup.getOrThrow(ResourceKey.create(Registries.BIOME, BackroomsMod.id(name)))).toList();
        this.picker = picker;
    }

    void setSeed(long seed) {
        this.seed = seed;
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
        return (quartX, quartY, quartZ) -> biomes.get(picker.pick(seed, quartX << 2, quartZ << 2));
    }
}
