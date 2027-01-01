package io.github.backrooms.level0.world;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import com.mojang.serialization.Codec;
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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.jspecify.annotations.Nullable;

/** Builds every dimension listed in {@link Sublevel}. {@link SublevelLayout} decides what goes where. */
public class SublevelChunkGenerator extends ChunkGenerator {
    /** The same floor height as Level 0. */
    public static final int FLOOR_Y = Level0ChunkGenerator.FLOOR_Y;
    /** Level 0.2 hides an unfinished storey under its floor. */
    public static final int BASEMENT_Y = FLOOR_Y - 7;
    private static final int HEIGHT = 64;
    private static final int STAND = FLOOR_Y + 1;

    /** Marks the creature that dissolves in Level 0.5's water. */
    public static final String DROWNED_TAG = "backrooms_level0.the_drowned";

    private static final Codec<Sublevel> SUBLEVEL_CODEC = Codec.STRING.xmap(Sublevel::byId, sublevel -> sublevel.id);

    public static final MapCodec<SublevelChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    SUBLEVEL_CODEC.fieldOf("sublevel").forGetter(generator -> generator.sublevel),
                    RegistryOps.retrieveGetter(Registries.BIOME))
                    .apply(instance, instance.stable(SublevelChunkGenerator::new)));

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState();

    public final Sublevel sublevel;

    public SublevelChunkGenerator(Sublevel sublevel, HolderGetter<Biome> biomes) {
        super(createBiomes(sublevel, biomes));
        this.sublevel = sublevel;
    }

    private static RoomBiomeSource createBiomes(Sublevel sublevel, HolderGetter<Biome> biomes) {
        return switch (sublevel) {
            case ZENITH -> new RoomBiomeSource(biomes, (seed, x, z) -> new SublevelLayout(Sublevel.ZENITH, seed)
                    .climate(Math.floorDiv(x, Level0Layout.CELL), Math.floorDiv(z, Level0Layout.CELL)).ordinal(),
                    "zenith_station", "zenith_station_scorched", "zenith_station_frozen");
            case REMODELED -> new RoomBiomeSource(biomes, (seed, x, z) -> 0, "remodeled_mess");
            case ICY -> new RoomBiomeSource(biomes, (seed, x, z) -> 0, "the_icy_rooms");
            case INFIRMARY -> new RoomBiomeSource(biomes, (seed, x, z) -> 0, "aquaclaustrophobic_infirmary");
            case REMINISCENCE -> new RoomBiomeSource(biomes, (seed, x, z) -> 0, "the_reminiscence_district");
            case RED_ROOMS -> new RoomBiomeSource(biomes, (seed, x, z) -> 0, "the_red_rooms");
        };
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Called once per world, before any chunk is generated. */
    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structureSets, RandomState randomState,
            long levelSeed) {
        ((RoomBiomeSource) biomeSource).setSeed(levelSeed);
        return super.createState(structureSets, randomState, levelSeed);
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState,
            StructureManager structureManager, @Nullable WorldGenRegion carverBiomeRegion,
            Set<Holder<Biome>> possibleBiomes) {
        SublevelLayout layout = new SublevelLayout(sublevel, ((RandomStateAccessor) (Object) randomState).backrooms$getSeed());
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                BlockState[] column = column(layout, x, z);
                for (int y = 0; y < HEIGHT; y++) {
                    // Block entities have to wait for applyBiomeDecoration.
                    if (!column[y].isAir() && !column[y].hasBlockEntity()) {
                        chunk.setBlockState(pos.set(x, y, z), column[y], Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        super.applyBiomeDecoration(level, chunk, structureManager);
        if (sublevel == Sublevel.RED_ROOMS) return;
        SublevelLayout layout = new SublevelLayout(sublevel, level.getSeed());
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                BlockState[] column = column(layout, x, z);
                for (int y = STAND; y <= STAND + 1; y++) {
                    if (!column[y].hasBlockEntity()) continue;
                    BlockPos pos = new BlockPos(x, y, z);
                    if (column[y].is(Blocks.BARREL)) {
                        Loot.place(level, pos, column[y], sublevel.id);
                    } else {
                        level.setBlock(pos, column[y], Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    private BlockState[] column(SublevelLayout layout, int x, int z) {
        BlockState[] column = new BlockState[HEIGHT];
        Arrays.fill(column, AIR);
        switch (sublevel) {
            case ZENITH -> zenith(layout, column, x, z);
            case REMODELED -> remodeled(layout, column, x, z);
            case ICY -> icy(layout, column, x, z);
            case INFIRMARY -> infirmary(layout, column, x, z);
            case REMINISCENCE -> reminiscence(layout, column, x, z);
            case RED_ROOMS -> redRooms(column, x, z);
        }
        return column;
    }

    // ------------------------------------------------------------------ one method per sublevel

    private static void zenith(SublevelLayout layout, BlockState[] column, int x, int z) {
        int cx = Math.floorDiv(x, Level0Layout.CELL), cz = Math.floorDiv(z, Level0Layout.CELL);
        SublevelLayout.Room room = layout.room(cx, cz);
        // Halls open up into the station's hollow core.
        int ceiling = room == SublevelLayout.Room.HALL ? 56 : FLOOR_Y + 6;
        box(column, state(ModBlocks.STATION_FLOOR), ceiling, state(ModBlocks.STATION_PANEL));
        if (layout.isLight(x, z)) column[ceiling] = state(ModBlocks.STATION_LIGHT);
        else if (layout.isVent(x, z)) column[ceiling] = state(ModBlocks.VENT_GRATE);

        // Where a hall meets ordinary rooms, its glass wall continues up past their ceiling.
        if (isHallRim(layout, x, z)) {
            for (int y = FLOOR_Y + 6; y < 56; y++) {
                column[y] = state(y % 6 == 2 ? ModBlocks.STATION_PANEL : Blocks.TINTED_GLASS);
            }
            column[56] = state(ModBlocks.STATION_PANEL);
            column[57] = BEDROCK;
            ceiling = FLOOR_Y + 6;
        }

        SublevelLayout.Tile tile = layout.tile(x, z);
        BlockState wall = state(ModBlocks.STATION_PANEL);
        switch (tile) {
            case WINDOW -> {
                fill(column, STAND, ceiling, wall);
                fill(column, STAND + 1, STAND + 3, state(Blocks.GLASS));
            }
            case BROKEN_WALL -> {
                fill(column, STAND, ceiling, wall);
                column[STAND + 1 + layout.hash(x, z, 20) % 2] = state(ModBlocks.EXPOSED_WIRING);
            }
            case RUBBLE -> column[STAND] = state(layout.hash(x, z, 20) % 2 == 0 ? ModBlocks.EXPOSED_WIRING : ModBlocks.STATION_PANEL);
            case CROP -> {
                column[FLOOR_Y] = Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7);
                Block crop = switch (layout.hash(cx, cz, 21) % 3) {
                    case 0 -> Blocks.WHEAT;
                    case 1 -> Blocks.CARROTS;
                    default -> Blocks.POTATOES;
                };
                column[STAND] = crop.defaultBlockState().setValue(BlockStateProperties.AGE_7, 3 + layout.hash(x, z, 22) % 5);
            }
            case WATER -> column[FLOOR_Y] = state(Blocks.WATER);
            default -> furnish(layout, column, tile, x, z, ceiling, wall, state(Blocks.SMOOTH_QUARTZ));
        }
    }

    /** Whether a column on a cell border touches both a hall and something that is not a hall. */
    private static boolean isHallRim(SublevelLayout layout, int x, int z) {
        boolean hall = false, other = false;
        for (int px = x - 1; px <= x; px++) {
            for (int pz = z - 1; pz <= z; pz++) {
                if (layout.isHall(Math.floorDiv(px, Level0Layout.CELL), Math.floorDiv(pz, Level0Layout.CELL))) hall = true;
                else other = true;
            }
        }
        return hall && other;
    }

    private static void remodeled(SublevelLayout layout, BlockState[] column, int x, int z) {
        int ceiling = FLOOR_Y + 5;
        box(column, state(ModBlocks.DRY_RED_CARPET), ceiling, state(ModBlocks.DROP_CEILING_TILE));
        if (layout.isLight(x, z)) column[ceiling] = state(ModBlocks.FLUORESCENT_LIGHT);

        // Underneath, somebody never finished building a house.
        column[FLOOR_Y - 1] = AIR;
        column[BASEMENT_Y - 1] = BEDROCK;
        column[BASEMENT_Y] = state(Blocks.SPRUCE_PLANKS);
        boolean beamX = Math.floorMod(x, Level0Layout.CELL) == 0, beamZ = Math.floorMod(z, Level0Layout.CELL) == 0;
        if (beamX && beamZ) {
            fill(column, BASEMENT_Y + 1, FLOOR_Y, state(Blocks.STRIPPED_SPRUCE_LOG));
        } else if (beamX || beamZ) {
            column[FLOOR_Y - 1] = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()
                    .setValue(BlockStateProperties.AXIS, beamX ? Direction.Axis.Z : Direction.Axis.X);
        } else if (Math.floorMod(x, Level0Layout.CELL) == 4 && Math.floorMod(z, Level0Layout.CELL) == 4) {
            column[BASEMENT_Y + 1] = Blocks.LANTERN.defaultBlockState();
        }

        SublevelLayout.Tile tile = layout.tile(x, z);
        switch (tile) {
            case LADDER -> fill(column, BASEMENT_Y + 1, FLOOR_Y + 1, Blocks.LADDER.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
            case LADDER_POST -> {
                fill(column, BASEMENT_Y + 1, FLOOR_Y + 1, state(Blocks.STRIPPED_SPRUCE_LOG));
                column[STAND] = state(Blocks.OAK_FENCE);
            }
            case BROKEN_WALL -> {
                column[STAND] = state(ModBlocks.PAINTED_WALL);
                fill(column, STAND + 1, ceiling, state(Blocks.OAK_PLANKS));
            }
            case LUMBER -> fill(column, STAND, STAND + 1 + layout.hash(x, z, 20) % 2, state(Blocks.OAK_PLANKS));
            default -> furnish(layout, column, tile, x, z, ceiling, state(ModBlocks.PAINTED_WALL), state(Blocks.SMOOTH_QUARTZ));
        }
    }

    private static void icy(SublevelLayout layout, BlockState[] column, int x, int z) {
        int ceiling = FLOOR_Y + 5;
        box(column, state(ModBlocks.FROSTED_CARPET), ceiling, state(ModBlocks.DROP_CEILING_TILE));
        if (layout.isLight(x, z)) column[ceiling] = state(ModBlocks.FLUORESCENT_LIGHT);
        else if (layout.isVent(x, z)) column[ceiling] = state(ModBlocks.RUSTY_VENT);

        SublevelLayout.Tile tile = layout.tile(x, z);
        switch (tile) {
            // Barely fits under the ceiling.
            case ICE -> fill(column, STAND, ceiling, state(layout.hash(x, z, 20) % 6 == 0 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE));
            case SNOW -> column[STAND] = Blocks.SNOW.defaultBlockState()
                    .setValue(BlockStateProperties.LAYERS, 1 + layout.hash(x, z, 20) % 4);
            default -> furnish(layout, column, tile, x, z, ceiling, state(ModBlocks.FROZEN_WALLPAPER), state(Blocks.PACKED_ICE));
        }
    }

    private static void infirmary(SublevelLayout layout, BlockState[] column, int x, int z) {
        int cx = Math.floorDiv(x, Level0Layout.CELL), cz = Math.floorDiv(z, Level0Layout.CELL);
        boolean hospital = layout.isHospital(cx, cz);
        int ceiling = FLOOR_Y + 5;
        box(column, state(Blocks.MUD_BRICKS), ceiling, state(ModBlocks.DROP_CEILING_TILE));
        if (layout.isLight(x, z)) column[ceiling] = state(hospital ? ModBlocks.FLICKERING_FLUORESCENT_LIGHT : ModBlocks.BLUE_FLUORESCENT_LIGHT);
        // Some of the hospital's ceiling tiles are out of place.
        else if (hospital && layout.hash(x, z, 23) % 12 == 0) column[ceiling] = AIR;

        SublevelLayout.Tile tile = layout.tile(x, z);
        BlockState wall = state(hospital ? ModBlocks.ROTTEN_WALL : ModBlocks.WATERLOGGED_WALLPAPER);
        switch (tile) {
            case BROKEN_WALL -> {
                fill(column, STAND, ceiling, wall);
                column[STAND + 1] = AIR;
            }
            case RUBBLE -> column[STAND] = state(layout.hash(x, z, 20) % 2 == 0 ? ModBlocks.ROTTEN_WALL : ModBlocks.DROP_CEILING_TILE);
            case STAIRS_DOWN -> {
                threshold(column, ThresholdBlock.Target.OUTSIDE, state(Blocks.IRON_BARS));
                column[FLOOR_Y] = state(Blocks.IRON_BLOCK);
            }
            default -> furnish(layout, column, tile, x, z, ceiling, wall, wall);
        }
        // A flooded slab holds water only as deep as a player's knees.
        if (!hospital && column[STAND].isAir()) {
            column[STAND] = Blocks.MUD_BRICK_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        }
    }

    private static void reminiscence(SublevelLayout layout, BlockState[] column, int x, int z) {
        int cx = Math.floorDiv(x, Level0Layout.CELL), cz = Math.floorDiv(z, Level0Layout.CELL);
        int ceiling = FLOOR_Y + 5;
        Block floor, wall, top, light;
        switch (layout.era(cx, cz)) {
            case FADED -> {
                floor = ModBlocks.FADED_CARPET;
                wall = ModBlocks.FADED_WALLPAPER;
                top = ModBlocks.DROP_CEILING_TILE;
                light = ModBlocks.FLICKERING_FLUORESCENT_LIGHT;
            }
            case CLASSIC -> {
                floor = ModBlocks.DAMP_CARPET;
                wall = ModBlocks.YELLOW_WALLPAPER;
                top = ModBlocks.DROP_CEILING_TILE;
                light = ModBlocks.FLUORESCENT_LIGHT;
            }
            case CONCRETE -> {
                floor = Blocks.CONCRETE.gray();
                wall = Blocks.CONCRETE.lightGray();
                top = Blocks.CONCRETE.gray();
                light = ModBlocks.FLUORESCENT_LIGHT;
            }
            default -> {
                floor = Blocks.QUARTZ_BRICKS;
                wall = Blocks.SMOOTH_QUARTZ;
                top = ModBlocks.DROP_CEILING_TILE;
                light = ModBlocks.FLUORESCENT_LIGHT;
            }
        }
        // The one fixed point: a dark square that marks where you came in.
        int lx = Math.floorMod(x, Level0Layout.CELL), lz = Math.floorMod(z, Level0Layout.CELL);
        if (layout.room(cx, cz) == SublevelLayout.Room.HOME && lx >= 3 && lx <= 5 && lz >= 3 && lz <= 5) {
            floor = Blocks.CONCRETE.black();
        }
        box(column, state(floor), ceiling, state(top));
        if (layout.isLight(x, z)) column[ceiling] = state(light);
        else if (layout.isVent(x, z)) column[ceiling] = state(ModBlocks.VENT_GRATE);
        furnish(layout, column, layout.tile(x, z), x, z, ceiling, state(wall), state(wall));
    }

    private static void redRooms(BlockState[] column, int x, int z) {
        int ceiling = FLOOR_Y + 5;
        int depth = RedRoomsLayout.depth(x, z);
        if (depth == 3) {
            fill(column, FLOOR_Y - 1, ceiling + 2, BEDROCK);
            return;
        }
        box(column, state(ModBlocks.STICKY_RED_CARPET), ceiling, state(ModBlocks.CRIMSON_WALLPAPER));
        int r = RedRoomsLayout.hash(x, z, 1) % 100;
        if (depth == 2) {
            // The wooden foundation behind the drywall.
            fill(column, STAND, ceiling, state(Blocks.STRIPPED_OAK_LOG));
        } else if (depth == 1) {
            fill(column, STAND, ceiling, state(ModBlocks.CRIMSON_WALLPAPER));
            if (RedRoomsLayout.isTally(x, z)) {
                column[STAND + 1] = state(ModBlocks.TALLIED_CRIMSON_WALLPAPER);
            } else if (r < 8 && Math.floorMod(z, RedRoomsLayout.LANE) != RedRoomsLayout.LANE - 1) {
                column[STAND + 1] = AIR;
            }
        } else {
            if (RedRoomsLayout.isLight(x, z)) column[ceiling] = state(ModBlocks.DARKROOM_LIGHT);
            else if (r < 3) column[STAND] = state(Blocks.RED_MUSHROOM);
            else if (r < 5) column[STAND] = state(Blocks.BROWN_MUSHROOM);
        }
    }

    // ------------------------------------------------------------------ shared pieces

    private static BlockState state(Block block) {
        return block.defaultBlockState();
    }

    /** Fills y = from (inclusive) to y = to (exclusive). */
    private static void fill(BlockState[] column, int from, int to, BlockState state) {
        Arrays.fill(column, from, to, state);
    }

    private static void box(BlockState[] column, BlockState floor, int ceilingY, BlockState ceiling) {
        column[FLOOR_Y - 1] = BEDROCK;
        column[FLOOR_Y] = floor;
        column[ceilingY] = ceiling;
        column[ceilingY + 1] = BEDROCK;
    }

    private static void threshold(BlockState[] column, ThresholdBlock.Target target, BlockState frame) {
        BlockState threshold = ModBlocks.THRESHOLD.defaultBlockState().setValue(ThresholdBlock.TARGET, target);
        column[STAND] = threshold;
        column[STAND + 1] = threshold;
        column[STAND + 2] = frame;
        column[STAND + 3] = frame;
    }

    private static BlockState door(Direction facing, DoubleBlockHalf half) {
        return Blocks.IRON_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, half);
    }

    private static BlockState bed(SublevelLayout layout, Direction facing, BedPart part) {
        return (layout.sublevel == Sublevel.INFIRMARY ? Blocks.BED.white() : Blocks.BED.lightBlue()).defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, facing).setValue(BlockStateProperties.BED_PART, part);
    }

    /** Everything that looks the same wherever it turns up. Return doorways are framed like Level 0. */
    private static void furnish(SublevelLayout layout, BlockState[] column, SublevelLayout.Tile tile, int x, int z,
            int ceiling, BlockState wall, BlockState counter) {
        switch (tile) {
            case WALL, WINDOW, BROKEN_WALL -> fill(column, STAND, ceiling, wall);
            case FRAME -> fill(column, STAND, FLOOR_Y + 5, state(ModBlocks.YELLOW_WALLPAPER));
            case THRESHOLD -> threshold(column, ThresholdBlock.Target.LEVEL_0, state(ModBlocks.YELLOW_WALLPAPER));
            case DOOR_NORTH_SOUTH, DOOR_EAST_WEST -> {
                Direction facing = tile == SublevelLayout.Tile.DOOR_NORTH_SOUTH ? Direction.NORTH : Direction.EAST;
                column[STAND] = door(facing, DoubleBlockHalf.LOWER);
                column[STAND + 1] = door(facing, DoubleBlockHalf.UPPER);
                fill(column, STAND + 2, ceiling, wall);
            }
            case PLATE -> column[STAND] = state(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
            case BARREL -> column[STAND] = Blocks.BARREL.defaultBlockState()
                    .setValue(BlockStateProperties.FACING, Direction.UP);
            case BED_FOOT_WEST -> column[STAND] = bed(layout, Direction.WEST, BedPart.FOOT);
            case BED_HEAD_WEST -> column[STAND] = bed(layout, Direction.WEST, BedPart.HEAD);
            case BED_FOOT_EAST -> column[STAND] = bed(layout, Direction.EAST, BedPart.FOOT);
            case BED_HEAD_EAST -> column[STAND] = bed(layout, Direction.EAST, BedPart.HEAD);
            case COUNTER, RUBBLE -> column[STAND] = counter;
            case STOVE -> column[STAND] = Blocks.SMOKER.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
            case SINK -> column[STAND] = Blocks.WATER_CAULDRON.defaultBlockState()
                    .setValue(BlockStateProperties.LEVEL_CAULDRON, 3);
            case TOILET -> column[STAND] = Blocks.QUARTZ_STAIRS.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
            case BARS -> {
                column[STAND] = state(Blocks.IRON_BARS);
                column[STAND + 1] = state(Blocks.IRON_BARS);
            }
            case HAY -> column[STAND] = state(Blocks.CARPET.blue());
            case COBWEB -> column[ceiling - 1] = state(Blocks.COBWEB);
            default -> { }
        }
    }

    // ------------------------------------------------------------------ inhabitants

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        if (sublevel != Sublevel.ZENITH && sublevel != Sublevel.INFIRMARY) return;
        SublevelLayout layout = new SublevelLayout(sublevel, region.getSeed());
        // The centre of the chunk's first cell, which is always free of furniture.
        int x = region.getCenter().getMinBlockX() + 4, z = region.getCenter().getMinBlockZ() + 4;
        int cx = Math.floorDiv(x, Level0Layout.CELL), cz = Math.floorDiv(z, Level0Layout.CELL);
        if (layout.room(cx, cz) == SublevelLayout.Room.EXIT) return;
        int roll = layout.hash(cx, cz, 30) % 100;

        if (sublevel == Sublevel.ZENITH && roll < 10) {
            // The last automatons that still work.
            spawn(region, EntityTypes.COPPER_GOLEM, x, z);
        } else if (sublevel == Sublevel.INFIRMARY && layout.isHospital(cx, cz) && roll < 20) {
            Mob drowned = spawn(region, EntityTypes.DROWNED, x, z);
            if (drowned == null) return;
            drowned.setCustomName(Component.translatable("entity.backrooms_level0.the_drowned"));
            // Slow, but it does not lose track of anyone.
            drowned.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.16);
            drowned.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(64.0);
        }
    }

    private static @Nullable Mob spawn(WorldGenRegion region, EntityType<? extends Mob> type, int x, int z) {
        Mob mob = type.create(region.getLevel(), EntitySpawnReason.CHUNK_GENERATION);
        if (mob == null) return null;
        mob.snapTo(x + 0.5, STAND, z + 0.5, region.getRandom().nextFloat() * 360.0F, 0.0F);
        mob.setPersistenceRequired();
        if (type == EntityTypes.DROWNED) mob.addTag(DROWNED_TAG);
        region.addFreshEntity(mob);
        return mob;
    }

    // ------------------------------------------------------------------ boilerplate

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
