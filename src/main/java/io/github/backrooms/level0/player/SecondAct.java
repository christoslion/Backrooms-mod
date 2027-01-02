package io.github.backrooms.level0.player;

import java.util.List;

import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import io.github.backrooms.level0.world.Feature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

/**
 * Act 2 begins for a player when they first set foot in Level 5. The journal is what remembers it, so there is
 * nothing else to save. There is no third act: from here on, the only thing to do is to live.
 */
public final class SecondAct {
    /** Once in this many seconds, on average, somebody in Act 2 hears something from the hotel, wherever they are. */
    private static final int ECHO = 240;

    public static boolean hasBegun(Player player) {
        return hasBegun(PlayerData.journal(player));
    }

    public static boolean hasBegun(JournalData journal) {
        return journal.nodes().contains(Feature.LEVEL_5.id);
    }

    static void begin(ServerPlayer player) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 90, 40));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("message.backrooms_level0.act_2.subtitle")));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.backrooms_level0.act_2")));
        hear(player, ModSounds.ACT_TWO, 1.0F);
        ModTriggers.fire(player, "act_2");
    }

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % 20 != 0 || level.players().isEmpty() || !Places.isBackrooms(level)) return;
            for (ServerPlayer player : List.copyOf(level.players())) {
                RandomSource random = player.getRandom();
                if (!player.isAlive() || random.nextInt(ECHO) != 0 || !hasBegun(player)) continue;
                hear(player, random.nextInt(3) == 0 ? ModSounds.ENTITY_BELLHOP_BELL : ModSounds.ECHO_JAZZ, 0.35F);
            }
        });
    }

    private static void hear(ServerPlayer player, SoundEvent sound, float volume) {
        RandomSource random = player.getRandom();
        player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.AMBIENT,
                player.getX() + random.nextInt(17) - 8, player.getEyeY(), player.getZ() + random.nextInt(17) - 8, volume, 1.0F, random.nextLong()));
    }

    private SecondAct() {}
}
