package io.github.backrooms.level0.registry;

import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Unit;

public final class ModComponents {
    /** Present on a torch that is switched on. Its item model looks at this. */
    public static final DataComponentType<Unit> LIT = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, BackroomsMod.id("lit"),
            new DataComponentType.Builder<Unit>().persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC)
                    .ignoreSwapAnimation().build());

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModComponents() {}
}
