package io.github.backrooms.level0.player;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.backrooms.level0.block.ComfortBlock;
import io.github.backrooms.level0.entity.BackroomsMonster;
import io.github.backrooms.level0.registry.Act2Blocks;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import io.github.backrooms.level0.world.Feature;
import io.github.backrooms.level0.world.ShadyGrey;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * How well somebody is holding together. Drains in the dark, alone and near creatures, and comes back
 * slowly in calm, lit places. There is no bar: players notice it by what they start to see and hear.
 * Sounds caused by it are only sent to the player who imagines them.
 */
public final class Sanity {
    /** How close a creature has to be for the ambient sound to drop out. Further than most of them can see. */
    private static final double HUSH = 20.0;
    private static final int UNEASY = 60, AFRAID = 35, BREAKING = 12;

    /** When each player last had a clear head, for the advancement about keeping going regardless. */
    private static final Map<ServerPlayer, Integer> SECONDS_BROKEN = new WeakHashMap<>();

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % 10 == 0) hush(level);
            if (level.getGameTime() % 20 != 0) return;
            for (ServerPlayer player : List.copyOf(level.players())) {
                if (player.isAlive() && !player.isSpectator()) update(level, player);
            }
        });
    }

    /** The hum stops before anything else happens. People who know that live longer. */
    private static void hush(ServerLevel level) {
        boolean backrooms = Places.isBackrooms(level);
        for (ServerPlayer player : List.copyOf(level.players())) {
            PlayerData.setHushed(player, backrooms && !level.getEntitiesOfClass(BackroomsMonster.class,
                    player.getBoundingBox().inflate(HUSH, 4.0, HUSH), BackroomsMonster::isUnsettling).isEmpty());
        }
    }

    private static void update(ServerLevel level, ServerPlayer player) {
        if (!Places.isBackrooms(level)) {
            change(player, 1.5F);
            SECONDS_BROKEN.remove(player);
            return;
        }
        if (player.isCreative()) return;
        change(player, perSecond(level, player));
        float sanity = PlayerData.sanity(player);
        if (sanity < UNEASY) imagine(level, player, sanity);

        int broken = sanity < BREAKING ? SECONDS_BROKEN.merge(player, 1, Integer::sum) : 0;
        if (sanity >= BREAKING) {
            Integer before = SECONDS_BROKEN.remove(player);
            if (before != null && sanity >= UNEASY) ModTriggers.fire(player, "sanity_recovered");
            else if (before != null) SECONDS_BROKEN.put(player, 0);
        }
        if (broken >= 60) ModTriggers.fire(player, "sanity_endured");
        if (sanity <= 0.0F) ModTriggers.fire(player, "sanity_zero");
    }

    /** From full to nothing takes about seven minutes alone in complete darkness. */
    static float perSecond(ServerLevel level, ServerPlayer player) {
        Feature place = Places.at(level, player.blockPosition());
        if (place == Feature.MANILA_ROOM || place == Feature.REMINISCENCE) return 0.4F;
        // Music, something to eat, and no reason to run.
        if (place == Feature.SNACKROOMS || place == Feature.KITTYS_HOUSE || place == Feature.CRIMSON_FOREST) return 0.35F;
        // Warm water, and nobody in it.
        if (place == Feature.SUBLIMITY) return 0.2F;
        // By day it is only odd. At night it is like any other dark place.
        if (place == Feature.GREY_JUNGLE && !ShadyGrey.isNight(level.getServer())) return -0.03F;
        float comfort = comfort(level, player.blockPosition());
        if (isNearLamp(level, player.blockPosition())) return 0.5F + comfort;
        // Other people, and a door that closes.
        if (Places.isOutpost(place)) return 0.8F;
        int light = level.getBrightness(LightLayer.BLOCK, BlockPos.containing(player.getEyePosition()));
        boolean overexposed = place == Feature.PIERCE_THE_VEIL || place == Feature.INVERTED || place == Feature.MALIGNANCE;
        float change = overexposed ? -0.1F : light <= 3 ? -0.2F : light <= 7 ? -0.06F : 0.04F;
        // The further down Level 1.1, the less there is left to hold on to.
        if (place == Feature.CORRUPTED_CORRIDOR) change = Math.min(change, 0.0F) - 0.03F - (float) Math.clamp(player.getX() / 3000.0, 0.0, 0.35);
        boolean alone = level.getNearestPlayer(player.getX(), player.getY(), player.getZ(), 24.0,
                other -> other != player && !other.isSpectator()) == null;
        if (alone && light <= 7) change -= 0.04F;
        change += comfort;
        boolean hunted = !level.getEntitiesOfClass(BackroomsMonster.class, player.getBoundingBox().inflate(14.0),
                monster -> monster.isUnsettling() && monster.hasLineOfSight(player)).isEmpty();
        if (hunted) change = Math.min(change, 0.0F) - 0.5F;
        return change;
    }

    /** Music, a photograph, warm light and something to hug: each kind helps once, and only where somebody has made the place their own. */
    private static float comfort(ServerLevel level, BlockPos pos) {
        boolean music = false, photo = false, light = false, plush = false;
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-6, -2, -6), pos.offset(6, 4, 6))) {
            BlockState state = level.getBlockState(at);
            if (state.is(Act2Blocks.BOOMBOX)) music |= state.getValue(ComfortBlock.ON);
            else if (state.is(Act2Blocks.WARM_DESK_LAMP)) light |= state.getValue(ComfortBlock.ON);
            else if (state.is(Act2Blocks.FRAMED_PHOTO)) photo = true;
            else if (state.is(Act2Blocks.PLUSH_CAT) || state.is(Act2Blocks.PLUSH_BUNNY) || state.is(Act2Blocks.PLUSH_BEAR)) plush = true;
        }
        int kinds = (music ? 1 : 0) + (photo ? 1 : 0) + (light ? 1 : 0) + (plush ? 1 : 0);
        return kinds == 0 || !isClaimed(level, pos) ? 0.0F : kinds * 0.12F;
    }

    /** A Calming Lamp or a Home Marker makes it a fort. */
    private static boolean isClaimed(ServerLevel level, BlockPos pos) {
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-18, -5, -18), pos.offset(18, 6, 18))) {
            BlockState state = level.getBlockState(at);
            if (state.is(Act2Blocks.SANITY_LAMP) || state.is(Act2Blocks.HOME_MARKER)) return true;
        }
        return false;
    }

    private static boolean isNearLamp(ServerLevel level, BlockPos pos) {
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-8, -4, -8), pos.offset(8, 5, 8))) {
            if (level.getBlockState(at).is(Act2Blocks.SANITY_LAMP)) return true;
        }
        return false;
    }

    /** Positive to calm somebody down, negative to frighten them. */
    public static void change(Player player, float amount) {
        if (!player.level().isClientSide()) PlayerData.setSanity(player, PlayerData.sanity(player) + amount);
    }

    private static void imagine(ServerLevel level, ServerPlayer player, float sanity) {
        RandomSource random = player.getRandom();
        int rarity = sanity < BREAKING ? 9 : sanity < AFRAID ? 22 : 60;
        if (random.nextInt(rarity) != 0) return;
        int kind = random.nextInt(sanity < AFRAID ? 5 : 2);
        switch (kind) {
            // A few steps behind, always out of sight.
            case 0, 1 -> hear(player, ModSounds.PLAYER_FOOTSTEP, behind(player, 3.0 + random.nextInt(4)), 0.7F);
            case 2 -> hear(player, ModSounds.PLAYER_WHISPER, behind(player, 1.0), 0.6F);
            case 3 -> hear(player, ModSounds.PLAYER_TINNITUS, player.getEyePosition(), 0.5F);
            default -> hear(player, ModSounds.PLAYER_HEARTBEAT, player.getEyePosition(), 0.8F);
        }
        if (sanity < BREAKING && random.nextInt(3) == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 5, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20 * 3, 0, true, false));
        }
    }

    private static Vec3 behind(ServerPlayer player, double distance) {
        Vec3 look = player.getLookAngle();
        return player.position().subtract(new Vec3(look.x, 0.0, look.z).normalize().scale(distance));
    }

    private static void hear(ServerPlayer player, SoundEvent sound, Vec3 at, float volume) {
        float pitch = 0.9F + player.getRandom().nextFloat() * 0.2F;
        player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.AMBIENT,
                at.x, at.y, at.z, volume, pitch, player.getRandom().nextLong()));
    }

    private Sanity() {}
}
