package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.entity.EntitySpawner;
import io.github.backrooms.level0.entity.Howler;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModComponents;
import io.github.backrooms.level0.registry.ModEntities;
import io.github.backrooms.level0.registry.ModGameRules;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * TH3 SH4DY GR3Y: a handful of small places without colour that share one clock. So far there is only the first, Level 0Zero.
 *
 * <p>The clock is a world clock of its own, backrooms_level0:shady_grey, and what the sky does is in the timeline of the same name. Its
 * day takes {@link #DAY} ticks and its night {@link #NIGHT}, and both have one value each, so that one becomes the other from one tick to
 * the next. How long that really takes is a game rule: the clock simply runs faster or slower. It stands still while nobody is there.
 */
public final class ShadyGrey {
    /** In ticks of the clock. Has to match data/backrooms_level0/timeline/shady_grey.json. */
    public static final int DAY = 24000, NIGHT = 12000;
    /** Everything that belongs to it, and shares the clock and the lack of colour. */
    private static final Set<Sublevel> PARTS = EnumSet.of(Sublevel.GREY_JUNGLE);
    private static final ResourceKey<WorldClock> CLOCK = ResourceKey.create(Registries.WORLD_CLOCK, BackroomsMod.id("shady_grey"));
    private static final Identifier NO_COLOUR = BackroomsMod.id("shady_grey");

    /** Real ticks of howling before it gets dark, unless the day is too short for that. */
    private static final int WARNING = 20 * 60 * 5;
    private static final int PACK = 4, SPAWN_INTERVAL = 20 * 5, NEAR = 18, FAR = 32;
    private static final int PIT_OPEN = 20 * 45;

    /** What the last tick was, by server. Null until there has been one. */
    private static @Nullable Boolean night;
    private static int nextHowl;

    /** A hole in the mud, and what it was made of. */
    private record Pit(ServerLevel level, long closes, Map<BlockPos, BlockState> earth) {}

    private static final List<Pit> PITS = new ArrayList<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ShadyGrey::tick);
        // The lakes are full of Almond Water, as long as it is day.
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack bottle = player.getItemInHand(hand);
            if (!(level instanceof ServerLevel here) || !bottle.is(Items.GLASS_BOTTLE) || !isIn(here)) return InteractionResult.PASS;
            if (!(player.pick(player.blockInteractionRange(), 1.0F, true) instanceof BlockHitResult hit) || !level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) return InteractionResult.PASS;
            level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
            player.setItemInHand(hand, ItemUtils.createFilledResult(bottle, player, isNight(here.getServer()) ? turned(1) : new ItemStack(ModItems.ALMOND_WATER)));
            return InteractionResult.SUCCESS_SERVER;
        });
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (level instanceof ServerLevel here && isIn(here) && state.is(Blocks.JUNGLE_LEAVES) && here.getRandom().nextInt(6) == 0) Block.popResource(level, pos, new ItemStack(ModItems.BRANCH));
        });
    }

    // ------------------------------------------------------------------ the clock

    public static boolean isIn(Level level) {
        return level instanceof ServerLevel server && server.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator && PARTS.contains(generator.sublevel);
    }

    private static Holder<WorldClock> clock(MinecraftServer server) {
        return server.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(CLOCK);
    }

    /** From 0 to DAY + NIGHT. */
    public static int time(MinecraftServer server) {
        return (int) Math.floorMod(server.clockManager().getInstance(clock(server)).totalTicks(), (long) DAY + NIGHT);
    }

    public static boolean isNight(MinecraftServer server) {
        return time(server) >= DAY;
    }

    /** Ticks of the clock for each real one. */
    private static float rate(MinecraftServer server) {
        return DAY / (server.overworld().getGameRules().get(ModGameRules.GREY_DAY) * 1200.0F);
    }

    /** What the hands show, in minutes after twelve: once around during the day, and all the way back at night. */
    public static int shown(MinecraftServer server) {
        int time = time(server);
        return (time < DAY ? (int) (time * 720L / DAY) : (int) ((long) (DAY + NIGHT - time) * 720L / NIGHT)) % 720;
    }

    public static void set(MinecraftServer server, int time) {
        server.clockManager().setTotalTicks(clock(server), time);
    }

    private static boolean isEmpty(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) if (isIn(player.level())) return false;
        return true;
    }

    /** Whoever comes in first hears it strike twelve. Everybody else arrives in the middle of things. */
    static void arrive(MinecraftServer server, @Nullable Sublevel target) {
        if (target == null || !PARTS.contains(target)) return;
        WorldRecords.of(server).tally(HubDoors.VISITED + target.id, 1);
        if (isEmpty(server)) set(server, 0);
    }

    /** For testing, see {@link Objects#completeJournal}: to half a minute before the light goes out, or comes back. */
    static void skip(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        int soon = Math.min(DAY / 4, Math.max(1, (int) (20 * 30 * rate(server))));
        boolean dark = isNight(server);
        set(server, (dark ? DAY + NIGHT : DAY) - soon);
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.grey.skip." + (dark ? "dawn" : "dusk")));
    }

    // ------------------------------------------------------------------ every tick

    private static void tick(MinecraftServer server) {
        ServerClockManager clocks = server.clockManager();
        Holder<WorldClock> clock = clock(server);
        boolean empty = isEmpty(server);
        if (clocks.getInstance(clock).isPaused() != empty) clocks.setPaused(clock, empty);
        float rate = rate(server);
        if (Math.abs(clocks.getInstance(clock).rate() - rate) > 1.0E-4F) clocks.setRate(clock, rate);
        closePits();
        boolean dark = isNight(server);
        boolean changed = night != null && night != dark;
        night = dark;
        if (server.getTickCount() % 20 != 0 && !changed) return;
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            boolean here = isIn(player.level());
            if (here != player.getPostEffects().contains(NO_COLOUR)) {
                if (here) player.addPostEffect(NO_COLOUR);
                else player.removePostEffect(NO_COLOUR);
            }
            turn(player, here && dark);
            if (here && player.isAlive()) visit(player.level(), player, dark, changed);
        }
        if (empty) return;
        if (!dark) howl(server, rate);
        else if (server.getTickCount() % SPAWN_INTERVAL < 20) hunt(server);
    }

    private static void visit(ServerLevel level, ServerPlayer player, boolean dark, boolean changed) {
        if (changed) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.grey." + (dark ? "dusk" : "dawn")));
            level.playSound(null, player.blockPosition(), ModSounds.BLOCK_GREY_CLOCK_STRIKE, SoundSource.AMBIENT, 1.2F, dark ? 0.6F : 1.0F);
            if (dark) Journal.hazard(player, "nightfall");
            else ModTriggers.fire(player, "grey_dawn");
        }
        GreyJungle.tend(level, player);
        if (player.isSpectator() || player.isCreative()) return;
        GreyJungle.keepInside(level, player);
        // It is not water, and at night it is not Almond Water either.
        if (dark && player.isInWater()) {
            player.hurtServer(level, level.damageSources().magic(), 2.0F);
            Journal.hazard(player, "liquid_pain");
        }
    }

    /** Nothing tells people what time it is, except for the clock, and this. Louder and louder towards the end. */
    private static void howl(MinecraftServer server, float rate) {
        float left = (DAY - time(server)) / rate, warning = Math.min(WARNING, DAY / rate / 4.0F);
        if (left > warning) {
            nextHowl = 0;
            return;
        }
        if (nextHowl > 0) {
            nextHowl -= 20;
            return;
        }
        boolean first = left > warning - 60.0F;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!isIn(player.level())) continue;
            RandomSource random = player.getRandom();
            double angle = random.nextDouble() * Math.PI * 2.0, away = 20.0 + 24.0 * left / warning;
            player.level().playSound(null, player.getX() + Math.cos(angle) * away, player.getY() + 6.0, player.getZ() + Math.sin(angle) * away,
                    ModSounds.ENTITY_HOWLER_HOWL, SoundSource.HOSTILE, 4.0F, 0.85F + random.nextFloat() * 0.3F);
            if (first) player.sendOverlayMessage(Component.translatable("message.backrooms_level0.grey.howl"));
        }
        nextHowl = 20 * (5 + (int) (16.0F * left / warning) + server.overworld().getRandom().nextInt(6));
    }

    /** They are only there in the dark, and there are always more. */
    private static void hunt(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel level = player.level();
            if (!isIn(level) || player.isSpectator() || !player.isAlive() || level.getDifficulty() == Difficulty.PEACEFUL) continue;
            if (level.getEntitiesOfClass(Howler.class, player.getBoundingBox().inflate(48.0)).size() >= PACK) continue;
            BlockPos pos = GreyJungle.lair(level, player, NEAR, FAR);
            if (pos != null) EntitySpawner.spawn(level, ModEntities.HOWLER, pos);
        }
    }

    // ------------------------------------------------------------------ Almond Water

    private static ItemStack turned(int count) {
        ItemStack pain = new ItemStack(ModItems.LIQUID_PAIN, count);
        pain.set(ModComponents.TURNED, Unit.INSTANCE);
        return pain;
    }

    /** At night every bottle of Almond Water is Liquid Pain. At dawn, or anywhere else, it is what it was. */
    private static void turn(ServerPlayer player, boolean bad) {
        boolean turned = false;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (bad ? !stack.is(ModItems.ALMOND_WATER) : !stack.has(ModComponents.TURNED)) continue;
            Item was = stack.getItem();
            player.getInventory().setItem(slot, was == ModItems.ALMOND_WATER ? turned(stack.getCount()) : new ItemStack(ModItems.ALMOND_WATER, stack.getCount()));
            turned = true;
        }
        if (turned && bad) Journal.hazard(player, "liquid_pain");
    }

    // ------------------------------------------------------------------ the way down

    /**
     * Five lines in the mud, and three by three blocks of it fall away. Ten blocks down there is nothing but darkness, wherever somebody
     * digs in here, so this only saves the digging. It closes again.
     */
    public static void open(ServerLevel level, BlockPos middle) {
        Map<BlockPos, BlockState> earth = new HashMap<>();
        level.removeBlock(middle, false);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int down = 1; down <= GreyJungle.DEPTH + 3; down++) {
                    BlockPos pos = middle.offset(dx, -down, dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.is(ModBlocks.THRESHOLD) || state.is(ModBlocks.STATIC)) break;
                    earth.put(pos, state);
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        PITS.add(new Pit(level, level.getGameTime() + PIT_OPEN, earth));
        level.playSound(null, middle, ModSounds.BLOCK_PENTAGRAM_OPEN, SoundSource.BLOCKS, 1.6F, 1.0F);
    }

    private static void closePits() {
        for (Iterator<Pit> all = PITS.iterator(); all.hasNext();) {
            Pit pit = all.next();
            if (pit.level.getGameTime() < pit.closes) continue;
            // Not on top of somebody.
            boolean taken = pit.level.players().stream().anyMatch(player -> pit.earth.containsKey(player.blockPosition()) || pit.earth.containsKey(player.blockPosition().above()));
            if (taken) continue;
            pit.earth.forEach((pos, state) -> {
                if (pit.level.getBlockState(pos).isAir()) pit.level.setBlock(pos, state, Block.UPDATE_ALL);
            });
            all.remove();
        }
    }

    /** Digging only leads anywhere during the day. */
    static boolean isShut(ServerLevel from, ServerPlayer player) {
        if (!isIn(from) || !isNight(from.getServer())) return false;
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.grey.shut"));
        return true;
    }

    private ShadyGrey() {}
}
