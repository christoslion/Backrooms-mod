package io.github.backrooms.level0.world;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModGameRules;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What the stranger items do when used. Each method returns whether anything happened. */
public final class Objects {
    private static final double SILENCE_RADIUS = 16.0;
    private static final double LIGHTNING_RANGE = 32.0;
    /** How many cells away Ariadne's String can feel an exit. */
    private static final int STRING_REACH = 64;
    private static final String[] COMPASS = {"south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"};

    /** Object 17: swallows every sound you make, so whatever is hunting you loses you. */
    public static boolean liquidSilence(ServerLevel level, ServerPlayer player) {
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(SILENCE_RADIUS))) {
            mob.setTarget(null);
            mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * 15, 1));
            mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20 * 15, 2));
        }
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 15));
        level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY(0.5), player.getZ(), 60, 1.5, 0.6, 1.5, 0.05);
        level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1.0F, 0.5F);
        return true;
    }

    /** Object 15: a thrown shard bursts into flames. */
    public static boolean firesalt(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        SmallFireball shard = new SmallFireball(level, player, look);
        shard.snapTo(player.getX() + look.x * 0.6, player.getEyeY() - 0.1 + look.y * 0.6, player.getZ() + look.z * 0.6);
        level.addFreshEntity(shard);
        level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.7F, 1.4F);
        return true;
    }

    /** Object 42: uncorked at whatever you are looking at. */
    public static boolean lightning(ServerLevel level, ServerPlayer player) {
        if (!(player.pick(LIGHTNING_RANGE, 1.0F, false) instanceof BlockHitResult hit) || hit.getType() == HitResult.Type.MISS) return false;
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return false;
        bolt.snapTo(Vec3.atBottomCenterOf(hit.getBlockPos().relative(hit.getDirection())));
        bolt.setCause(player);
        level.addFreshEntity(bolt);
        return true;
    }

    /** Object 45: pulls gently towards the nearest way out. */
    public static boolean ariadnesString(ServerLevel level, ServerPlayer player) {
        BlockPos exit = nearestExit(level, player);
        if (exit == null) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.string.limp"));
            return false;
        }
        Vec3 towards = new Vec3(exit.getX() + 0.5 - player.getX(), 0.0, exit.getZ() + 0.5 - player.getZ());
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.string.pulls", Math.round(towards.length()), direction(towards)));
        Vec3 step = towards.normalize();
        for (int i = 2; i <= 12; i++) {
            level.sendParticles(ParticleTypes.END_ROD, player.getX() + step.x * i * 0.5, player.getY() + 1.0,
                    player.getZ() + step.z * i * 0.5, 1, 0.0, 0.0, 0.0, 0.0);
        }
        return true;
    }

    private static @Nullable BlockPos nearestExit(ServerLevel level, ServerPlayer player) {
        int cx = Math.floorDiv(player.getBlockX(), Level0Layout.CELL), cz = Math.floorDiv(player.getBlockZ(), Level0Layout.CELL);
        // Forwards, if there is a forwards.
        ChunkGenerator levels = level.getChunkSource().getGenerator();
        BlockPos next = levels instanceof SublevelChunkGenerator sub && sub.sublevel.hasRealm() ? sub.realm().onward(player.getBlockX(), player.getBlockZ())
                : Landmarks.find(levels, "next_exit", player.blockPosition());
        boolean looping = levels instanceof Level0ChunkGenerator && NoclipHandler.layout(level).zone(cx, cz).type() == Level0Layout.ZoneType.RED;
        if (next != null && !looping) return next;
        int[] cell;
        if (level.getChunkSource().getGenerator() instanceof Level0ChunkGenerator) {
            Level0Layout layout = NoclipHandler.layout(level);
            // Nothing can be felt from inside the loop.
            if (layout.zone(cx, cz).type() == Level0Layout.ZoneType.RED) return null;
            cell = Level0Layout.nearestCell(cx, cz, STRING_REACH, (x, z) -> {
                Level0Layout.Room room = layout.room(x, z);
                return room == Level0Layout.Room.PITFALL || room.leadsTo != null;
            });
        } else if (level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator && generator.sublevel != Sublevel.HUB) {
            return generator.arrival(player.getBlockX(), player.getBlockZ());
        } else {
            return null;
        }
        return cell == null ? null : new BlockPos(cell[0] * Level0Layout.CELL + 4, Level0ChunkGenerator.FLOOR_Y + 1, cell[1] * Level0Layout.CELL + 4);
    }

    /** Creative only: every place, every way and everything there is to know about them. */
    public static boolean completeJournal(ServerLevel level, ServerPlayer player) {
        if (!player.isCreative()) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.journal.creative"));
            return false;
        }
        // Crouch to test TH3 SH4DY GR3Y: the first time it takes you there, after that it turns the clock.
        if (player.isShiftKeyDown()) {
            if (ShadyGrey.isIn(level)) ShadyGrey.skip(player);
            else NoclipHandler.transfer(level, player, Sublevel.GREY_JUNGLE);
            return true;
        }
        Journal.complete(player);
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.journal.complete"));
        return true;
    }

    /** Somebody has written down what happened to them, up to a point. It helps to know that, and sometimes more. */
    public static boolean readPamphlet(ServerLevel level, ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("message.backrooms_level0.pamphlet." + player.getRandom().nextInt(6)).withStyle(net.minecraft.ChatFormatting.RED, net.minecraft.ChatFormatting.ITALIC));
        io.github.backrooms.level0.player.Sanity.change(player, 6.0F);
        player.giveExperiencePoints(8);
        if (player.getRandom().nextInt(3) == 0) Journal.rumour(player);
        return true;
    }

    /** Hints at a way the reader has not taken. Useless, and not used up, for somebody who knows them all. */
    public static boolean readSchematic(ServerLevel level, ServerPlayer player) {
        if (level.getRandom().nextBoolean() && readOutpost(level, player)) return true;
        Feature from = Journal.rumour(player);
        // Nothing left to find out about doors. Perhaps there is about people.
        if (from == null && readOutpost(level, player)) return true;
        player.sendOverlayMessage(from == null ? Component.translatable("message.backrooms_level0.rumour.none")
                : Component.translatable("message.backrooms_level0.rumour.schematic", Component.translatable("journal.backrooms_level0." + from.id)));
        return from != null;
    }

    /** Some schematics have an outpost circled: one of this level that the reader has not been to. */
    private static boolean readOutpost(ServerLevel level, ServerPlayer player) {
        if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return false;
        for (Outpost outpost : Outpost.values()) {
            if (outpost.level != generator.sublevel || Journal.knows(player, outpost.feature)) continue;
            BlockPos pos = Landmarks.outpost(generator, outpost);
            if (pos == null) continue;
            Vec3 towards = new Vec3(pos.getX() + 0.5 - player.getX(), 0.0, pos.getZ() + 0.5 - player.getZ());
            // To the nearest fifty blocks. It is only a drawing.
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.rumour.outpost",
                    Component.translatable("journal.backrooms_level0." + outpost.feature.id), Math.max(50, Math.round(towards.length() / 50.0) * 50), direction(towards)));
            Journal.rumour(player, outpost.level.feature, outpost.feature);
            return true;
        }
        return false;
    }

    private static Component direction(Vec3 towards) {
        int direction = Math.floorMod(Math.round((float) Math.toDegrees(Math.atan2(-towards.x, towards.z)) / 45.0F), 8);
        return Component.translatable("message.backrooms_level0.direction." + COMPASS[direction]);
    }

    /** The tape plays for everybody nearby. Only the listener can make out the words. */
    public static boolean playCassette(ServerLevel level, ServerPlayer player, String tape) {
        level.playSound(null, player.blockPosition(), ModSounds.ITEM_CASSETTE, SoundSource.RECORDS, 1.0F, 1.0F);
        player.sendSystemMessage(Component.translatable("item.backrooms_level0." + tape + ".words").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        ModTriggers.fire(player, tape);
        return true;
    }

    private Objects() {}
}
