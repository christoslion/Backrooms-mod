package io.github.backrooms.level0.mixin.client;

import io.github.backrooms.level0.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The sounds that a place makes now and then are much quieter under earmuffs. */
@Mixin(SimpleSoundInstance.class)
abstract class SimpleSoundInstanceMixin {
    @Inject(method = "forAmbientAddition", at = @At("RETURN"), cancellable = true)
    private static void backrooms$muffle(SoundEvent sound, CallbackInfoReturnable<SimpleSoundInstance> info) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.EARMUFFS)) return;
        info.setReturnValue(new SimpleSoundInstance(sound.location(), SoundSource.AMBIENT, 0.05F, 1.0F, RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true));
    }
}
