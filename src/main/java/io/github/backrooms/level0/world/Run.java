package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.entity.BackroomsMonster;
import io.github.backrooms.level0.entity.Pursuer;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Places;
import io.github.backrooms.level0.registry.ModEffects;
import io.github.backrooms.level0.registry.ModEntities;
import io.github.backrooms.level0.registry.ModGameRules;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Level !, "Run For Your Life!". Ten thousand blocks with something behind you that never gets tired.
 *
 * <p>There are two ways into it: a doorway without a sign, and the first time somebody would die in the Backrooms. Then they wake up
 * here instead, whole and fed. Whoever gets to the other end is back where they died, with everything they had, and what killed
 * them is gone. Each of these happens once per player. What has happened to whom is in {@link WorldRecords}.
 *
 * <p>Nobody dies in the corridor itself: those who are caught are thrown out where they came from, and die there, so
 * that their things lie where they can get at them.
 */
public final class Run {
    /** Blocks per tick. Running with what the level gives people is about 0.5. */
    private static final double SLOW = 0.4, FAST = 0.45;
    private static final double START = 34.0, FAR = 72.0;
    private static final int PACK = 3;

    /** Somebody who is in the corridor right now. */
    private static final class Runner {
        double front;
        int ticks, food;
        float saturation;
        final List<Pursuer> pack = new ArrayList<>();
    }

