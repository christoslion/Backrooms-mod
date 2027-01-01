package io.github.backrooms.level0.mixin.client;

import java.util.Collection;
import java.util.Set;

import io.github.backrooms.level0.player.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Leaves out every line of the debug screen that says where you are or which way you are facing. */
@Mixin(DebugScreenEntryList.class)
abstract class DebugScreenEntryListMixin {
    @Unique
    private static final Set<ResourceKey<DebugScreenEntry>> BACKROOMS_HIDDEN = Set.of(
            DebugScreenEntries.PLAYER_POSITION, DebugScreenEntries.PLAYER_SECTION_POSITION, DebugScreenEntries.HEIGHTMAP,
            DebugScreenEntries.BIOME, DebugScreenEntries.CHUNK_GENERATION_STATS, DebugScreenEntries.LOOKING_AT_BLOCK_STATE,
            DebugScreenEntries.LOOKING_AT_FLUID_STATE, DebugScreenEntries.LOOKING_AT_ENTITY,
            DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR, DebugScreenEntries.CHUNK_BORDERS);

    @Unique
    private static boolean backrooms$isLost() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && PlayerData.isLost(minecraft.player);
    }

    @Inject(method = "getCurrentlyEnabled", at = @At("RETURN"), cancellable = true)
    private void backrooms$hideLines(CallbackInfoReturnable<Collection<ResourceKey<DebugScreenEntry>>> enabled) {
        if (!backrooms$isLost()) return;
        enabled.setReturnValue(enabled.getReturnValue().stream().filter(entry -> !BACKROOMS_HIDDEN.contains(entry)).toList());
    }

    @Inject(method = "isCurrentlyEnabled", at = @At("HEAD"), cancellable = true)
    private void backrooms$hideShapes(ResourceKey<DebugScreenEntry> entry, CallbackInfoReturnable<Boolean> enabled) {
        if (BACKROOMS_HIDDEN.contains(entry) && backrooms$isLost()) enabled.setReturnValue(false);
    }
}
