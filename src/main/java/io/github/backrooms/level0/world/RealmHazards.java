package io.github.backrooms.level0.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.Act2Blocks;
import io.github.backrooms.level0.registry.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;

/** What the levels of Act 2 do to people. Everything is checked once a second, a little later for each player. */
public final class RealmHazards {
    /** Seconds somebody can read in Level 5.3 before it starts to read them. */
    private static final int STUDIOUS = 60 * 8;
    private static final Map<ServerPlayer, Integer> READING = new WeakHashMap<>();
    private static final Map<ServerPlayer, Integer> STARING = new WeakHashMap<>();

    interface Hazard {
        void act(ServerLevel level, Realm realm, ServerPlayer player);
    }

    private static final Map<Sublevel, Hazard> HAZARDS = new HashMap<>();

    public static void register() {
        HAZARDS.put(Sublevel.LEVEL_5, RealmHazards::hotel);
        HAZARDS.put(Sublevel.LIBRARY, RealmHazards::library);
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.players().isEmpty() || !(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return;
            if (!generator.sublevel.isAct2()) return;
            Hazard hazard = HAZARDS.get(generator.sublevel);
            if (hazard == null) return;
            for (ServerPlayer player : List.copyOf(level.players())) {
                if (player.isSpectator() || player.isCreative() || !player.isAlive() || (level.getGameTime() + player.getId()) % 20 != 0) continue;
                hazard.act(level, generator.realm(), player);
            }
        });
    }

    /** Level 5: steam in the boiler rooms, and faces in the wallpaper for those who look too long. */
    private static void hotel(ServerLevel level, Realm realm, ServerPlayer player) {
        LevelHazards.steam(level, player, level.getGameTime());
        boolean staring = player.pick(4.0, 1.0F, false) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && level.getBlockState(hit.getBlockPos()).is(Act2Blocks.HOTEL_WALLPAPER);
        if (!staring) {
            STARING.remove(player);
            return;
        }
        if (STARING.merge(player, 1, Integer::sum) < 6) return;
        STARING.remove(player);
        Journal.hazard(player, "faces");
        Sanity.change(player, -6.0F);
        level.playSound(null, player.blockPosition(), ModSounds.PLAYER_WHISPER, SoundSource.AMBIENT, 0.7F, 1.1F);
    }

    /** Level 5.3: books come off the shelves, and after a while so does what people know. */
    private static void library(ServerLevel level, Realm realm, ServerPlayer player) {
        RandomSource random = player.getRandom();
        int seconds = READING.merge(player, 1, Integer::sum);
        if (seconds == STUDIOUS - 30) player.sendOverlayMessage(Component.translatable("message.backrooms_level0.library.headache"));
        if (seconds > STUDIOUS && seconds % 5 == 0) {
            Journal.hazard(player, "forgetting");
            Sanity.change(player, -2.0F);
            if (player.totalExperience > 0) player.giveExperiencePoints(-Math.min(player.totalExperience, 2));
        }
        if (random.nextInt(player.isSprinting() ? 12 : 45) != 0) return;
        BlockPos shelf = null;
        for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-1, 2, -1), player.blockPosition().offset(1, 4, 1))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Act2Blocks.DUSTY_BOOKCASE)) shelf = pos.immutable();
        }
        if (shelf == null) return;
        Journal.hazard(player, "falling_books");
        level.playSound(null, shelf, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.BLOCKS, 1.0F, 0.7F);
        level.sendParticles(ParticleTypes.WHITE_ASH, player.getX(), player.getY(1.2), player.getZ(), 30, 0.4, 0.4, 0.4, 0.0);
        player.hurtServer(level, level.damageSources().fallingBlock(player), 3.0F);
        if (random.nextInt(4) == 0) level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY() + 1.0, player.getZ(), new ItemStack(Items.BOOK)));
    }

    /** Leaving is what helps. */
    static void forget(ServerPlayer player) {
        READING.remove(player);
    }

    private RealmHazards() {}
}
