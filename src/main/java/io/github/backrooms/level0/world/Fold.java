package io.github.backrooms.level0.world;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * The fold in the Crimson Forest. Above a certain height people fall up, onto the forest that hangs there, and can walk along under
 * it. Crouching lets go of it, and the way down is a gentle one. All of it is the ordinary gravity attribute turned around, so the
 * game itself does the moving.
 */
public final class Fold {
    private static final Identifier UPWARDS = BackroomsMod.id("fold");
    /** Ticks for which somebody who has let go stays that way. */
    private static final int LETTING_GO = 50;
    private static final Map<ServerPlayer, Integer> FALLING = new WeakHashMap<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) update(player.level(), player);
        });
    }

    static boolean isUpsideDown(ServerPlayer player) {
        AttributeInstance gravity = player.getAttribute(Attributes.GRAVITY);
        return gravity != null && gravity.hasModifier(UPWARDS);
    }

    private static void update(ServerLevel level, ServerPlayer player) {
        AttributeInstance gravity = player.getAttribute(Attributes.GRAVITY);
        if (gravity == null) return;
        boolean turned = gravity.hasModifier(UPWARDS);
        boolean here = Detour.isIn(level, Sublevel.CRIMSON_FOREST) && player.isAlive() && !player.isSpectator() && !player.getAbilities().flying;
        int falling = FALLING.getOrDefault(player, 0);
        if (falling > 0) FALLING.put(player, falling - 1);
        // It takes a little more to get out of it than to get into it, so that nobody hangs in between.
        boolean turn = here && player.getY() > CrimsonForest.TURN - (turned ? 6 : 0) && falling == 0;
        if (turn && turned && player.isShiftKeyDown()) {
            FALLING.put(player, LETTING_GO);
            turn = false;
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 14, 0, true, false));
        }
        if (turn) player.resetFallDistance();
        if (turn == turned) return;
        if (turn) {
            // Minus half of what it was: up, and not quite as fast as down.
            gravity.addTransientModifier(new AttributeModifier(UPWARDS, -1.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            level.playSound(null, player.blockPosition(), ModSounds.GUST, SoundSource.AMBIENT, 0.8F, 0.6F);
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.fold"));
            Journal.hazard(player, "the_fold");
            ModTriggers.fire(player, "fell_up");
        } else {
            gravity.removeModifier(UPWARDS);
            player.resetFallDistance();
            if (here) player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 14, 0, true, false));
        }
    }

    private Fold() {}
}
