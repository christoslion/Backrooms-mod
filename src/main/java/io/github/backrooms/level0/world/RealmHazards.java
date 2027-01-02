package io.github.backrooms.level0.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.entity.Hayruler;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.Act2Blocks;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModComponents;
import io.github.backrooms.level0.registry.ModEffects;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** What the levels of Act 2 do to people. Everything is checked once a second, a little later for each player. */
public final class RealmHazards {
    /** Seconds somebody can read in Level 5.3 before it starts to read them. */
    private static final int STUDIOUS = 60 * 8;
    private static final Map<ServerPlayer, Integer> READING = new WeakHashMap<>();
    private static final Map<ServerPlayer, Integer> STARING = new WeakHashMap<>();

    /** Seconds under water, where that matters. */
    private static final Map<ServerPlayer, Integer> DROWNING = new WeakHashMap<>();
    /** Seconds until the next gust. */
    private static final Map<ServerPlayer, Integer> GUST = new WeakHashMap<>();

    /** What still glows in Level 6: the signs above the doorways, and what people have built to live there. */
    private static final Set<Block> SPARED = Set.of(ModBlocks.LEVEL_SIGN, ModBlocks.EXIT_SIGN, Act2Blocks.SANITY_LAMP, Act2Blocks.GROW_RACK);

    interface Hazard {
        void act(ServerLevel level, Realm realm, ServerPlayer player);
    }

    private static final Map<Sublevel, Hazard> HAZARDS = new HashMap<>();

