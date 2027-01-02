package io.github.backrooms.level0.world;

import io.github.backrooms.level0.entity.BackroomsMonster;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.jspecify.annotations.Nullable;

/** What a radio picks up at some place. */
public final class Reception {
    private static final double PEOPLE = 260.0, WAYS = 90.0, CREATURES = 28.0;

    public enum Kind { SILENCE, VOICES, STATIC }

    /** From 0 to 1. */
    public record Signal(Kind kind, float strength) {}

    public static Signal at(ServerLevel level, ServerPlayer listener) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        BlockPos here = listener.blockPosition();
        double people = Double.MAX_VALUE, strange = Double.MAX_VALUE;
        if (generator instanceof SublevelChunkGenerator sub && sub.sublevel.hasLayout()) {
            for (Outpost outpost : Outpost.values()) {
                if (outpost.level == sub.sublevel) people = Math.min(people, distance(Landmarks.outpost(sub, outpost), here));
            }
        }
        if (Landmarks.sites(generator) instanceof Sites sites) strange = sites.nearestRare(here.getX(), here.getZ(), (int) WAYS) / WAYS;
        for (BackroomsMonster monster : level.getEntitiesOfClass(BackroomsMonster.class, listener.getBoundingBox().inflate(CREATURES))) {
            if (monster.isUnsettling()) strange = Math.min(strange, monster.distanceTo(listener) / CREATURES);
        }
        float voices = (float) Math.clamp(1.0 - people / PEOPLE, 0.0, 1.0), noise = (float) Math.clamp(1.1 - strange, 0.0, 1.0);
        if (voices <= 0.0F && noise <= 0.0F) return new Signal(Kind.SILENCE, 0.0F);
        return noise >= voices ? new Signal(Kind.STATIC, noise) : new Signal(Kind.VOICES, voices);
    }

    private static double distance(@Nullable BlockPos pos, BlockPos from) {
        return pos == null ? Double.MAX_VALUE : Math.hypot(pos.getX() - from.getX(), pos.getZ() - from.getZ());
    }

    private Reception() {}
}
