package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.backrooms.level0.block.LevelSignBlock;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.StructureManager;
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
    /** Marks the creature that dissolves in Level 0.5's water. */
    public static final String DROWNED_TAG = "backrooms_level0.the_drowned";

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
        return switch (sublevel) {
            case ZENITH -> new RoomBiomeSource(biomes, (seed, features) -> {
                SublevelLayout layout = new SublevelLayout(Sublevel.ZENITH, seed);
                return (cx, cz) -> layout.climate(cx, cz).ordinal();
            }, "zenith_station", "zenith_station_scorched", "zenith_station_frozen");
            case INFIRMARY -> single(biomes, "aquaclaustrophobic_infirmary");
            case REMINISCENCE -> single(biomes, "the_reminiscence_district");
            case HUB -> single(biomes, "the_hub");
        };
    }

    private static RoomBiomeSource single(HolderGetter<Biome> biomes, String name) {
        return new RoomBiomeSource(biomes, (seed, features) -> (cx, cz) -> 0, name);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState,
            StructureManager structureManager, @Nullable WorldGenRegion carverBiomeRegion,
            Set<Holder<Biome>> possibleBiomes) {
        SublevelLayout layout = new SublevelLayout(sublevel, seed());
        Set<Feature> features = features();
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                BlockState[] column = column(layout, features, x, z);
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
        SublevelLayout layout = new SublevelLayout(sublevel, level.getSeed());
        Set<Feature> features = features();
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                BlockState[] column = column(layout, features, x, z);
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

    private BlockState[] column(SublevelLayout layout, Set<Feature> features, int x, int z) {
        BlockState[] column = new BlockState[HEIGHT];
        Arrays.fill(column, AIR);
        switch (sublevel) {
            case ZENITH -> zenith(layout, column, x, z);
            case INFIRMARY -> infirmary(layout, column, x, z);
            case REMINISCENCE -> reminiscence(layout, column, x, z);
            case HUB -> hub(features, column, x, z);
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

    private static void hub(Set<Feature> features, BlockState[] column, int x, int z) {
        if (!HubLayout.isInside(x, z)) return;
        BlockState concrete = state(ModBlocks.HUB_CONCRETE);
        int ceiling = FLOOR_Y + HubLayout.ceiling(z);
        column[FLOOR_Y - 1] = BEDROCK;
        fill(column, FLOOR_Y, FLOOR_Y + 12, concrete);
        int door = HubLayout.doorOffset(x), side = Math.abs(z);

        if (HubLayout.isOpen(x, z)) {
            fill(column, STAND, ceiling, AIR);
            if (side <= 3) column[FLOOR_Y] = state(z == 0 && Math.floorMod(x, 4) < 2 ? ModBlocks.MARKED_ASPHALT : ModBlocks.ASPHALT);
            if (z == 0 && door == HubLayout.SPACING / 2) column[ceiling] = state(ModBlocks.INDUSTRIAL_LIGHT);
            // What the M.E.G. left behind at both ends of the tunnel.
            if (Math.abs(x) == HubLayout.HALF_LENGTH - 1) {
                if (side == 6) column[STAND] = barrel();
                if (z == -5) column[STAND] = state(Blocks.CRAFTING_TABLE);
                if (z == 5) column[STAND] = state(Blocks.LANTERN);
            }
            return;
        }

        int depth = side - HubLayout.HALF_WIDTH;
        if (depth < 1 || Math.abs(x) > HubLayout.HALF_LENGTH) return;
        if (door == HubLayout.SPACING / 2 && depth == 1) column[STAND + 3] = state(ModBlocks.INDUSTRIAL_LIGHT);
        if (door > 2 || depth > 2) return;

        HubLayout.Door leadsTo = openDoor(features, HubLayout.door(x, z < 0));
        if (door == 2) {
            if (depth == 1) fill(column, STAND, STAND + 4, state(ModBlocks.VOIDSTONE));
            return;
        }
        if (depth == 1) {
            fill(column, STAND, STAND + 3, AIR);
            column[STAND + 3] = state(ModBlocks.VOIDSTONE);
            if (door == 0) column[STAND + 4] = ModBlocks.LEVEL_SIGN.defaultBlockState().setValue(
                    LevelSignBlock.LEVEL, LevelSignBlock.Symbol.of(leadsTo));
        } else if (leadsTo == HubLayout.Door.SEALED) {
            fill(column, STAND, STAND + 3, state(Blocks.SMOOTH_STONE));
        } else {
            fill(column, STAND, STAND + 3, ModBlocks.THRESHOLD.defaultBlockState()
                    .setValue(ThresholdBlock.TARGET, ThresholdBlock.Target.of(leadsTo)));
        }
    }

    /** A door to a level that is switched off looks like any other sealed door. */
    private static HubLayout.Door openDoor(Set<Feature> features, HubLayout.Door door) {
        if (door == HubLayout.Door.SEALED) return door;
        Sublevel sublevel = ThresholdBlock.Target.of(door).sublevel;
        return features.contains(sublevel == null ? Feature.LEVEL_0 : sublevel.feature) ? door : HubLayout.Door.SEALED;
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
}
