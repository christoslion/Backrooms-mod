package io.github.backrooms.level0.world;

import java.util.Set;
import java.util.function.BiConsumer;

import io.github.backrooms.level0.registry.ModGameRules;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jspecify.annotations.Nullable;

/** What the generators have in common: a fixed height, and access to the world's seed and game rules. */
public abstract class BackroomsChunkGenerator extends ChunkGenerator {
    public static final int FLOOR_Y = 32;
    protected static final int HEIGHT = 64;

    private volatile @Nullable ServerLevel level;
    private volatile Placement records = Placement.SEEDED;

    protected BackroomsChunkGenerator(RoomBiomeSource biomes) {
        super(biomes);
        biomes.setGenerator(this);
    }

    /** Called from ServerLevelMixin while the level is being created, before it has any chunks. */
    public final void bind(ServerLevel level) {
        this.records = WorldRecords.of(level.getServer());
        this.level = level;
    }

    private ServerLevel level() {
        ServerLevel bound = level;
        if (bound == null) throw new IllegalStateException("Generating chunks before the level exists");
        return bound;
    }

    protected final long seed() {
        return level().getSeed();
    }

    /** Read again for every chunk, so changing a rule affects every chunk that is still unexplored. */
    protected final Set<Feature> features() {
        return ModGameRules.enabled(level().getGameRules());
    }

    /** Where this world keeps its rare places. */
    protected final Placement placement() {
        return records;
    }

    /** What "/locate structure" asks. There are no vanilla structures down here. */
    @Override
    public @Nullable Pair<BlockPos, Holder<Structure>> findNearestMapStructure(ServerLevel level, HolderSet<Structure> wanted,
            BlockPos from, int radius, boolean unexploredOnly) {
        return Landmarks.nearest(this, wanted, from);
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        // Most of the Backrooms is devoid of life.
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
        return new NoiseColumn(0, 0);
    }

    @Override
    public int getGenDepth() {
        return HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public void addDebugScreenInfo(BiConsumer<String, String> addFact, RandomState randomState, BlockPos blockPos,
            SamplerContext samplerContext) {
    }
}
