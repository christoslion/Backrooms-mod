package io.github.backrooms.level0.mixin.client;

import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Eyes get used to water, and the game shows that by turning up its colour until one channel is at its brightest. That is fine for an
 * ocean, but it makes the Hadal Zone light blue and the Tartareal Zone light red. Down here the colour stays what it is.
 */
@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
    @Redirect(method = "computeFogColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getWaterVision()F"))
    private float backrooms$dark(LocalPlayer player) {
        return player.level().dimension().identifier().getNamespace().equals(BackroomsMod.MOD_ID) ? 0.0F : player.getWaterVision();
    }
}
