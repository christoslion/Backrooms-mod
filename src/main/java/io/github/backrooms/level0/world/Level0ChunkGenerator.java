package io.github.backrooms.level0.world;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.mixin.RandomStateAccessor;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import org.jspecify.annotations.Nullable;

/** One storey: bedrock, damp carpet at y=32, four blocks of air, drop ceiling at y=37, bedrock. */
public class Level0ChunkGenerator extends ChunkGenerator {
    public static final int FLOOR_Y = 32;
    public static final int CEILING_Y = 37;
    private static final int HEIGHT = 64;
    private static final ResourceKey<Biome> LOBBY = ResourceKey.create(Registries.BIOME, BackroomsMod.id("the_lobby"));

    public static final MapCodec<Level0ChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(RegistryOps.retrieveGetter(Registries.BIOME))
                    .apply(instance, instance.stable(Level0ChunkGenerator::new)));

    public Level0ChunkGenerator(HolderGetter<Biome> biomes) {
        super(new FixedBiomeSource(biomes.getOrThrow(LOBBY)));
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState,
            StructureManager structureManager, @Nullable WorldGenRegion carverBiomeRegion,
            Set<Holder<Biome>> possibleBiomes) {
        Level0Layout layout = new Level0Layout(((RandomStateAccessor) (Object) randomState).backrooms$getSeed());
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                BlockState[] column = column(layout, x, z);
                for (int y = 0; y < HEIGHT; y++) {
                    if (!column[y].isAir()) {
                        chunk.setBlockState(pos.set(x, y, z), column[y], Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    /** The whole column at (x, z), indexed by y. Shared by buildTerrain and getBaseColumn. */
    private static BlockState[] column(Level0Layout layout, int x, int z) {
        BlockState[] column = new BlockState[HEIGHT];
        java.util.Arrays.fill(column, Blocks.AIR.defaultBlockState());

        Level0Layout.Room room = layout.room(Math.floorDiv(x, Level0Layout.CELL), Math.floorDiv(z, Level0Layout.CELL));

        if (!layout.isPit(x, z)) {
            column[FLOOR_Y - 1] = Blocks.BEDROCK.defaultBlockState();
            column[FLOOR_Y] = ModBlocks.DAMP_CARPET.defaultBlockState();
        }

        if (layout.isWall(x, z)) {
            BlockState wall = switch (room) {
                case RED -> Blocks.RED_TERRACOTTA.defaultBlockState();
                case MANILA -> Blocks.SMOOTH_SANDSTONE.defaultBlockState();
                default -> ModBlocks.YELLOW_WALLPAPER.defaultBlockState();
            };
            column[FLOOR_Y + 1] = room == Level0Layout.Room.RED || room == Level0Layout.Room.MANILA
                    ? wall : ModBlocks.WALLPAPER_BASEBOARD.defaultBlockState();
            for (int y = FLOOR_Y + 2; y < CEILING_Y; y++) {
                column[y] = wall;
            }
        }

        Block ceiling = ModBlocks.DROP_CEILING_TILE;
        if (layout.isLight(x, z)) {
            ceiling = layout.isFlickerZone(x, z) ? ModBlocks.FLICKERING_FLUORESCENT_LIGHT : ModBlocks.FLUORESCENT_LIGHT;
        } else if (layout.isVent(x, z)) {
            ceiling = ModBlocks.VENT_GRATE;
        }
        column[CEILING_Y] = ceiling.defaultBlockState();
        column[CEILING_Y + 1] = Blocks.BEDROCK.defaultBlockState();
        return column;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
        Level0Layout layout = new Level0Layout(((RandomStateAccessor) (Object) randomState).backrooms$getSeed());
        return new NoiseColumn(0, column(layout, x, z));
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        // Level 0 is devoid of life.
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
