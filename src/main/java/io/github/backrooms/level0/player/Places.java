package io.github.backrooms.level0.player;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.world.BackroomsChunkGenerator;
import io.github.backrooms.level0.world.Feature;
import io.github.backrooms.level0.world.Level0ChunkGenerator;
import io.github.backrooms.level0.world.Level0Layout;
import io.github.backrooms.level0.world.Outpost;
import io.github.backrooms.level0.world.SublevelChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/** Works out which place a position belongs to, including those that are only part of a dimension. */
public final class Places {
    public static boolean isBackrooms(ServerLevel level) {
        return level.getChunkSource().getGenerator() instanceof BackroomsChunkGenerator;
    }

    /** Null outside the Backrooms. */
    public static @Nullable Feature at(ServerLevel level, BlockPos pos) {
        if (level.dimension().equals(BackroomsMod.LEVEL_0)) {
            Level0Layout layout = ((Level0ChunkGenerator) level.getChunkSource().getGenerator()).layout();
            return layout.place(Math.floorDiv(pos.getX(), Level0Layout.CELL), Math.floorDiv(pos.getZ(), Level0Layout.CELL));
        }
        if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return null;
        if (generator.sublevel.hasRealm()) return generator.realm().placeAt(pos.getX(), pos.getY(), pos.getZ());
        return generator.sublevel.hasLayout() ? generator.layout().place(pos.getX(), pos.getY(), pos.getZ()) : generator.sublevel.feature;
    }

    /** The one place in each of four levels where other people live. */
    public static boolean isOutpost(@Nullable Feature place) {
        for (Outpost outpost : Outpost.values()) {
            if (outpost.feature == place) return true;
        }
        return false;
    }

    private Places() {}
}
