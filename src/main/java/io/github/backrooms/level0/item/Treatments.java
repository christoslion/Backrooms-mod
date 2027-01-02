package io.github.backrooms.level0.item;

import java.util.List;

import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** What each medical item does once it has been applied. */
public final class Treatments {
    /** Stops bleeding, and a little more. */
    public static void bandage(ServerLevel level, LivingEntity patient) {
        patient.removeEffect(ModEffects.BLEEDING);
        patient.heal(3.0F);
    }

    /** For when there is no time for anything better. */
    public static void traumaWrap(ServerLevel level, LivingEntity patient) {
        patient.removeEffect(ModEffects.BLEEDING);
        patient.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 60, 1));
        patient.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 20 * 20, 0));
    }

    public static void splint(ServerLevel level, LivingEntity patient) {
        patient.removeEffect(ModEffects.FRACTURE);
        patient.heal(1.0F);
    }

    /** Nothing is healed. It only stops mattering for a while. */
    public static void painkillers(ServerLevel level, LivingEntity patient) {
        patient.removeEffect(ModEffects.FRACTURE);
        patient.removeEffect(MobEffects.SLOWNESS);
        patient.removeEffect(MobEffects.WEAKNESS);
        patient.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 20 * 45, 0));
        if (patient instanceof Player player) Sanity.change(player, 8.0F);
    }

    /** Most of a life, and everything harmful is gone. */
    public static void medkit(ServerLevel level, LivingEntity patient) {
        patient.heal(14.0F);
        List<MobEffectInstance> effects = List.copyOf(patient.getActiveEffects());
        for (MobEffectInstance effect : effects) {
            MobEffect kind = effect.getEffect().value();
            if (kind.getCategory() == MobEffectCategory.HARMFUL) patient.removeEffect(effect.getEffect());
        }
        patient.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 8, 0));
    }

    private Treatments() {}
}
