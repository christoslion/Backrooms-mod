package io.github.backrooms.level0.mixin.client;

import io.github.backrooms.level0.player.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngleState;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No compass finds north in the Backrooms. Unevenly spinning, so that it never looks like a pattern. */
@Mixin(CompassAngleState.class)
abstract class CompassAngleStateMixin {
    @Inject(method = "calculate", at = @At("HEAD"), cancellable = true)
    private void backrooms$spin(ItemStack stack, ClientLevel level, int seed, ItemOwner owner, CallbackInfoReturnable<Float> angle) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !PlayerData.isLost(minecraft.player)) return;
        double seconds = Util.getMillis() / 1000.0;
        double turns = seconds * 1.7 + Math.sin(seconds * 0.9) * 1.3 + Math.sin(seconds * 3.1) * 0.4;
        angle.setReturnValue((float) (turns - Math.floor(turns)));
    }
}
