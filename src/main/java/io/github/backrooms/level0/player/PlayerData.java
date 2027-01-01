package io.github.backrooms.level0.player;

import com.mojang.serialization.Codec;
import io.github.backrooms.level0.BackroomsMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;

/**
 * What the mod remembers about a player. Uses Fabric's data attachments: saved with the player, and
 * sent to that player alone whenever a value is set. There are no packets of our own.
 */
public final class PlayerData {
    public static final float FULL_SANITY = 100.0F;
    /** A journal can outgrow the default limit of a single packet long before this. */
    private static final int MAX_JOURNAL_BYTES = 1 << 20;

    /** 0 to 100. Starts over after death. */
    private static final AttachmentType<Float> SANITY = AttachmentRegistry.create(BackroomsMod.id("sanity"), builder -> builder
            .persistent(Codec.FLOAT).syncWith(ByteBufCodecs.FLOAT, AttachmentSyncPredicate.targetOnly()));
    private static final AttachmentType<JournalData> JOURNAL = AttachmentRegistry.create(BackroomsMod.id("journal"), builder -> builder
            .persistent(JournalData.CODEC).copyOnDeath()
            .syncWith(JournalData.STREAM_CODEC, AttachmentSyncPredicate.targetOnly(), MAX_JOURNAL_BYTES));
    /** Whether compasses and coordinates are useless right now. Worked out again every second, so not saved. */
    private static final AttachmentType<Boolean> LOST = AttachmentRegistry.create(BackroomsMod.id("lost"), builder -> builder
            .syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly()));

    /** Whether something is close enough for the level itself to go quiet. Not saved either. */
    private static final AttachmentType<Boolean> HUSHED = AttachmentRegistry.create(BackroomsMod.id("hushed"), builder -> builder
            .syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly()));

    private static AttachmentTarget of(Player player) {
        return (AttachmentTarget) player;
    }

    public static float sanity(Player player) {
        return of(player).getAttachedOrElse(SANITY, FULL_SANITY);
    }

    static void setSanity(Player player, float value) {
        float clamped = Math.clamp(value, 0.0F, FULL_SANITY);
        // Rounded, so that tiny changes do not cause a packet each.
        float rounded = Math.round(clamped * 10.0F) / 10.0F;
        if (rounded != sanity(player)) of(player).setAttached(SANITY, rounded);
    }

    public static JournalData journal(Player player) {
        return of(player).getAttachedOrElse(JOURNAL, JournalData.EMPTY);
    }

    static void setJournal(Player player, JournalData journal) {
        of(player).setAttached(JOURNAL, journal);
    }

    public static boolean isLost(Player player) {
        return of(player).getAttachedOrElse(LOST, false);
    }

    static void setLost(Player player, boolean lost) {
        if (lost != isLost(player)) of(player).setAttached(LOST, lost);
    }

    public static boolean isHushed(Player player) {
        return of(player).getAttachedOrElse(HUSHED, false);
    }

    static void setHushed(Player player, boolean hushed) {
        if (hushed != isHushed(player)) of(player).setAttached(HUSHED, hushed);
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private PlayerData() {}
}
