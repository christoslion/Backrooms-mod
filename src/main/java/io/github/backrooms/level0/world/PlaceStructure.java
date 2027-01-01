package io.github.backrooms.level0.world;

import java.util.Optional;

import com.mojang.serialization.MapCodec;
import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * Gives an outpost or a kind of doorway a name that "/locate structure" knows. It never places
 * anything: the layouts do that, and {@link Landmarks} asks them where things are.
 */
public final class PlaceStructure extends Structure {
    public static final MapCodec<PlaceStructure> CODEC = simpleCodec(PlaceStructure::new);
    private static final StructureType<PlaceStructure> TYPE =
            Registry.register(BuiltInRegistries.STRUCTURE_TYPE, BackroomsMod.id("place"), () -> CODEC);

    private PlaceStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return Optional.empty();
    }

    @Override
    public StructureType<?> type() {
        return TYPE;
    }

    /** Calling this loads the class, which registers the type. */
    public static void register() {}
}
