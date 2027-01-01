package io.github.backrooms.level0.mixin.client;

import io.github.backrooms.level0.player.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The ambient loop of a place drops out while a creature is near, and comes back slowly afterwards. */
@Mixin(targets = "net.minecraft.client.resources.sounds.BiomeAmbientSoundsHandler$LoopSoundInstance")
abstract class LoopSoundInstanceMixin extends AbstractTickableSoundInstance {
    /** Not quite zero, because the sound engine may drop a loop that cannot be heard. */
    @Unique
    private static final float backrooms$SILENCE = 0.02F;
    @Unique
    private float backrooms$loudness = 1.0F;

    private LoopSoundInstanceMixin(SoundEvent sound, SoundSource source, RandomSource random) {
        super(sound, source, random);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void backrooms$hush(CallbackInfo info) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean hushed = minecraft.player != null && PlayerData.isHushed(minecraft.player);
        backrooms$loudness = Math.clamp(backrooms$loudness + (hushed ? -0.04F : 0.008F), backrooms$SILENCE, 1.0F);
        volume *= backrooms$loudness;
    }
}
