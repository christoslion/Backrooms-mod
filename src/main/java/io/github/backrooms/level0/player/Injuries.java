package io.github.backrooms.level0.player;

import io.github.backrooms.level0.entity.Clump;
import io.github.backrooms.level0.entity.Hound;
import io.github.backrooms.level0.entity.SkinStealer;
import io.github.backrooms.level0.registry.ModEffects;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;

/** Decides which hits leave a mark. Only in the Backrooms: the Overworld has enough problems. */
public final class Injuries {
    private static final int BLEEDING = 20 * 60 * 2, FRACTURE = 20 * 60 * 4;

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, dealt, taken, blocked) -> {
            if (blocked || taken <= 0.0F || !(victim instanceof ServerPlayer player) || !player.isAlive() || !Places.isBackrooms(player.level())) return;
            Entity attacker = source.getEntity();
            boolean sharp = attacker instanceof Hound || attacker instanceof Clump || attacker instanceof SkinStealer || attacker instanceof Cuts;
            if (sharp && player.getRandom().nextInt(3) == 0) {
                // A second bite into the same wound makes it worse.
                MobEffectInstance old = player.getEffect(ModEffects.BLEEDING);
                int level = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
                player.addEffect(new MobEffectInstance(ModEffects.BLEEDING, BLEEDING, level, false, true));
            }
            if (source.is(DamageTypes.FALL) && taken >= 5.0F) {
                player.addEffect(new MobEffectInstance(ModEffects.FRACTURE, FRACTURE, 0, false, true));
            }
        });
    }

    /** For creatures with claws, teeth or anything else that cuts. */
    public interface Cuts {}

    private Injuries() {}
}
