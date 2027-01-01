package io.github.backrooms.level0.mixin;

import io.github.backrooms.level0.world.BackroomsChunkGenerator;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Chunk generators normally never learn which world they are in, but ours depend on its game rules. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void backrooms$bindGenerator(CallbackInfo info) {
        ServerLevel self = (ServerLevel) (Object) this;
        if (self.getChunkSource().getGenerator() instanceof BackroomsChunkGenerator generator) {
            generator.bind(self);
        }
    }
}
