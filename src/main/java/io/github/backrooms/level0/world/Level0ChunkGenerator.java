package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.WorldGenRegion;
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
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.jspecify.annotations.Nullable;

/**
 * One storey: bedrock, damp carpet at y=32, four blocks of air, drop ceiling at y=37, bedrock.
 * Includes the Manila Room, and the zones where Level 0 turns into the Red Rooms, 0.2 or 0.3.
 */
public class Level0ChunkGenerator extends BackroomsChunkGenerator {
    public static final int CEILING_Y = FLOOR_Y + 5;
    /** Level 0.2 hides an unfinished storey under its floor. */
    public static final int BASEMENT_Y = FLOOR_Y - 7;

    public static final MapCodec<Level0ChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(RegistryOps.retrieveGetter(Registries.BIOME))
                    .apply(instance, instance.stable(Level0ChunkGenerator::new)));

    public Level0ChunkGenerator(HolderGetter<Biome> biomes) {
        super(new RoomBiomeSource(biomes, generator -> {
            Level0Layout layout = ((Level0ChunkGenerator) generator).layout();
            return (cx, cz) -> switch (layout.zone(cx, cz).type()) {
                case NONE -> layout.isManila(cx, cz) ? 1 : 0;
                case RED -> 2;
                case REMODELED -> 3;
                case ICY -> 4;
            };
        }, "the_lobby", "manila_room", "the_red_rooms", "remodeled_mess", "the_icy_rooms"));
    }

    private record Cached(Set<Feature> features, int exitWindow, Level0Layout layout) {}

    private volatile @Nullable Cached cached;

    /** The layout of this world. Kept until a game rule changes it, because it remembers what it has worked out. */
    public Level0Layout layout() {
        Cached last = cached;
        Set<Feature> features = features();
        int window = placement().exitWindow();
        if (last == null || last.exitWindow != window || !last.features.equals(features)) {
            last = new Cached(features, window, new Level0Layout(seed(), features, placement()));
            cached = last;
        }
        return last.layout;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState,
            StructureManager structureManager, @Nullable WorldGenRegion carverBiomeRegion,
            Set<Holder<Biome>> possibleBiomes) {
        Level0Layout layout = layout();
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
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

    /** The whole column at (x, z), indexed by y. Also used to repair Level 0.2. */
    static BlockState[] column(Level0Layout layout, int x, int z) {
        BlockState[] column = new BlockState[HEIGHT];
        Arrays.fill(column, AIR);
        int cx = Math.floorDiv(x, Level0Layout.CELL), cz = Math.floorDiv(z, Level0Layout.CELL);
        Level0Layout.ZoneType zone = layout.zone(cx, cz).type();
        // Along its edge a zone is still half Level 0, so you can see it coming.
        boolean changed = zone != Level0Layout.ZoneType.NONE
                && (!layout.isZoneEdge(cx, cz) || layout.hash(x, z, 50) % 100 < 55);

        switch (zone) {
            case RED -> red(layout, column, x, z, changed);
            case REMODELED -> remodeled(layout, column, x, z, changed);
            case ICY -> icy(layout, column, x, z, changed);
            case NONE -> lobby(layout, column, x, z);
        }
        return column;
    }

    private static void lobby(Level0Layout layout, BlockState[] column, int x, int z) {
        Level0Layout.Room room = layout.room(Math.floorDiv(x, Level0Layout.CELL), Math.floorDiv(z, Level0Layout.CELL));
        Sublevel leadsTo = room.leadsTo;
        // Ceiling tiles soak up whatever is above them, a few neighbouring ones at a time.
        boolean stained = layout.hash(x >> 1, z >> 1, 57) % 100 < 7 && layout.hash(x, z, 58) % 3 > 0;
        box(column, state(ModBlocks.DAMP_CARPET), CEILING_Y, state(stained ? ModBlocks.STAINED_CEILING_TILE : ModBlocks.DROP_CEILING_TILE));
        if (layout.isPit(x, z)) {
            column[FLOOR_Y - 1] = AIR;
            column[FLOOR_Y] = AIR;
        }

        if (room == Level0Layout.Room.MANILA) {
            fillManila(column, layout.manilaTile(x, z));
        } else if (leadsTo != null) {
            column[FLOOR_Y] = state(floorHint(leadsTo));
        }

        // The Manila Room only replaces what is inside its chunk, not the Level 0 walls around it.
        boolean manilaShell = room == Level0Layout.Room.MANILA
                && Math.floorMod(x, Level0Layout.CELL * 2) != 0 && Math.floorMod(z, Level0Layout.CELL * 2) != 0;
        if (layout.isWall(x, z)) {
            if (manilaShell) fill(column, STAND, CEILING_Y, state(ModBlocks.MANILA_WALLPAPER));
            else if (leadsTo != null) fill(column, STAND, CEILING_Y, state(wallHint(leadsTo)));
            else yellowWall(column);
        } else {
            switch (layout.decor(x, z)) {
                case THRESHOLD -> threshold(column, ThresholdBlock.Target.to(leadsTo), state(wallHint(leadsTo)));
                case BARREL -> column[STAND] = barrel();
                default -> details(layout, column, x, z, leadsTo != null || room == Level0Layout.Room.MANILA);
            }
        }
        if (layout.isSump(x, z)) sump(layout, column, x, z);

        boolean special = leadsTo == Sublevel.INFIRMARY || leadsTo == Sublevel.HUB || room == Level0Layout.Room.MANILA;
        if (layout.isLight(x, z) && !special) {
            column[CEILING_Y - 1] = (layout.isFlickerZone(x, z) ? ModBlocks.FLICKERING_RECESSED_LIGHT : ModBlocks.RECESSED_LIGHT).defaultBlockState();
        } else if (layout.isLight(x, z)) {
            column[CEILING_Y] = state(leadsTo == Sublevel.INFIRMARY ? ModBlocks.BLUE_FLUORESCENT_LIGHT
                    : leadsTo == Sublevel.HUB ? ModBlocks.INDUSTRIAL_LIGHT
                    : ModBlocks.FLUORESCENT_LIGHT);
        } else if (layout.isVent(x, z)) {
            column[CEILING_Y] = state(ModBlocks.VENT_GRATE);
        }
    }

    /** Sunken floors, half-height walls, and the small things on the walls. */
    private static void details(Level0Layout layout, BlockState[] column, int x, int z, boolean special) {
        int depth = layout.sunken(x, z);
        if (depth > 0) {
            column[FLOOR_Y - 2] = BEDROCK;
            column[FLOOR_Y - 1] = state(ModBlocks.DAMP_CARPET);
            column[FLOOR_Y] = depth == 1 ? state(ModBlocks.DAMP_CARPET_STEP)
                    : layout.hash(x, z, 60) % 100 < 45 ? state(ModBlocks.PUDDLE) : AIR;
            return;
        }
        if (layout.isPartition(x, z)) {
            column[STAND] = state(ModBlocks.WALLPAPER_BASEBOARD);
            column[STAND + 1] = state(ModBlocks.DAMP_CARPET_STEP);
            return;
        }
        if (special) return;
        // Worn arrows on the carpet, close to the way down to Level 1.
        ExitClues.Mark mark = ExitClues.mark(layout.sites(), x, z, Level0Layout.CELL);
        if (mark != null) {
            column[STAND] = ExitClues.state(mark, false);
            return;
        }
        int roll = layout.hash(x, z, 61) % 1000, side = roll < 26 ? layout.wallSide(x, z) : -1;
        if (side < 0) return;
        Direction out = LevelBuilder.SIDES[side].getOpposite();
        if (roll < 18) column[STAND] = ModBlocks.WALL_OUTLET.defaultBlockState().setValue(PropBlock.FACING, out);
        else column[STAND + 1] = ModBlocks.LIGHT_SWITCH.defaultBlockState().setValue(PropBlock.FACING, out);
    }

    /** A low chamber under the room, where the water goes. There is a ladder, for once. */
    private static void sump(Level0Layout layout, BlockState[] column, int x, int z) {
        int lx = Math.floorMod(x, Level0Layout.CELL), lz = Math.floorMod(z, Level0Layout.CELL), bottom = FLOOR_Y - 5;
        column[bottom - 1] = BEDROCK;
        column[FLOOR_Y - 1] = state(ModBlocks.DAMP_CARPET);
        if (lx == 0 || lz == 0 || lx == 7 || lz == 7) {
            fill(column, bottom, FLOOR_Y, state(ModBlocks.YELLOW_WALLPAPER));
            return;
        }
        column[bottom] = state(ModBlocks.DAMP_CARPET);
        int roll = layout.hash(x, z, 62) % 100;
        if (layout.isSumpShaft(x, z)) {
            fill(column, bottom + 1, FLOOR_Y + 1, state(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        } else if (lx == 4 && lz == 4) {
            column[FLOOR_Y - 2] = ModBlocks.FLICKERING_RECESSED_LIGHT.defaultBlockState();
        } else if (roll < 9) {
            column[bottom + 1] = ModBlocks.SUPPLY_CRATE.defaultBlockState().setValue(SearchableBlock.SEARCHED, roll > 4);
        } else if (roll < 50) {
            column[bottom + 1] = state(ModBlocks.PUDDLE);
        }
    }

    /** Everything except the edge has to repeat exactly, or players would notice being moved. */
    private static void red(Level0Layout layout, BlockState[] column, int x, int z, boolean changed) {
        box(column, state(ModBlocks.STICKY_RED_CARPET), CEILING_Y, state(ModBlocks.CRIMSON_WALLPAPER));
        if (!changed) {
            column[FLOOR_Y] = state(ModBlocks.DAMP_CARPET);
            column[CEILING_Y] = state(ModBlocks.DROP_CEILING_TILE);
        }
        if (layout.isLight(x, z)) column[CEILING_Y] = state(ModBlocks.DARKROOM_LIGHT);

        if (layout.isWall(x, z)) {
            if (!changed) {
                yellowWall(column);
                return;
            }
            fill(column, STAND, CEILING_Y, state(ModBlocks.CRIMSON_WALLPAPER));
            boolean tally = Math.floorMod(x, Level0Layout.CELL) == 0 && Math.floorMod(z, Level0Layout.CELL) != 0
                    && layout.room(Math.floorDiv(x, Level0Layout.CELL), Math.floorDiv(z, Level0Layout.CELL)) == Level0Layout.Room.TALLY;
            if (tally) column[STAND + 1] = state(ModBlocks.TALLIED_CRIMSON_WALLPAPER);
            // Torn drywall, with the wooden foundation showing.
            else if (layout.columnHash(x, z, 51) % 14 == 0) column[STAND + 1] = state(Blocks.STRIPPED_OAK_LOG);
        } else if (layout.decor(x, z) == Tile.MUSHROOM) {
            column[STAND] = state(layout.columnHash(x, z, 52) % 3 == 0 ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM);
        }
    }

    private static void remodeled(Level0Layout layout, BlockState[] column, int x, int z, boolean changed) {
        box(column, state(changed ? ModBlocks.DRY_RED_CARPET : ModBlocks.DAMP_CARPET), CEILING_Y, state(ModBlocks.DROP_CEILING_TILE));
        if (layout.isLight(x, z)) column[CEILING_Y] = state(ModBlocks.FLUORESCENT_LIGHT);

        // Underneath, somebody never finished building a house.
        column[FLOOR_Y - 1] = AIR;
        column[BASEMENT_Y - 1] = BEDROCK;
        column[BASEMENT_Y] = state(Blocks.SPRUCE_PLANKS);
        int lx = Math.floorMod(x, Level0Layout.CELL), lz = Math.floorMod(z, Level0Layout.CELL);
        if (isBasementWall(layout, x, z)) {
            fill(column, BASEMENT_Y + 1, FLOOR_Y, state(Blocks.SPRUCE_PLANKS));
        } else if (lx == 0 && lz == 0) {
            fill(column, BASEMENT_Y + 1, FLOOR_Y, state(Blocks.STRIPPED_SPRUCE_LOG));
        } else if (lx == 0 || lz == 0) {
            column[FLOOR_Y - 1] = state(Blocks.STRIPPED_SPRUCE_LOG)
                    .setValue(BlockStateProperties.AXIS, lx == 0 ? Direction.Axis.Z : Direction.Axis.X);
        } else if (lx == 4 && lz == 4) {
            column[BASEMENT_Y + 1] = state(Blocks.LANTERN);
        }

        if (layout.isWall(x, z)) {
            if (!changed) {
                yellowWall(column);
            } else {
                fill(column, STAND, CEILING_Y, state(ModBlocks.PAINTED_WALL));
                if (layout.isBareWall(x, z)) fill(column, STAND + 1, CEILING_Y, state(Blocks.OAK_PLANKS));
            }
            return;
        }
        Tile tile = layout.decor(x, z);
        switch (tile) {
            case LADDER -> fill(column, BASEMENT_Y + 1, FLOOR_Y + 1, state(Blocks.LADDER)
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
            case LADDER_POST -> {
                fill(column, BASEMENT_Y + 1, FLOOR_Y + 1, state(Blocks.STRIPPED_SPRUCE_LOG));
                column[STAND] = state(Blocks.OAK_FENCE);
            }
            case LUMBER -> fill(column, STAND, STAND + 1 + layout.hash(x, z, 53) % 2, state(Blocks.OAK_PLANKS));
            default -> furnish(column, tile, false, CEILING_Y, state(ModBlocks.PAINTED_WALL), state(Blocks.SMOOTH_QUARTZ));
        }
    }

    /** The basement ends where the zone does. */
    private static boolean isBasementWall(Level0Layout layout, int x, int z) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (layout.zone(Math.floorDiv(x + dx, Level0Layout.CELL), Math.floorDiv(z + dz, Level0Layout.CELL)).type()
                        != Level0Layout.ZoneType.REMODELED) return true;
            }
        }
        return false;
    }

    private static void icy(Level0Layout layout, BlockState[] column, int x, int z, boolean changed) {
        box(column, state(changed ? ModBlocks.FROSTED_CARPET : ModBlocks.DAMP_CARPET), CEILING_Y, state(ModBlocks.DROP_CEILING_TILE));
        if (layout.isLight(x, z)) column[CEILING_Y] = state(ModBlocks.FLUORESCENT_LIGHT);
        else if (layout.isVent(x, z)) column[CEILING_Y] = state(ModBlocks.RUSTY_VENT);

        if (layout.isWall(x, z)) {
            if (changed) fill(column, STAND, CEILING_Y, state(ModBlocks.FROZEN_WALLPAPER));
            else yellowWall(column);
            return;
        }
        switch (layout.decor(x, z)) {
            // Barely fits under the ceiling.
            case ICE -> fill(column, STAND, CEILING_Y, state(layout.hash(x, z, 54) % 6 == 0 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE));
            case SNOW -> column[STAND] = state(Blocks.SNOW).setValue(BlockStateProperties.LAYERS, 1 + layout.hash(x, z, 54) % 4);
            case BARREL -> column[STAND] = barrel();
            default -> { }
        }
    }

    private static void yellowWall(BlockState[] column) {
        column[STAND] = state(ModBlocks.WALLPAPER_BASEBOARD);
        fill(column, STAND + 1, CEILING_Y, state(ModBlocks.YELLOW_WALLPAPER));
    }

    /** Rooms with a doorway are already decorated like the place the doorway leads to. */
    private static Block wallHint(Sublevel sublevel) {
        return switch (sublevel) {
            case ZENITH -> ModBlocks.STATION_PANEL;
            case INFIRMARY -> ModBlocks.WATERLOGGED_WALLPAPER;
            case REMINISCENCE -> ModBlocks.FADED_WALLPAPER;
            case HUB -> ModBlocks.HUB_CONCRETE;
            default -> ModBlocks.CRACKED_CONCRETE;
        };
    }

    private static Block floorHint(Sublevel sublevel) {
        return switch (sublevel) {
            case ZENITH -> ModBlocks.STATION_FLOOR;
            case INFIRMARY -> ModBlocks.DAMP_CARPET;
            case REMINISCENCE -> ModBlocks.FADED_CARPET;
            case HUB -> ModBlocks.ASPHALT;
            default -> ModBlocks.WET_CONCRETE;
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

    /** Block entities can only be placed now: supply barrels, and the cupboards under the Manila Room's table. */
    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        super.applyBiomeDecoration(level, chunk, structureManager);
        barrels(level, chunk);
        Joints.finish(level, chunk);
    }

    private void barrels(WorldGenLevel level, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        Level0Layout layout = layout();

        if (layout.isManila(Math.floorDiv(minX, Level0Layout.CELL), Math.floorDiv(minZ, Level0Layout.CELL))) {
            BlockPos notes = new BlockPos(minX + 7, STAND, minZ + 7);
            Loot.place(level, notes, barrel(), "manila_room_notes");
            Loot.place(level, notes.offset(1, 0, 1), barrel(), "manila_room");
            return;
        }
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                if (layout.decor(x, z) != Tile.BARREL) continue;
                String table = switch (layout.zone(Math.floorDiv(x, Level0Layout.CELL), Math.floorDiv(z, Level0Layout.CELL)).type()) {
                    case REMODELED -> "level_0_2";
                    case ICY -> "level_0_3";
                    default -> "level_0";
                };
                Loot.place(level, new BlockPos(x, STAND, z), barrel(), table);
            }
        }
    }
}
