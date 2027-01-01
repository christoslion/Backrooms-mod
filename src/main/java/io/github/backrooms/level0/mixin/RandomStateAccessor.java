package io.github.backrooms.level0.mixin;

import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the world seed so each world gets its own maze. */
@Mixin(RandomState.class)
public interface RandomStateAccessor {
    @Accessor("seed")
    long backrooms$getSeed();
}