    private static final Map<UUID, Runner> RUNNERS = new HashMap<>();
    /** Everybody who has to go somewhere as soon as this tick is over. True: to die there. */
    private static final Map<UUID, Boolean> LEAVING = new HashMap<>();
    private static final Set<UUID> ENTERING = new HashSet<>(), DYING = new HashSet<>();
    /** Whoever has just come back, and for how many more ticks nothing may come near them. */
    private static final Map<UUID, Integer> SAFE = new HashMap<>();
    /** Where people last stood on solid ground. */
    private static final Map<ServerPlayer, BlockPos> GROUND = new WeakHashMap<>();

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DEATH.register((victim, source, amount) -> !(victim instanceof ServerPlayer player) || dies(player, source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)));
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim, source, amount) -> !(victim instanceof ServerPlayer player)
                || !ENTERING.contains(player.getUUID()) && !LEAVING.containsKey(player.getUUID()) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY));
        ServerTickEvents.END_SERVER_TICK.register(Run::move);
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.players().isEmpty()) return;
            boolean here = Detour.isIn(level, Sublevel.LEVEL_RUN), backrooms = here || Places.isBackrooms(level);
            for (ServerPlayer player : List.copyOf(level.players())) {
                if (here) run(level, player);
                else if (backrooms && player.onGround() && (level.getGameTime() + player.getId()) % 10 == 0 && Landings.isSafe(level, player.blockPosition())) GROUND.put(player, player.blockPosition());
            }
        });
    }

    private static boolean isOn(ServerLevel level) {
        return level.getGameRules().get(ModGameRules.rule(Feature.LEVEL_RUN));
    }

    private static String done(ServerPlayer player) {
        return "outran/" + player.getUUID();
    }

    private static String revived(ServerPlayer player) {
        return "revived/" + player.getUUID();
    }

    // ------------------------------------------------------------------ in

    /** Through the doorway without a sign. It is a wall again for those who have been through all of it. */
    static boolean enter(ServerLevel from, ServerPlayer player) {
        WorldRecords records = WorldRecords.of(from.getServer());
        if (!isOn(from) || records.tally(done(player)) > 0) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.run.sealed"));
            return false;
        }
        records.setRun(player.getUUID(), trip(from, player, player.blockPosition(), false));
        return begin(from, player);
    }

    private static Trip trip(ServerLevel from, ServerPlayer player, BlockPos at, boolean revival) {
        return new Trip(from.dimension().identifier().toString(), at.getX(), at.getY(), at.getZ(), "", revival);
    }

    private static boolean begin(ServerLevel from, ServerPlayer player) {
        RUNNERS.remove(player.getUUID());
        if (!NoclipHandler.transfer(from, player, Sublevel.LEVEL_RUN)) return false;
        player.connection.send(new ClientboundSetTitlesAnimationPacket(5, 50, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.backrooms_level0.run.title")));
        return true;
    }

    /** Asked for every player who is about to die. Returns whether they do. */
    private static boolean dies(ServerPlayer player, boolean certain) {
        UUID id = player.getUUID();
        if (DYING.contains(id) || certain || player.isCreative()) return true;
        ServerLevel level = player.level();
        WorldRecords records = WorldRecords.of(level.getServer());
        if (Detour.isIn(level, Sublevel.LEVEL_RUN)) {
            if (records.run(id) == null) return true;
            player.setHealth(1.0F);
            LEAVING.put(id, true);
            return false;
        }
        if (!Places.isBackrooms(level) || !isOn(level) || records.tally(revived(player)) > 0) return true;
        // Something better is at hand.
        if (player.getMainHandItem().is(Items.TOTEM_OF_UNDYING) || player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return true;
        BlockPos at = player.blockPosition();
        if (!Landings.isSafe(level, at)) at = GROUND.getOrDefault(player, at);
        records.tally(revived(player), 1);
        records.setRun(id, trip(level, player, at, true));
        heal(player);
        ENTERING.add(id);
        return false;
    }

    private static void heal(ServerPlayer player) {
        player.removeAllEffects();
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(10.0F);
        player.clearFire();
        player.setAirSupply(player.getMaxAirSupply());
        player.setTicksFrozen(0);
        player.resetFallDistance();
    }

    // ------------------------------------------------------------------ out

    private static void move(MinecraftServer server) {
        if (!ENTERING.isEmpty()) {
            for (UUID id : Set.copyOf(ENTERING)) {
                ENTERING.remove(id);
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                if (player == null) continue;
                begin(player.level(), player);
                player.sendSystemMessage(Component.translatable("message.backrooms_level0.run.chance"));
                ModTriggers.fire(player, "second_chance");
            }
        }
        for (UUID id : Set.copyOf(DYING)) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player != null && player.isAlive()) player.hurtServer(player.level(), player.damageSources().genericKill(), Float.MAX_VALUE);
            // Whoever has logged out in the meantime dies as soon as they are back.
            if (player != null && !player.isAlive()) DYING.remove(id);
        }
        for (Map.Entry<UUID, Integer> one : Map.copyOf(SAFE).entrySet()) {
            ServerPlayer player = server.getPlayerList().getPlayer(one.getKey());
            // Not all at once: what was there is only loaded again after they have arrived.
            if (player != null && one.getValue() % 5 == 0) clear(player);
            if (player == null || one.getValue() <= 0) SAFE.remove(one.getKey());
            else SAFE.put(one.getKey(), one.getValue() - 1);
        }
        if (LEAVING.isEmpty()) return;
        for (Map.Entry<UUID, Boolean> one : Map.copyOf(LEAVING).entrySet()) {
            LEAVING.remove(one.getKey());
            ServerPlayer player = server.getPlayerList().getPlayer(one.getKey());
            if (player != null && one.getValue()) lose(server, player);
        }
    }

    /** At the end of the corridor. */
    static void finish(ServerLevel level, ServerPlayer player) {
        WorldRecords records = WorldRecords.of(level.getServer());
        Trip trip = records.run(player.getUUID());
        records.setRun(player.getUUID(), null);
        records.tally(done(player), 1);
        forget(player);
        ModTriggers.fire(player, "outran");
        player.removeEffect(MobEffects.SPEED);
        if (trip == null || !trip.revival()) {
            if (!NoclipHandler.transfer(level, player, Sublevel.SNACKROOMS)) NoclipHandler.transfer(level, player, null);
            return;
        }
        heal(player);
        ServerLevel home = level(level.getServer(), trip);
        if (home == null || !NoclipHandler.put(player, home, trip.x(), trip.y(), trip.z())) {
            NoclipHandler.transfer(level, player, null);
            return;
        }
        // Whatever it was, it is not waiting there any more.
        SAFE.put(player.getUUID(), 20 * 12);
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 20 * 12, 3));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 12));
        player.sendSystemMessage(Component.translatable("message.backrooms_level0.run.back"));
    }

    private static void clear(ServerPlayer player) {
        for (BackroomsMonster monster : player.level().getEntitiesOfClass(BackroomsMonster.class, player.getBoundingBox().inflate(28.0, 10.0, 28.0), BackroomsMonster::isUnsettling)) monster.discard();
    }

    private static @Nullable ServerLevel level(MinecraftServer server, Trip trip) {
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(trip.dimension())));
    }

    private static void lose(MinecraftServer server, ServerPlayer player) {
        WorldRecords records = WorldRecords.of(server);
        Trip trip = records.run(player.getUUID());
        records.setRun(player.getUUID(), null);
        forget(player);
        ServerLevel home = trip == null ? null : level(server, trip);
        if (home != null) NoclipHandler.put(player, home, trip.x(), trip.y(), trip.z());
        // Nothing can happen to people whose screen is still loading.
        DYING.add(player.getUUID());
    }

    private static void forget(ServerPlayer player) {
        Runner runner = RUNNERS.remove(player.getUUID());
        if (runner != null) runner.pack.forEach(Pursuer::discard);
    }

    // ------------------------------------------------------------------ and in between

    private static void run(ServerLevel level, ServerPlayer player) {
        if (player.isSpectator() || player.isCreative() || !player.isAlive() || player.isChangingDimension() || !player.connection.hasClientLoaded() || LEAVING.containsKey(player.getUUID())) return;
        // Also after logging in again. It has waited.
        Runner runner = RUNNERS.computeIfAbsent(player.getUUID(), id -> {
            Runner fresh = new Runner();
            fresh.front = player.getX() - START;
            fresh.food = Math.max(7, player.getFoodData().getFoodLevel());
            fresh.saturation = player.getFoodData().getSaturationLevel();
            return fresh;
        });
        int ticks = runner.ticks++;
        // Nobody gets hungry in here, and nobody gets tired.
        if (player.getFoodData().getFoodLevel() < runner.food) player.getFoodData().setFoodLevel(runner.food);
        player.getFoodData().setSaturation(Math.max(1.0F, runner.saturation));
        if (ticks % 40 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 80, 3, true, false));
            player.removeEffect(MobEffects.SLOWNESS);
            player.removeEffect(ModEffects.FRACTURE);
        }
        double x = player.getX();
        if (ticks % 20 == 0) {
            int left = Math.max(0, (int) (LongCorridor.LENGTH - x));
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.run.left", left));
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        // A few seconds to understand.
        if (ticks < 70) return;
        runner.front = Math.max(runner.front + SLOW + (FAST - SLOW) * Math.clamp(x / LongCorridor.LENGTH, 0.0, 1.0), x - FAR);
        double behind = x - runner.front;
        pack(level, runner, player);
        int beat = behind < 16.0 ? 7 : behind < 34.0 ? 12 : 20;
        if (ticks % beat == 0) {
            player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.PURSUIT), SoundSource.HOSTILE,
                    runner.front, player.getEyeY(), 0.0, (float) Math.clamp(3.2 - behind / 30.0, 0.5, 3.0), 1.0F, player.getRandom().nextLong()));
        }
        if (behind > 1.2) return;
        Journal.hazard(player, "pursuit");
        LEAVING.put(player.getUUID(), true);
    }

    /** Three of them side by side, and nothing but the dark after that. */
    private static void pack(ServerLevel level, Runner runner, ServerPlayer player) {
        runner.pack.removeIf(one -> one.isRemoved() || one.level() != level);
        while (runner.pack.size() < PACK) {
            Pursuer one = ModEntities.PURSUER.create(level, EntitySpawnReason.EVENT);
            if (one == null) return;
            one.snapTo(runner.front, LongCorridor.FLOOR + 1, 0.0, -90.0F, 0.0F);
            level.addFreshEntity(one);
            runner.pack.add(one);
        }
        for (int i = 0; i < PACK; i++) {
            double sway = Math.sin((runner.ticks + i * 40) * 0.21) * 0.5;
            runner.pack.get(i).chase(new Vec3(runner.front - 1.2 - i % 2 * 1.6, LongCorridor.FLOOR + 1, (i - 1) * 2.4 + 0.5 + sway), -90.0F);
        }
        if (runner.ticks % 30 == 0) Journal.observe(player, "entity.pursuer");
    }

    private Run() {}
}
