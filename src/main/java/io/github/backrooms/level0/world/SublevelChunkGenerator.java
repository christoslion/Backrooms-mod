package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.entity.Survivor;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.jspecify.annotations.Nullable;

/** Builds every dimension listed in {@link Sublevel}. {@link SublevelLayout} decides what goes where. */
public class SublevelChunkGenerator extends BackroomsChunkGenerator {
    private static final int CELL = Level0Layout.CELL;
    /** Room for Level 3.5's skyscrapers. */
    private static final int CITY_HEIGHT = 128;

    private static final Codec<Sublevel> SUBLEVEL_CODEC = Codec.STRING.xmap(Sublevel::byId, sublevel -> sublevel.id);

    public static final MapCodec<SublevelChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    SUBLEVEL_CODEC.fieldOf("sublevel").forGetter(generator -> generator.sublevel),
                    RegistryOps.retrieveGetter(Registries.BIOME))
                    .apply(instance, instance.stable(SublevelChunkGenerator::new)));

    public final Sublevel sublevel;

    public SublevelChunkGenerator(Sublevel sublevel, HolderGetter<Biome> biomes) {
        super(createBiomes(sublevel, biomes));
        this.sublevel = sublevel;
    }

    private static RoomBiomeSource createBiomes(Sublevel sublevel, HolderGetter<Biome> biomes) {
        if (sublevel.hasRealm()) {
            return new RoomBiomeSource(biomes, generator -> {
                Realm realm = ((SublevelChunkGenerator) generator).realm();
                return new RoomBiomeSource.Picker() {
                    @Override
                    public int pick(int cx, int cz) {
                        return pick(cx, FLOOR_Y, cz);
                    }

                    @Override
                    public int pick(int cx, int y, int cz) {
                        return realm.biomeAt(cx * CELL + 4, y, cz * CELL + 4);
                    }
                };
            }, Realms.biomes(sublevel));
        }
        return switch (sublevel) {
            case ZENITH -> new RoomBiomeSource(biomes, generator -> {
                SublevelLayout layout = new SublevelLayout(Sublevel.ZENITH, generator.seed());
                return (cx, cz) -> layout.climate(cx, cz).ordinal();
            }, "zenith_station", "zenith_station_scorched", "zenith_station_frozen");
            case INFIRMARY -> single(biomes, "aquaclaustrophobic_infirmary");
            case REMINISCENCE -> single(biomes, "the_reminiscence_district");
            case HUB -> single(biomes, "the_hub");
            case LEVEL_1 -> new RoomBiomeSource(biomes, generator -> {
                LevelLayout layout = ((SublevelChunkGenerator) generator).layout();
                return (cx, cz) -> layout.isGarden(layout.cell(cx * CELL + 4), layout.cell(cz * CELL + 4)) ? 1 : 0;
            }, "habitable_zone", "concrete_garden");
            case CORRIDOR -> new RoomBiomeSource(biomes, generator -> (cx, cz) -> cx * CELL < LevelLayout.HOLES_FROM ? 0
                    : cx * CELL < LevelLayout.SECTORS[3] ? 1 : 2, "corrupted_corridor", "corrupted_corridor_torn", "corrupted_corridor_unmade");
            case MALIGNANCE -> single(biomes, "malignance");
            case INVERTED -> single(biomes, "inverted");
            case LEVEL_2 -> new RoomBiomeSource(biomes, generator -> {
                LevelLayout layout = ((SublevelChunkGenerator) generator).layout();
                return (cx, cz) -> layout.isLocked(layout.cell(cx * CELL + 4), layout.cell(cz * CELL + 4)) ? 1 : 0;
            }, "abandoned_utility_halls", "locked");
            case LEVEL_3 -> single(biomes, "electrical_station");
            case ELECTROPOLIS -> single(biomes, "electropolis");
            case LEVEL_4 -> new RoomBiomeSource(biomes, generator -> {
                LevelLayout layout = ((SublevelChunkGenerator) generator).layout();
                return (cx, cz) -> layout.isAbyss(layout.cell(cx * CELL + 4), layout.cell(cz * CELL + 4)) ? 1 : 0;
            }, "abandoned_office", "abandoned_office_void");
            default -> throw new IllegalArgumentException("No biomes for " + sublevel);
        };
    }

    private static RoomBiomeSource single(HolderGetter<Biome> biomes, String name) {
        return new RoomBiomeSource(biomes, generator -> (cx, cz) -> 0, name);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState,
            StructureManager structureManager, @Nullable WorldGenRegion carverBiomeRegion,
            Set<Holder<Biome>> possibleBiomes) {
        Columns columns = columns(seed(), features());
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                BlockState[] column = columns.at(x, z);
                for (int y = 0; y < column.length; y++) {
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
        barrels(level, chunk);
        Joints.finish(level, chunk);
    }

    private void barrels(WorldGenLevel level, ChunkAccess chunk) {
        // Nothing beyond Level 0 uses block entities, see SearchableBlock, apart from the two signs in the shack.
        boolean grey = sublevel == Sublevel.GREY_JUNGLE && Math.abs(chunk.getPos().x()) <= 1 && Math.abs(chunk.getPos().z()) <= 1;
        if (!grey && (sublevel.hasLayout() || sublevel.hasRealm() || sublevel == Sublevel.HUB)) return;
        Columns columns = columns(level.getSeed(), features());
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                BlockState[] column = columns.at(x, z);
                for (int y = grey ? 1 : STAND; y <= (grey ? column.length - 1 : STAND + 1); y++) {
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

    private record Cached(Set<Feature> features, int exitWindow, LevelLayout layout) {}

    private volatile @Nullable Cached cached;

    /** The layout of Level 1 or anything after it. Kept until a game rule changes it, like Level 0's. */
    public LevelLayout layout() {
        Cached last = cached;
        Set<Feature> features = features();
        int window = placement().exitWindow();
        if (last == null || last.exitWindow != window || !last.features.equals(features)) {
            last = new Cached(features, window, new LevelLayout(sublevel, seed(), features, placement()));
            cached = last;
        }
        return last.layout;
    }

    private record Built(Set<Feature> features, int exitWindow, Realm realm) {}

    private volatile @Nullable Built built;

    /** The same for a level of Act 2. */
    public Realm realm() {
        Built last = built;
        Set<Feature> features = features();
        int window = placement().exitWindow();
        if (last == null || last.exitWindow != window || !last.features.equals(features)) {
            last = new Built(features, window, Realms.create(sublevel, seed(), features, placement()));
            built = last;
        }
        return last.realm;
    }

    /** Where someone who enters near (x, z) should arrive: the block their feet are in. */
    public BlockPos arrival(int x, int z) {
        if (sublevel.hasRealm()) return Realm.at(realm().arrival(x, z));
        int[] column = arrivalColumn(x, z);
        return new BlockPos(column[0], STAND, column[1]);
    }

    private int[] arrivalColumn(int x, int z) {
        if (sublevel == Sublevel.HUB) return new int[] {0, HubLayout.MIDDLE + HubLayout.HALF_WIDTH - 1};
        if (sublevel.hasLayout()) return layout().arrival(x, z);
        int[] cell = new SublevelLayout(sublevel, seed()).arrivalCell(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL));
        return new int[] {cell[0] * CELL + CELL / 2, cell[1] * CELL + CELL / 2};
    }

    /** People who have always been here. */
    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        if (!sublevel.hasRealm()) return;
        ChunkPos chunk = region.getCenter();
        for (Realm.Resident resident : realm().everybody(chunk.x(), chunk.z())) {
            Mob mob = resident.type().create(region.getLevel(), EntitySpawnReason.CHUNK_GENERATION);
            if (mob == null) continue;
            mob.snapTo(resident.x() + 0.5, resident.y(), resident.z() + 0.5, resident.yRot(), 0.0F);
            mob.setYHeadRot(resident.yRot());
            mob.setPersistenceRequired();
            if (mob instanceof Survivor human && resident.role() != null) human.settle(sublevel.id, resident.role(), new BlockPos(resident.x(), resident.y(), resident.z()));
            region.addFreshEntity(mob);
        }
    }

    /** Works out one column of the level, as block states indexed by y. */
    private interface Columns {
        BlockState[] at(int x, int z);
    }

    private Columns columns(long seed, Set<Feature> features) {
        int height = getGenDepth();
        if (sublevel.hasRealm()) {
            Realm realm = realm();
            return (x, z) -> {
                BlockState[] column = air(height);
                realm.build(column, x, z);
                return column;
            };
        }
        if (sublevel.hasLayout()) {
            LevelLayout layout = layout();
            return (x, z) -> {
                BlockState[] column = air(height);
                if (layout.garage != null) GarageBuilder.build(layout.garage, column, x, z);
                else LevelBuilder.build(layout, column, x, z);
                return column;
            };
        }
        SublevelLayout layout = new SublevelLayout(sublevel, seed);
        return (x, z) -> {
            BlockState[] column = air(height);
            switch (sublevel) {
                case ZENITH -> zenith(layout, column, x, z);
                case INFIRMARY -> infirmary(layout, column, x, z);
                case REMINISCENCE -> reminiscence(layout, column, x, z);
                default -> HubBuilder.build(layout, features, column, x, z);
            }
            return column;
        };
    }

    private static BlockState[] air(int height) {
        BlockState[] column = new BlockState[height];
        Arrays.fill(column, AIR);
        return column;
    }

    @Override
    public int getGenDepth() {
        return sublevel.hasRealm() ? Realms.height(sublevel) : sublevel == Sublevel.ELECTROPOLIS ? CITY_HEIGHT : HEIGHT;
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

        Tile tile = layout.tile(x, z);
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
            default -> furnish(column, tile, false, ceiling, wall, state(Blocks.SMOOTH_QUARTZ));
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

    private static void infirmary(SublevelLayout layout, BlockState[] column, int x, int z) {
        int cx = Math.floorDiv(x, Level0Layout.CELL), cz = Math.floorDiv(z, Level0Layout.CELL);
        boolean hospital = layout.isHospital(cx, cz);
        int ceiling = FLOOR_Y + 5;
        box(column, state(Blocks.MUD_BRICKS), ceiling, state(ModBlocks.DROP_CEILING_TILE));
        if (layout.isLight(x, z)) column[ceiling] = state(hospital ? ModBlocks.FLICKERING_FLUORESCENT_LIGHT : ModBlocks.BLUE_FLUORESCENT_LIGHT);
        // Some of the hospital's ceiling tiles are out of place.
        else if (hospital && layout.hash(x, z, 23) % 12 == 0) column[ceiling] = AIR;

        Tile tile = layout.tile(x, z);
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
            default -> furnish(column, tile, true, ceiling, wall, wall);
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
        furnish(column, layout.tile(x, z), false, ceiling, state(wall), state(wall));
    }
}
