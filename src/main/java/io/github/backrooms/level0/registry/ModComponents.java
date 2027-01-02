package io.github.backrooms.level0.registry;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.world.Jobs;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;

public final class ModComponents {
    /** Present on a torch that is switched on. Its item model looks at this. */
    public static final DataComponentType<Unit> LIT = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, BackroomsMod.id("lit"),
            new DataComponentType.Builder<Unit>().persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC)
                    .ignoreSwapAnimation().build());

    /** On Liquid Pain that is really Almond Water, and will be again. */
    public static final DataComponentType<Unit> TURNED = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, BackroomsMod.id("turned"),
            new DataComponentType.Builder<Unit>().persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC).build());

    /** Rounds in a gun. */
    public static final DataComponentType<Integer> LOADED = number("loaded");
    /** Ticks until a gun is ready again. Only present while it is being reloaded. */
    public static final DataComponentType<Integer> RELOADING = number("reloading");

    /** What a job slip is about. */
    public static final DataComponentType<Jobs.Slip> SLIP = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, BackroomsMod.id("slip"),
            new DataComponentType.Builder<Jobs.Slip>().persistent(Jobs.Slip.CODEC).networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(Jobs.Slip.CODEC)).build());

    private static DataComponentType<Integer> number(String name) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, BackroomsMod.id(name), new DataComponentType.Builder<Integer>()
                .persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT).ignoreSwapAnimation().build());
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModComponents() {}
}
