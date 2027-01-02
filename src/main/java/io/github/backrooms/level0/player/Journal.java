package io.github.backrooms.level0.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.entity.BackroomsMonster;
import io.github.backrooms.level0.registry.ModGameRules;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModTriggers;
import io.github.backrooms.level0.world.Feature;
import io.github.backrooms.level0.world.WorldRecords;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Fills in each player's Field Journal as they play. Runs on the server only. */
public final class Journal {
    private static final int INTERVAL = 10;
    private static final double SIGHT = 20.0;
    /** Journal milestones that have an advancement. */
    private static final int[] PLACE_MILESTONES = {5, 10};

    /** Where each player was last seen. Forgotten on logout, so logging in never counts as a journey. */
    private static final Map<ServerPlayer, Feature> LAST_PLACE = new WeakHashMap<>();

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % INTERVAL != 0) return;
            boolean backrooms = Places.isBackrooms(level);
            for (ServerPlayer player : List.copyOf(level.players())) {
                PlayerData.setLost(player, backrooms && level.getGameRules().get(ModGameRules.NAVIGATION));
                if (player.isSpectator() || !player.isAlive()) continue;
                arrive(player);
                if (backrooms) lookAround(level, player);
            }
        });
    }

    /** Called regularly, and right after every journey between levels. Notices walking across a border too. */
    public static void arrive(ServerPlayer player) {
        ServerLevel level = player.level();
        Feature place = Places.at(level, player.blockPosition());
        if (place != null && JournalData.isApart(place)) {
            // A detour, not a connection. Where they were before still counts as where they come from.
            visit(player, place);
            return;
        }
        Feature before = place == null ? LAST_PLACE.remove(player) : LAST_PLACE.put(player, place);
        if (place == null) {
            if (before != null) ModTriggers.fire(player, "escaped");
            return;
        }
        if (place == before) return;

        JournalData old = PlayerData.journal(player), journal = old.withNode(place.id);
        if (before != null) journal = journal.withEdge(before.id, place.id);
        if (!journal.received()) {
            journal = journal.asReceived();
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.FIELD_JOURNAL), Prediction.SERVER_ONLY);
        }
        ModTriggers.fire(player, "entered_" + place.id);
        WorldRecords.of(level.getServer()).find(place);
        if (journal == old) return;
        PlayerData.setJournal(player, journal);
        if (!old.nodes().contains(place.id)) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.journal.place",
                    Component.translatable("journal.backrooms_level0." + place.id)));
        }
        if (SecondAct.hasBegun(journal) && !SecondAct.hasBegun(old)) SecondAct.begin(player);
        milestones(player, journal);
    }

    /** Writes down that there is such a place, and nothing about how to get there. */
    private static void visit(ServerPlayer player, Feature place) {
        JournalData old = PlayerData.journal(player);
        if (old.nodes().contains(place.id)) return;
        PlayerData.setJournal(player, old.withNode(place.id));
        ModTriggers.fire(player, "entered_" + place.id);
        WorldRecords.of(player.level().getServer()).find(place);
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.journal.place", Component.translatable("journal.backrooms_level0." + place.id)));
        milestones(player, PlayerData.journal(player));
    }

    private static void milestones(ServerPlayer player, JournalData journal) {
        for (int count : PLACE_MILESTONES) {
            if (journal.nodes().size() >= count) ModTriggers.fire(player, "places_" + count);
        }
        if (journal.nodes().size() >= Feature.values().length) ModTriggers.fire(player, "places_all");
        if (journal.twoWayEdges() >= 1) ModTriggers.fire(player, "two_way");
        if (journal.twoWayEdges() >= 8) ModTriggers.fire(player, "two_way_8");
        if (journal.noteCount() >= 10) ModTriggers.fire(player, "notes_10");
        for (Guide guide : Guide.values()) {
            if (guide.isComplete(journal) && guide.notes.size() >= 3) ModTriggers.fire(player, "place_complete");
        }
    }

    /** Creatures are recorded once the player has had a proper look at them. */
    private static void lookAround(ServerLevel level, ServerPlayer player) {
        for (BackroomsMonster monster : level.getEntitiesOfClass(BackroomsMonster.class, player.getBoundingBox().inflate(SIGHT))) {
            if (monster.isWatchedBy(player)) observe(player, "entity." + BuiltInRegistries.ENTITY_TYPE.getKey(monster.getType()).getPath());
        }
    }

    /** Writes something down about the place the player is in. Does nothing if it is there already. */
    public static void observe(ServerPlayer player, String note) {
        Feature place = Places.at(player.level(), player.blockPosition());
        if (place == null) return;
        JournalData old = PlayerData.journal(player), journal = old.withNote(place.id, note);
        if (journal == old) return;
        PlayerData.setJournal(player, journal);
        if (!note.startsWith("loot.")) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.journal.note",
                    Component.translatable("journal.backrooms_level0." + note)));
        }
        ModTriggers.fire(player, note);
        milestones(player, journal);
    }

    public static void hazard(Player player, String hazard) {
        if (player instanceof ServerPlayer victim) observe(victim, "hazard." + hazard);
    }

    /** Only the mod's own items are worth a note. */
    public static void loot(ServerPlayer player, ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id.getNamespace().equals(BackroomsMod.MOD_ID)) observe(player, "loot." + id.getPath());
    }

    /**
     * Hints at a way the player has not taken yet, from a place they know. This is the hook for torn
     * schematics, terminals and anything else that should only ever hint. Returns the place it leads from.
     */
    public static @Nullable Feature rumour(ServerPlayer player) {
        JournalData journal = PlayerData.journal(player);
        List<Connections.Way> unknown = new ArrayList<>();
        for (Connections.Way way : Connections.ALL) {
            if (journal.nodes().contains(way.from().id) && !journal.knows(way.from().id, way.to().id)
                    && !journal.rumours().contains(JournalData.edge(way.from().id, way.to().id))) unknown.add(way);
        }
        if (unknown.isEmpty()) return null;
        Connections.Way way = unknown.get(player.getRandom().nextInt(unknown.size()));
        PlayerData.setJournal(player, journal.withRumour(way.from().id, way.to().id));
        ModTriggers.fire(player, "rumour");
        return way.from();
    }

    /** Hints at one particular place. Does nothing if the player has been there. */
    public static void rumour(ServerPlayer player, Feature from, Feature to) {
        JournalData journal = PlayerData.journal(player);
        if (journal.knows(from.id, to.id)) return;
        PlayerData.setJournal(player, journal.withRumour(from.id, to.id));
        ModTriggers.fire(player, "rumour");
    }

    /** Fills in everything. Gives no advancements, because nobody has done anything. */
    public static void complete(ServerPlayer player) {
        JournalData journal = PlayerData.journal(player).asReceived();
        for (Feature place : Feature.values()) {
            journal = journal.withNode(place.id);
            for (String note : Guide.of(place).notes) journal = journal.withNote(place.id, note);
        }
        for (Connections.Way way : Connections.ALL) journal = journal.withEdge(way.from().id, way.to().id);
        PlayerData.setJournal(player, journal);
    }

    public static boolean knows(ServerPlayer player, Feature place) {
        return PlayerData.journal(player).nodes().contains(place.id);
    }

    private Journal() {}
}
