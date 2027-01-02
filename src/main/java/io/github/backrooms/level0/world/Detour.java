package io.github.backrooms.level0.world;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.registry.ModGameRules;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

/**
 * How people get to Level 974, and out of it again. Now and then, somebody who goes from one level to another with something
 * cute in their hands arrives at Kitty's instead. Give it to Kitty, and the journey goes on where it was meant to. What that
 * was is kept in {@link WorldRecords}.
 */
public final class Detour {
    public static final TagKey<Item> CUTE = TagKey.create(Registries.ITEM, BackroomsMod.id("cute"));
    /** One journey in this many. */
    static final int ODDS = 20;

    /** Called before every journey between levels. Returns whether it has led somewhere else. A null target is Level 0. */
    static boolean divert(ServerLevel from, ServerPlayer player, @Nullable Sublevel target) {
        if (!player.getMainHandItem().is(CUTE) && !player.getOffhandItem().is(CUTE)) return false;
        if (target == Sublevel.KITTYS_HOUSE || target == Sublevel.LEVEL_RUN || !(from.getChunkSource().getGenerator() instanceof BackroomsChunkGenerator)) return false;
        if (isIn(from, Sublevel.KITTYS_HOUSE) || isIn(from, Sublevel.LEVEL_RUN) || player.getRandom().nextInt(ODDS) != 0) return false;
        return visit(from, player, target);
    }

    static boolean isIn(ServerLevel level, Sublevel what) {
        return level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator && generator.sublevel == what;
    }

    /** Off to Kitty's, with a note about where this was supposed to go. */
    public static boolean visit(ServerLevel from, ServerPlayer player, @Nullable Sublevel target) {
        if (!from.getGameRules().get(ModGameRules.rule(Feature.KITTYS_HOUSE))) return false;
        WorldRecords.of(from.getServer()).setStay(player.getUUID(), new Trip(from.dimension().identifier().toString(), player.getBlockX(), player.getBlockY(), player.getBlockZ(),
                target == null ? Feature.LEVEL_0.id : target.id, false));
        NoclipHandler.transfer(from, player, Sublevel.KITTYS_HOUSE);
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.kitty.arrive"));
        ModTriggers.fire(player, "detour");
        return true;
    }

    /** Kitty is happy. On with the journey, as if nothing had happened. Without one, to Level 0. */
    public static void release(ServerPlayer player) {
        ServerLevel here = player.level();
        WorldRecords records = WorldRecords.of(here.getServer());
        Trip trip = records.stay(player.getUUID());
        records.setStay(player.getUUID(), null);
        ModTriggers.fire(player, "cute_gift");
        Sublevel target = trip == null || trip.target().equals(Feature.LEVEL_0.id) ? null : Sublevel.byId(trip.target());
        ServerLevel from = trip == null ? null : here.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(trip.dimension())));
        // Where they would have come out depends on where they went in.
        boolean there = NoclipHandler.transferFrom(from == null ? here : from, player, target, trip == null ? 0 : trip.x(), trip == null ? 0 : trip.z());
        if (!there) NoclipHandler.transferFrom(here, player, null, trip == null ? 0 : trip.x(), trip == null ? 0 : trip.z());
    }

    /** What the computer in the house says about it: the id of a place, or null. */
    public static @Nullable String destination(ServerPlayer player) {
        Trip trip = WorldRecords.of(player.level().getServer()).stay(player.getUUID());
        return trip == null ? null : trip.target();
    }

    private Detour() {}
}
