package io.github.backrooms.level0.registry;

import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    /** Looped by the dimension type's ambient_sounds attribute. */
    public static final Identifier BUZZ_ID = BackroomsMod.id("ambient.level0.buzz");
    public static final SoundEvent BUZZ = SoundEvent.createVariableRangeEvent(BUZZ_ID);

    public static void register() {
        Registry.register(BuiltInRegistries.SOUND_EVENT, BUZZ_ID, BUZZ);
    }

    private ModSounds() {}
}
