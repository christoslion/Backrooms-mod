package io.github.backrooms.level0.world;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.mixin.RandomStateAccessor;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.jspecify.annotations.Nullable;

/** One storey: bedrock, damp carpet at y=32, four blocks of air, drop ceiling at y=37, bedrock. */
public class Level0ChunkGenerator extends ChunkGenerator {
    public static final int FLOOR_Y = 32;
    public static final int CEILING_Y = 37;
    private static final int HEIGHT = 64;

    public static final MapCodec<Level0ChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(RegistryOps.retrieveGetter(Registries.BIOME))
                    .apply(instance, instance.stable(Level0ChunkGenerator::new)));

    public Level0ChunkGenerator(HolderGetter<Biome> biomes) {
        super(new RoomBiomeSource(biomes, Level0ChunkGenerator::pickBiome, "the_lobby", "manila_room", "red_threshold"));
    }

    private static int pickBiome(long seed, int x, int z) {
        return switch (new Level0Layout(seed).room(Math.floorDiv(x, Level0Layout.CELL), Math.floorDiv(z, Level0Layout.CELL))) {
            case MANILA -> 1;
            case RED -> 2;
            default -> 0;
        };
    }

    /** Called once per world, before any chunk is generated. */
    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structureSets, RandomState randomState,
            long levelSeed) {
        ((RoomBiomeSource) biomeSource).setSeed(levelSeed);
        return super.createState(structureSets, randomState, levelSeed);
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

        Sublevel leadsTo = room.leadsTo;
        if (room == Level0Layout.Room.MANILA) {
            fillManila(column, layout.manilaTile(x, z));
        } else if (room == Level0Layout.Room.RED) {
            column[FLOOR_Y] = ModBlocks.STICKY_RED_CARPET.defaultBlockState();
        } else if (leadsTo != null) {
            column[FLOOR_Y] = floorHint(leadsTo).defaultBlockState();
        }

        // The Manila Room only replaces what is inside its chunk, not the Level 0 walls around it.
        boolean manilaShell = room == Level0Layout.Room.MANILA
                && Math.floorMod(x, Level0Layout.CELL * 2) != 0 && Math.floorMod(z, Level0Layout.CELL * 2) != 0;
        if (layout.isWall(x, z)) {
            BlockState wall = (manilaShell ? ModBlocks.MANILA_WALLPAPER
                    // The yellow is peeling, and something red is underneath.
                    : room == Level0Layout.Room.RED && layout.hash(x, z, 33) % 3 != 0 ? ModBlocks.CRIMSON_WALLPAPER
                    : leadsTo != null ? wallHint(leadsTo)
                    : ModBlocks.YELLOW_WALLPAPER).defaultBlockState();
            boolean plain = !manilaShell && leadsTo == null && room != Level0Layout.Room.RED;
            column[FLOOR_Y + 1] = plain ? ModBlocks.WALLPAPER_BASEBOARD.defaultBlockState() : wall;
            for (int y = FLOOR_Y + 2; y < CEILING_Y; y++) {
                column[y] = wall;
            }
        } else if (layout.isThreshold(x, z)) {
            BlockState threshold = ModBlocks.THRESHOLD.defaultBlockState()
                    .setValue(ThresholdBlock.TARGET, ThresholdBlock.Target.to(leadsTo));
            column[FLOOR_Y + 1] = threshold;
            column[FLOOR_Y + 2] = threshold;
            column[FLOOR_Y + 3] = wallHint(leadsTo).defaultBlockState();
            column[FLOOR_Y + 4] = wallHint(leadsTo).defaultBlockState();
        }

        Block ceiling = ModBlocks.DROP_CEILING_TILE;
        if (layout.isLight(x, z)) {
            ceiling = room == Level0Layout.Room.RED ? ModBlocks.DARKROOM_LIGHT
                    : leadsTo == Sublevel.INFIRMARY ? ModBlocks.BLUE_FLUORESCENT_LIGHT
                    : room != Level0Layout.Room.MANILA && layout.isFlickerZone(x, z) ? ModBlocks.FLICKERING_FLUORESCENT_LIGHT
                    : ModBlocks.FLUORESCENT_LIGHT;
        } else if (layout.isVent(x, z)) {
            ceiling = ModBlocks.VENT_GRATE;
        }
        column[CEILING_Y] = ceiling.defaultBlockState();
        column[CEILING_Y + 1] = Blocks.BEDROCK.defaultBlockState();
        return column;
    }

    /** Rooms with a doorway are already decorated like the place the doorway leads to. */
    private static Block wallHint(Sublevel sublevel) {
        return switch (sublevel) {
            case ZENITH -> ModBlocks.STATION_PANEL;
            case REMODELED -> ModBlocks.PAINTED_WALL;
            case ICY -> ModBlocks.FROZEN_WALLPAPER;
            case INFIRMARY -> ModBlocks.WATERLOGGED_WALLPAPER;
            case REMINISCENCE -> ModBlocks.FADED_WALLPAPER;
            case RED_ROOMS -> ModBlocks.CRIMSON_WALLPAPER;
        };
    }

    private static Block floorHint(Sublevel sublevel) {
        return switch (sublevel) {
            case ZENITH -> ModBlocks.STATION_FLOOR;
            case REMODELED -> ModBlocks.DRY_RED_CARPET;
            case ICY -> ModBlocks.FROSTED_CARPET;
            case INFIRMARY -> ModBlocks.DAMP_CARPET;
            case REMINISCENCE -> ModBlocks.FADED_CARPET;
            case RED_ROOMS -> ModBlocks.STICKY_RED_CARPET;
        };
    }

    private static void fillManila(BlockState[] column, Level0Layout.ManilaTile tile) {
        int y = FLOOR_Y + 1;
        if (tile != Level0Layout.ManilaTile.CORRIDOR) {
            column[FLOOR_Y] = Blocks.OAK_PLANKS.defaultBlockState();
        }
        switch (tile) {
            case DOOR_NORTH_SOUTH, DOOR_EAST_WEST -> {
                BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                        tile == Level0Layout.ManilaTile.DOOR_NORTH_SOUTH ? Direction.NORTH : Direction.EAST);
                column[y] = door;
                column[y + 1] = door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
                column[y + 2] = ModBlocks.MANILA_WALLPAPER.defaultBlockState();
                column[y + 3] = ModBlocks.MANILA_WALLPAPER.defaultBlockState();
            }
            case TABLE -> column[y] = Blocks.DARK_OAK_SLAB.defaultBlockState()
                    .setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP);
            case LAMP -> {
                column[y] = Blocks.DARK_OAK_PLANKS.defaultBlockState();
                column[y + 1] = Blocks.LANTERN.defaultBlockState();
            }
            case CHAIR_WEST -> column[y] = Blocks.OAK_STAIRS.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST);
            case CHAIR_EAST -> column[y] = Blocks.OAK_STAIRS.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
            default -> { }
        }
    }

    /** Stocks the cupboards under the Manila Room's table. */
    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        super.applyBiomeDecoration(level, chunk, structureManager);
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        Level0Layout layout = new Level0Layout(level.getSeed());
        if (!layout.isManila(Math.floorDiv(minX, Level0Layout.CELL), Math.floorDiv(minZ, Level0Layout.CELL))) return;

        BlockState cupboard = Blocks.BARREL.defaultBlockState();
        BlockPos notes = new BlockPos(minX + 7, FLOOR_Y + 1, minZ + 7);
        Loot.place(level, notes, cupboard.setValue(BlockStateProperties.FACING, Direction.UP), "manila_room_notes");
        Loot.place(level, notes.offset(1, 0, 1), cupboard.setValue(BlockStateProperties.FACING, Direction.UP), "manila_room");
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
        Level0Layout layout = new Level0Layout(((RandomStateAccessor) (Object) randomState).backrooms$getSeed());
        return new NoiseColumn(0, 0);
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
