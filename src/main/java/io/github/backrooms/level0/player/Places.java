package io.github.backrooms.level0.player;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.registry.ModGameRules;
import io.github.backrooms.level0.world.BackroomsChunkGenerator;
import io.github.backrooms.level0.world.Feature;
import io.github.backrooms.level0.world.Level0Layout;
import io.github.backrooms.level0.world.LevelLayout;
import io.github.backrooms.level0.world.Sublevel;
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
            Level0Layout layout = new Level0Layout(level.getSeed(), ModGameRules.enabled(level.getGameRules()));
            return layout.place(Math.floorDiv(pos.getX(), Level0Layout.CELL), Math.floorDiv(pos.getZ(), Level0Layout.CELL));
        }
        if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return null;
        Sublevel sublevel = generator.sublevel;
        if (sublevel != Sublevel.LEVEL_1 && sublevel != Sublevel.LEVEL_2) return sublevel.feature;
        return new LevelLayout(sublevel, level.getSeed(), ModGameRules.enabled(level.getGameRules())).place(pos.getX(), pos.getZ());
    }

    private Places() {}
}