    public static void register() {
        HAZARDS.put(Sublevel.LEVEL_5, RealmHazards::hotel);
        HAZARDS.put(Sublevel.LIBRARY, RealmHazards::library);
        HAZARDS.put(Sublevel.LEVEL_6, RealmHazards::darkness);
        HAZARDS.put(Sublevel.VANTABLACK, RealmHazards::vantablack);
        HAZARDS.put(Sublevel.LEVEL_7, RealmHazards::ocean);
        HAZARDS.put(Sublevel.EVACUATION, RealmHazards::evacuation);
        HAZARDS.put(Sublevel.FORSAKEN_DEBRIS, RealmHazards::gusts);
        HAZARDS.put(Sublevel.HADAL_ZONE, RealmHazards::trench);
        HAZARDS.put(Sublevel.TARTAREAL_ZONE, RealmHazards::trench);
        HAZARDS.put(Sublevel.DEAD_CAVERNS, RealmHazards::frequencies);
        HAZARDS.put(Sublevel.SANCTUM, RealmHazards::hallowed);
        HAZARDS.put(Sublevel.HAY_BALE_HEAVEN, RealmHazards::heaven);
        HAZARDS.put(Sublevel.REFUGE, RealmHazards::refuge);
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayer farmer && !farmer.isCreative() && state.is(Blocks.HAY_BLOCK) && level.dimension().equals(BackroomsMod.dimension(Sublevel.HAY_BALE_HEAVEN))) Hayruler.offend(farmer);
        });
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

    // ------------------------------------------------------------------ Level 6

    /** No light lasts here. What is left is the sound of waves, and it comes from the way on. */
    private static void darkness(ServerLevel level, Realm realm, ServerPlayer player) {
        boolean went = false;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.has(ModComponents.LIT)) continue;
            stack.remove(ModComponents.LIT);
            went = true;
        }
        for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-6, -3, -6), player.blockPosition().offset(6, 4, 6))) {
            BlockState state = level.getBlockState(pos);
            if (state.getLightEmission() < 4 || state.getBlock() instanceof ThresholdBlock || SPARED.contains(state.getBlock()) || state.getDestroySpeed(level, pos) < 0.0F || state.getDestroySpeed(level, pos) > 4.0F) continue;
            level.destroyBlock(pos.immutable(), true);
            went = true;
        }
        if (went) {
            Journal.hazard(player, "lights_out");
            level.playSound(null, player.blockPosition(), SoundEvents.CANDLE_EXTINGUISH, SoundSource.AMBIENT, 1.0F, 0.6F);
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.lights_out"));
        }
        if (level.getGameTime() / 20 % 5 != player.getId() % 5) return;
        int[] main = realm.mainNear(Math.floorDiv(player.getBlockX(), Realm.SITE), Math.floorDiv(player.getBlockZ(), Realm.SITE));
        if (main == null) return;
        Vec3 way = new Vec3(main[0] * Realm.SITE + 8.5 - player.getX(), 0.0, main[1] * Realm.SITE + 8.5 - player.getZ());
        double distance = way.length();
        if (distance < 6.0) return;
        Vec3 from = player.position().add(way.scale(10.0 / distance));
        float volume = (float) Math.clamp(1.1 - distance / 400.0, 0.12, 1.0);
        player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.WAVES), SoundSource.AMBIENT,
                from.x, player.getEyeY(), from.z, volume, 1.0F, player.getRandom().nextLong()));
    }

    /** Level 6.3: voices that know too much, and paint that has gone off. */
    private static void vantablack(ServerLevel level, Realm realm, ServerPlayer player) {
        RandomSource random = player.getRandom();
        if (random.nextInt(25) == 0) {
            Journal.hazard(player, "voices");
            Sanity.change(player, -4.0F);
            level.playSound(null, player.blockPosition().offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3), ModSounds.PLAYER_WHISPER, SoundSource.AMBIENT, 1.0F, 0.6F + random.nextFloat() * 0.3F);
        }
        if (!level.getBlockState(player.getOnPos()).is(Act2Blocks.ROTTEN_PAINT)) return;
        Journal.hazard(player, "the_rot");
        player.addEffect(new MobEffectInstance(MobEffects.WITHER, 50));
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50));
    }

    // ------------------------------------------------------------------ Level 7 and below

    /** An Air Canister: full lungs, and for two minutes the water cannot do anything to them. */
    public static boolean breathe(ServerLevel level, ServerPlayer player) {
        if (player.getAirSupply() >= player.getMaxAirSupply() && !player.isInWater()) return false;
        player.setAirSupply(player.getMaxAirSupply());
        DROWNING.remove(player);
        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 20 * 120));
        level.playSound(null, player.blockPosition(), ModSounds.ITEM_CANISTER, SoundSource.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    private static boolean isProtected(ServerPlayer player) {
        return player.hasEffect(MobEffects.WATER_BREATHING) || player.hasEffect(MobEffects.CONDUIT_POWER);
    }

    /** People can hold their breath much longer here, and nobody has found out why. The pressure is the usual one. */
    private static void ocean(ServerLevel level, Realm realm, ServerPlayer player) {
        if (!player.isUnderWater()) return;
        if (player.getAirSupply() > 0) player.setAirSupply(Math.min(player.getMaxAirSupply(), player.getAirSupply() + 15));
        int depth = ((Sea) realm).surface - player.getBlockY();
        if (depth < 60 || isProtected(player)) return;
        Journal.hazard(player, "pressure");
        if (player.getRandom().nextInt(8) == 0) level.playSound(null, player.blockPosition(), ModSounds.PRESSURE, SoundSource.AMBIENT, 0.8F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        Sanity.change(player, -0.3F);
        player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 60, 0, true, false));
        if (depth > 90) player.hurtServer(level, level.damageSources().drown(), 1.0F + (depth - 90) / 20.0F);
    }

    /** Nobody drowns in the deep zones. It only feels like it, and after a while that is no better. */
    private static void trench(ServerLevel level, Realm realm, ServerPlayer player) {
        if (!player.isUnderWater()) {
            DROWNING.remove(player);
            return;
        }
        player.setAirSupply(Math.max(player.getAirSupply(), 60));
        if (isProtected(player)) return;
        boolean city = realm.sublevel == Sublevel.TARTAREAL_ZONE;
        int seconds = DROWNING.merge(player, 1, Integer::sum), depth = ((Sea) realm).surface - player.getBlockY();
        if (!city && depth > 80) {
            Journal.hazard(player, "pressure");
            if (seconds % 9 == 0) level.playSound(null, player.blockPosition(), ModSounds.PRESSURE, SoundSource.AMBIENT, 0.9F, 0.7F);
            if (seconds % 4 == 0) player.hurtServer(level, level.damageSources().drown(), 1.0F);
        }
        if (seconds < (city ? 60 : 90)) return;
        Journal.hazard(player, "burning_lungs");
        Sanity.change(player, -0.4F);
        if (seconds % 5 == 0) player.hurtServer(level, level.damageSources().drown(), 2.0F);
    }

    /** Level 7.6: shelves that come down, and water that should have been pumped out long ago. */
    private static void evacuation(ServerLevel level, Realm realm, ServerPlayer player) {
        if (player.isInWater()) {
            if (DROWNING.merge(player, 1, Integer::sum) < 4) return;
            Journal.hazard(player, "foul_bilge");
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 70));
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 160));
            return;
        }
        DROWNING.remove(player);
        if (player.getRandom().nextInt(player.isSprinting() ? 8 : 60) != 0) return;
        for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-1, 1, -1), player.blockPosition().offset(1, 3, 1))) {
            if (!level.getBlockState(pos).is(Act2Blocks.DUSTY_BOOKCASE)) continue;
            Journal.hazard(player, "avalanche");
            level.playSound(null, pos, ModSounds.AVALANCHE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(1.0), player.getZ(), 30, 0.6, 0.6, 0.6, 0.02);
            player.hurtServer(level, level.damageSources().fallingBlock(player), 6.0F);
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
            return;
        }
    }

    /** Level 7.7: wind that can be heard coming. Crouching, or anything between it and you, is enough. */
    private static void gusts(ServerLevel level, Realm realm, ServerPlayer player) {
        if (player.getY() < ((Sea) realm).surface + 12 || !isOutside(level, player)) {
            GUST.remove(player);
            return;
        }
        int until = GUST.merge(player, -1, Integer::sum);
        if (until < 0) {
            GUST.put(player, 18 + player.getRandom().nextInt(25));
        } else if (until == 3) {
            level.playSound(null, player.blockPosition(), ModSounds.GUST, SoundSource.AMBIENT, 1.0F, 1.0F);
        } else if (until == 0 && !player.isShiftKeyDown()) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0;
            player.setDeltaMovement(Math.cos(angle) * 0.9, 0.3, Math.sin(angle) * 0.9);
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
            Journal.hazard(player, "gusts");
        }
    }

    private static boolean isOutside(ServerLevel level, ServerPlayer player) {
        for (int i = 2; i < 12; i++) {
            if (!level.getBlockState(player.blockPosition().above(i)).getCollisionShape(level, player.blockPosition().above(i)).isEmpty()) return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ Levels 8 to 11

    /** Level 8.1: a sound too low to hear comes out of the walls. Ten minutes of it are too much for anybody. */
    private static void frequencies(ServerLevel level, Realm realm, ServerPlayer player) {
        int seconds = READING.merge(player, 1, Integer::sum);
        if (seconds % 40 == 0) level.playSound(null, player.blockPosition(), ModSounds.LOW_FREQUENCY, SoundSource.AMBIENT, 0.9F, 0.9F + player.getRandom().nextFloat() * 0.2F);
        if (seconds < 180) return;
        Journal.hazard(player, "low_frequencies");
        Sanity.change(player, -0.3F);
        if (seconds % 60 == 0) player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200));
        if (seconds > 600 && seconds % 45 == 0) player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80));
    }

    /** The Grounds of Obdurate Virtue heal everybody who stands on them, whoever that is. */
    private static void hallowed(ServerLevel level, Realm realm, ServerPlayer player) {
        if (!level.getBlockState(player.getOnPos()).is(Act2Blocks.HALLOWED_SAND) || player.getHealth() >= player.getMaxHealth()) return;
        player.heal(3.0F);
        player.removeEffect(ModEffects.BLEEDING);
        player.removeEffect(ModEffects.FRACTURE);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY(0.6), player.getZ(), 6, 0.3, 0.5, 0.3, 0.0);
        ModTriggers.fire(player, "healed_by_sand");
    }

    /** Level 10.2: lovely flowers. Somebody who stays among them for too long does not want to leave. */
    private static void heaven(ServerLevel level, Realm realm, ServerPlayer player) {
        boolean flowers = false;
        for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-1, 0, -1), player.blockPosition().offset(1, 1, 1))) {
            if (level.getBlockState(pos).is(BlockTags.SMALL_FLOWERS)) flowers = true;
        }
        if (!flowers) {
            STARING.remove(player);
            return;
        }
        if (STARING.merge(player, 1, Integer::sum) < 8) return;
        STARING.remove(player);
        Journal.hazard(player, "flower_fumes");
        player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200));
        player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 300));
        Sanity.change(player, -4.0F);
    }

    /** Level 11.2: eleven degrees below zero. A roof, a fire or warm clothes are enough. And somebody is running past a window. */
    private static void refuge(ServerLevel level, Realm realm, ServerPlayer player) {
        RandomSource random = player.getRandom();
        if (random.nextInt(70) == 0) {
            Journal.hazard(player, "the_runner");
            Sanity.change(player, -2.0F);
            for (int i = 0; i < 6; i++) {
                level.playSound(null, player.blockPosition().offset(i * 3 - 8, 6, 9), ModSounds.PLAYER_FOOTSTEP, SoundSource.AMBIENT, 1.0F, 1.5F);
            }
        }
        boolean warm = !player.canFreeze() || level.getBrightness(LightLayer.BLOCK, player.blockPosition()) >= 13 || !isOutside(level, player);
        if (warm) {
            GUST.remove(player);
            return;
        }
        int seconds = GUST.merge(player, 1, Integer::sum);
        if (seconds < 45) return;
        Journal.hazard(player, "bitter_cold");
        player.setTicksFrozen(Math.min(player.getTicksRequiredToFreeze() + 60, player.getTicksFrozen() + 45));
    }

    /** Leaving is what helps. */
    static void forget(ServerPlayer player) {
        READING.remove(player);
        DROWNING.remove(player);
        GUST.remove(player);
    }

    private RealmHazards() {}
}
