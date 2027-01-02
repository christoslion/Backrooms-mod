package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Level 5, the Terror Hotel: two storeys of corridors, suites and ballrooms from the 1930s, and the boiler rooms
 * underneath them. The way on is down there.
 */
final class Hotel extends Indoor {
    private static final FloorPlan.Style BOILERS = new FloorPlan.Style(72, 6, 3, 40, 24, 2, true, 55);
    private static final FloorPlan.Style ROOMS = new FloorPlan.Style(72, 5, 3, 82, 20, 2, true, 20);
    /** Blocks between the floor of a ballroom and the floor of its gallery. */
    private static final int GALLERY = 4, GALLERY_DEPTH = 3;

    enum Kind { CORRIDOR, GUEST, SUITE, LOUNGE, BALLROOM, LOBBY, STORE, EMPTY, BOILERS, FURNACES, PIPES }

    Hotel(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.LEVEL_5, seed, features, placement, 14, 12, BOILERS, ROOMS, ROOMS);
    }

    static Kind kind(int storey, FloorPlan.Room room) {
        int area = room.area(), roll = room.roll(3, 100), narrow = Math.min(room.width(), room.depth());
        if (storey == 0) return room.street ? Kind.PIPES : area < 60 ? Kind.PIPES : roll < 55 ? Kind.BOILERS : Kind.FURNACES;
        if (room.street) return Kind.CORRIDOR;
        if (area >= 190 && narrow >= 11) return roll < 70 ? Kind.BALLROOM : Kind.LOBBY;
        if (area >= 100) return roll < 55 ? Kind.LOUNGE : Kind.SUITE;
        if (narrow < 5) return roll < 50 ? Kind.STORE : Kind.EMPTY;
        return roll < 62 ? Kind.GUEST : roll < 80 ? Kind.EMPTY : roll < 90 ? Kind.LOUNGE : Kind.STORE;
    }

    // ------------------------------------------------------------------ rooms

    @Override
    int height(int storey, FloorPlan.Room room) {
        if (room.tower) return gap - 3;
        return switch (kind(storey, room)) {
            case CORRIDOR, GUEST, STORE, EMPTY -> 4;
            case PIPES -> 3;
            case SUITE, LOUNGE -> 5;
            case FURNACES -> 6;
            case BOILERS -> 7;
            case BALLROOM, LOBBY -> 8;
        };
    }

    @Override
    BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z) {
        if (storey == 0) return state(percent(x, z + height * 31, 300, 7) ? ModBlocks.STATION_BRICKS : SOOTY_BRICK);
        if (room.tower) return state(height < 1 ? WALNUT_FLOOR : height <= 2 ? HOTEL_WAINSCOT : ModBlocks.MANILA_WALLPAPER);
        int panels = switch (kind(storey, room)) {
            case BALLROOM, LOBBY -> 3;
            case STORE -> 0;
            default -> 1;
        };
        if (kind(storey, room) == Kind.STORE) return state(ModBlocks.ROTTEN_WALL);
        return state(height <= panels || height == height(storey, room) ? HOTEL_WAINSCOT : HOTEL_WALLPAPER);
    }

    @Override
    BlockState floor(Cell cell) {
        if (cell.storey == 0) return state(cell.roll(301, 9) == 0 ? ModBlocks.CATWALK_GRATE : percent(cell.x >> 1, cell.z >> 1, 302, 30) ? ModBlocks.CRACKED_CONCRETE : SOOTY_BRICK);
        if (cell.room.tower) return state(HOTEL_MARBLE);
        return state(switch (kind(cell.storey, cell.room)) {
            case CORRIDOR -> Math.min(cell.west, cell.east) == 1 || Math.min(cell.north, cell.south) == 1 ? HOTEL_CARPET : WALNUT_FLOOR;
            case SUITE, LOUNGE -> cell.edge() >= 2 ? HOTEL_CARPET : WALNUT_FLOOR;
            case BALLROOM -> cell.edge() >= 3 && (cell.lx + cell.lz) % 2 == 0 ? HOTEL_MARBLE : cell.edge() < 3 ? WALNUT_FLOOR : HOTEL_MARBLE;
            case LOBBY -> Math.abs(cell.dx()) <= 1 || Math.abs(cell.dz()) <= 1 ? HOTEL_CARPET : HOTEL_MARBLE;
            case STORE -> Blocks.OAK_PLANKS;
            default -> WALNUT_FLOOR;
        });
    }

    @Override
    BlockState ceiling(Cell cell) {
        if (cell.storey == 0) return state(SOOTY_BRICK);
        return state(switch (kind(cell.storey, cell.room)) {
            case BALLROOM, LOBBY, LOUNGE, SUITE -> GILDED_CEILING;
            case STORE -> HOTEL_WAINSCOT;
            default -> cell.room.tower ? GILDED_CEILING : ModBlocks.MANILA_WALLPAPER;
        });
    }

    @Override
    Block filler() {
        return SOOTY_BRICK;
    }

    @Override
    Block stairs(int storey) {
        return storey == 0 ? Blocks.BRICK_STAIRS : Blocks.DARK_OAK_STAIRS;
    }

    @Override
    BlockState railing(boolean alongX) {
        return axis(BALCONY_RAILING, alongX);
    }

    @Override
    BlockState threshold(int storey) {
        return state(storey == 0 ? SOOTY_BRICK : WALNUT_FLOOR);
    }

    @Override
    @Nullable BlockState lintel(int storey) {
        return state(storey == 0 ? ModBlocks.CORRUGATED_METAL : HOTEL_WAINSCOT);
    }

    @Override
    BlockState frame() {
        return state(HOTEL_WAINSCOT);
    }

    /** Down to Level 6 through the boiler rooms. Everything else is a door like any other. */
    @Override
    int storeyOf(Sites.@Nullable Exit exit, int cx, int cz) {
        return exit != null && exit.kind() == Sites.Kind.MAIN ? 0 : 1 + of(cx, cz, 303) % 2;
    }

    @Override
    int biome(int x, int y, int z) {
        return y < floorY(1) - 1 ? 1 : 0;
    }

    @Override
    void light(BlockState[] column, Cell cell) {
        column[cell.stand + 2] = facing(WALL_SCONCE, cell.inwards());
    }

    // ------------------------------------------------------------------ furniture

    @Override
    void dress(BlockState[] column, Cell cell) {
        switch (kind(cell.storey, cell.room)) {
            case CORRIDOR -> corridor(column, cell);
            case GUEST -> guest(column, cell);
            case SUITE -> suite(column, cell);
            case LOUNGE -> lounge(column, cell);
            case BALLROOM -> ballroom(column, cell);
            case LOBBY -> lobby(column, cell);
            case STORE -> store(column, cell);
            case EMPTY -> {
                if (cell.dx() == 0 && cell.dz() == 0 && cell.room.roll(5, 3) > 0) chandelier(column, cell);
                if (cell.edge() == 0 && !cell.clear && cell.roll(304, 60) == 0) column[cell.stand] = facing(VELVET_ARMCHAIR, cell.inwards());
            }
            case BOILERS, FURNACES -> boilers(column, cell);
            case PIPES -> pipes(column, cell);
        }
    }

    private static void chandelier(BlockState[] column, Cell cell) {
        column[cell.ceiling - 1] = state(HOTEL_CHANDELIER);
    }

    /** On the wall above everything else, unless there is a door in it. */
    private void sconce(BlockState[] column, Cell cell, int every, int offset) {
        if (cell.edge() == 0 && !cell.isCorner() && Math.floorMod(cell.along() - offset, every) == 0 && !cell.isByDoor()) column[cell.stand + 2] = facing(WALL_SCONCE, cell.inwards());
    }

    private void corridor(BlockState[] column, Cell cell) {
        sconce(column, cell, 7, 3);
        if (cell.edge() != 0 || cell.isCorner() || cell.isByDoor()) return;
        int along = cell.along();
        // Doors with numbers on them that have never been opened.
        if (along % 7 == 6 && cell.roll(305, 100) < 62) {
            column[cell.stand] = facing(HOTEL_DOOR, cell.inwards());
            return;
        }
        if (along % 7 == 0 && cell.roll(306, 100) < 45) column[cell.stand + 1] = facing(HOTEL_PAINTING, cell.inwards());
        // Only where the corridor is two blocks wide without it.
        if (!cell.clear && along % 11 == 5 && cell.roll(307, 3) == 0) column[cell.stand] = facing(cell.roll(308, 2) == 0 ? LUGGAGE_CART : GRANDFATHER_CLOCK, cell.inwards());
    }

    /** A bed against the far wall, something next to it, and a wardrobe. */
    private void guest(BlockState[] column, Cell cell) {
        if (cell.dx() == 0 && cell.dz() == 0 && cell.room.roll(5, 4) > 0) chandelier(column, cell);
        sconce(column, cell, 6, 2);
        if (cell.clear || cell.edge() != 0) return;
        bedroom(column, cell, 1 + cell.room.roll(6, 2));
    }

    private void bedroom(BlockState[] column, Cell cell, int beds) {
        Direction in = cell.inwards();
        if (cell.isCorner()) {
            if (cell.roll(309, 2) == 0) column[cell.stand] = state(Blocks.FLOWER_POT);
            return;
        }
        boolean north = cell.room.roll(7, 2) == 0 == (cell.room.depth() >= cell.room.width());
        boolean bedWall = cell.room.depth() >= cell.room.width() ? cell.north == 0 && north || cell.south == 0 && !north : cell.west == 0 && north || cell.east == 0 && !north;
        int along = cell.along();
        if (bedWall) {
            boolean room = isFree(cell, in, 1) && isFree(cell, in, 2);
            if (along % 4 == 2 && along / 4 < beds && room) column[cell.stand] = facing(HOTEL_BED, in);
            else if (along % 4 == 3 && along / 4 < beds) column[cell.stand] = facing(NIGHTSTAND_LAMP, in);
            return;
        }
        if (along % 6 == 3 && cell.roll(310, 100) < 55) {
            column[cell.stand] = facing(WARDROBE, in).setValue(SearchableBlock.SEARCHED, cell.roll(311, 100) < 35);
        } else if (along % 6 == 1 && cell.roll(312, 100) < 40) {
            column[cell.stand] = facing(VELVET_ARMCHAIR, in);
        } else if (cell.roll(313, 9) == 0) {
            column[cell.stand + 1] = facing(HOTEL_PAINTING, in);
        }
    }

    /** Whether nothing else wants the block this many steps into the room. */
    private static boolean isFree(Cell cell, Direction in, int steps) {
        int lx = cell.lx + in.getStepX() * steps, lz = cell.lz + in.getStepZ() * steps;
        return cell.tile.room(lx, lz) == cell.room && !cell.tile.isClear(lx, lz);
    }

    private void suite(BlockState[] column, Cell cell) {
        if (isGrid(cell, 7)) chandelier(column, cell);
        sconce(column, cell, 6, 4);
        if (cell.clear) return;
        if (cell.edge() == 0) {
            bedroom(column, cell, 1);
        } else if (cell.edge() > 2 && cell.room.roll(8, 2) == 0) {
            seats(column, cell, cell.dx() - 2, cell.dz() - 2);
        }
    }

    private static boolean isGrid(Cell cell, int every) {
        return cell.edge() >= 2 && Math.floorMod(cell.dx(), every) == 0 && Math.floorMod(cell.dz(), every) == 0;
    }

    /** Chairs around a small table, with its middle at (0, 0). */
    private static void seats(BlockState[] column, Cell cell, int x, int z) {
        if (x == 0 && z == 0) column[cell.stand] = state(ModBlocks.LONG_TABLE);
        else if (x == 0 && Math.abs(z) == 1) column[cell.stand] = facing(VELVET_ARMCHAIR, z > 0 ? Direction.NORTH : Direction.SOUTH);
        else if (z == 0 && Math.abs(x) == 1) column[cell.stand] = facing(VELVET_ARMCHAIR, x > 0 ? Direction.WEST : Direction.EAST);
    }

    private void lounge(BlockState[] column, Cell cell) {
        if (isGrid(cell, 6)) chandelier(column, cell);
        sconce(column, cell, 5, 2);
        if (cell.clear) return;
        Direction in = cell.inwards();
        if (cell.edge() == 0) {
            if (cell.isCorner()) {
                column[cell.stand] = facing(GRANDFATHER_CLOCK, in);
            } else if (cell.room.roll(9, 4) == cell.inwards().get2DDataValue()) {
                // One wall of books, up to the ceiling.
                fill(column, cell.stand, cell.ceiling - 1, facing(DUSTY_BOOKCASE, in).setValue(SearchableBlock.SEARCHED, true));
                column[cell.stand + 1] = facing(DUSTY_BOOKCASE, in).setValue(SearchableBlock.SEARCHED, cell.roll(314, 100) < 70);
            } else if (cell.along() % 5 == 2) {
                column[cell.stand] = facing(VELVET_ARMCHAIR, in);
            } else if (cell.along() % 5 == 4) {
                column[cell.stand + 1] = facing(HOTEL_PAINTING, in);
            }
            return;
        }
        if (cell.edge() > 1) seats(column, cell, Math.floorMod(cell.dx() + 1, 5) - 3, Math.floorMod(cell.dz() + 1, 5) - 3);
    }

    /** Which wall the gallery is on: along x, and whether it is the first of the two. Null for none. */
    private record Gallery(boolean north, boolean stairsWest) {}

    private static @Nullable Gallery gallery(Cell cell) {
        FloorPlan.Room room = cell.room;
        if (room.depth() < 12 || room.width() < 12) return null;
        boolean north = room.roll(10, 2) == 0, west = room.roll(11, 2) == 0;
        for (int i = 0; i < 2; i++) {
            if (i == 1) west = !west;
            boolean free = true;
            for (int k = GALLERY_DEPTH; k < GALLERY_DEPTH + GALLERY + 1; k++) {
                for (int w = 0; w < 2; w++) {
                    int lx = west ? room.x0 + w : room.x1 - w, lz = north ? room.z0 + k : room.z1 - k;
                    if (cell.tile.isClear(lx, lz)) free = false;
                }
            }
            if (free) return new Gallery(north, west);
        }
        return null;
    }

    /** Returns whether the gallery, or the way up to it, takes up this column. */
    private boolean galleryColumn(BlockState[] column, Cell cell, Gallery gallery) {
        int deep = gallery.north ? cell.north : cell.south, side = gallery.stairsWest ? cell.west : cell.east;
        int y = cell.room.floor + floorY(cell.storey) + GALLERY;
        if (deep < GALLERY_DEPTH) {
            column[y] = state(WALNUT_FLOOR);
            if (deep == GALLERY_DEPTH - 1 && side > 1) column[y + 1] = axis(BALCONY_RAILING, true);
            if (deep == GALLERY_DEPTH - 1 && side % 6 == 3 && !cell.clear) fill(column, cell.stand, y, state(Blocks.POLISHED_BLACKSTONE));
            if (deep == 0 && side % 5 == 3) column[y + 3] = facing(WALL_SCONCE, cell.inwards());
            if (deep == 0 && side % 5 == 1 && side > 2) column[y + 1] = facing(HOTEL_DOOR, gallery.north ? Direction.SOUTH : Direction.NORTH);
            return false;
        }
        int step = GALLERY_DEPTH + GALLERY - deep;
        if (side > 1 || step < 1) return false;
        fill(column, cell.stand, cell.stand + step - 1, state(HOTEL_WAINSCOT));
        column[cell.stand + step - 1] = facing(Blocks.DARK_OAK_STAIRS, gallery.north ? Direction.NORTH : Direction.SOUTH);
        return true;
    }

    /** The Beverly Room: a chandelier, a game that nobody finished, and far too many doors. */
    private void ballroom(BlockState[] column, Cell cell) {
        Gallery gallery = gallery(cell);
        if (gallery != null && galleryColumn(column, cell, gallery)) return;
        int dx = cell.dx(), dz = cell.dz();
        if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2 && cell.edge() > GALLERY_DEPTH && (dx == 0 && dz == 0 || Math.abs(dx) + Math.abs(dz) == 2)) {
            column[cell.ceiling - 1] = state(HOTEL_CHANDELIER);
            if (dx == 0 && dz == 0) {
                column[cell.ceiling - 1] = state(Blocks.IRON_CHAIN);
                column[cell.ceiling - 2] = state(HOTEL_CHANDELIER);
            }
        }
        sconce(column, cell, 6, 1);
        if (cell.edge() == 0 && !cell.isCorner() && !cell.isByDoor() && cell.along() % 3 == 2) column[cell.stand] = facing(HOTEL_DOOR, cell.inwards());
        // Beside the middle, because people walk through that.
        int mx = dx - 2, mz = dz + 2;
        if (cell.clear || cell.edge() < 2) return;
        if (mx == 0 && mz == 0) column[cell.stand] = state(MAHJONG_TABLE);
        else if (Math.abs(mx) + Math.abs(mz) == 1) column[cell.stand] = facing(VELVET_ARMCHAIR, towards(-mx, -mz));
        else if (cell.edge() == 4 && (cell.lx * 5 + cell.lz * 3) % 23 == 0) column[cell.stand] = state(ModBlocks.LONG_TABLE);
    }

    private void lobby(BlockState[] column, Cell cell) {
        Gallery gallery = gallery(cell);
        if (gallery != null && galleryColumn(column, cell, gallery)) return;
        if (isGrid(cell, 8)) column[cell.ceiling - 1] = state(HOTEL_CHANDELIER);
        sconce(column, cell, 6, 1);
        if (cell.clear) return;
        // Pillars in two rows.
        if (cell.edge() == 3 && Math.floorMod(cell.along(), 5) == 3) {
            fill(column, cell.stand, cell.ceiling, state(Blocks.POLISHED_BLACKSTONE));
            column[cell.stand] = state(HOTEL_WAINSCOT);
            return;
        }
        int dz = cell.dz() + 3;
        if (dz == 0 && Math.abs(cell.dx()) <= 3) {
            column[cell.stand] = state(ModBlocks.TRADE_COUNTER);
            if (cell.dx() == 1) column[cell.stand + 1] = state(Blocks.LANTERN);
        } else if (dz == -2 && Math.abs(cell.dx()) <= 3) {
            column[cell.stand] = facing(DUSTY_BOOKCASE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, cell.roll(314, 3) > 0);
        } else if (cell.edge() == 1 && cell.along() % 6 == 2) {
            column[cell.stand] = facing(cell.roll(315, 3) == 0 ? LUGGAGE_CART : VELVET_ARMCHAIR, cell.inwards());
        }
    }

    private void store(BlockState[] column, Cell cell) {
        if (cell.dx() == 0 && cell.dz() == 0) chandelier(column, cell);
        if (cell.clear || cell.edge() != 0) return;
        int roll = cell.roll(316, 100);
        if (roll < 20) column[cell.stand] = facing(ModBlocks.SUPPLY_CRATE, cell.inwards()).setValue(SearchableBlock.SEARCHED, roll < 9);
        else if (roll < 30) column[cell.stand] = facing(LUGGAGE_CART, cell.inwards());
        else if (roll < 42) column[cell.stand] = facing(ModBlocks.ARCHIVE_SHELF, cell.inwards());
        if (roll >= 90) column[cell.ceiling - 1] = state(Blocks.COBWEB);
    }

    // ------------------------------------------------------------------ underneath

    private void boilers(BlockState[] column, Cell cell) {
        overhead(column, cell);
        if (cell.edge() == 0 && !cell.isCorner() && cell.along() % 7 == 3 && !cell.isByDoor()) column[cell.stand + 2] = facing(WALL_SCONCE, cell.inwards());
        if (cell.clear) return;
        boolean furnaces = kind(0, cell.room) == Kind.FURNACES;
        int x = Math.floorMod(cell.dx() + 2, furnaces ? 5 : 6), z = Math.floorMod(cell.dz() + 2, furnaces ? 4 : 5);
        if (cell.edge() >= 2 && x == 0 && z == 0) {
            column[cell.stand] = facing(BOILER, cell.room.roll(12, 2) == 0 ? Direction.SOUTH : Direction.NORTH);
            // The chimney.
            fill(column, cell.stand + 2, cell.ceiling, pipe(true, true, false, false, false, false));
            return;
        }
        if (cell.edge() == 0) {
            int roll = cell.roll(317, 100);
            Direction in = cell.inwards();
            if (roll < 9) column[cell.stand] = facing(ModBlocks.UTILITY_MACHINE, in);
            else if (roll < 14) column[cell.stand] = facing(ModBlocks.GENERATOR, in);
            else if (roll < 22) column[cell.stand] = facing(ModBlocks.OIL_DRUM, in);
            else if (roll < 27) column[cell.stand] = facing(ModBlocks.SUPPLY_CRATE, in).setValue(SearchableBlock.SEARCHED, roll < 24);
            else if (roll < 31) fill(column, cell.stand, cell.stand + 1, state(Blocks.COAL_BLOCK));
            else if (roll < 34) column[cell.stand] = facing(ModBlocks.STEEL_LOCKER, in).setValue(SearchableBlock.SEARCHED, roll < 32);
        } else if (cell.roll(318, 70) == 0) {
            column[cell.stand] = state(ModBlocks.PUDDLE);
        }
    }

    private void pipes(BlockState[] column, Cell cell) {
        overhead(column, cell);
        if (cell.edge() == 0 && !cell.isCorner() && cell.along() % 9 == 4 && !cell.isByDoor()) column[cell.stand + 1] = facing(WALL_SCONCE, cell.inwards());
        else if (!cell.clear && cell.edge() == 0 && cell.roll(319, 26) == 0) column[cell.stand] = facing(ModBlocks.FUSE_BOX, cell.inwards());
    }

    /** Pipes under the ceiling, in both directions, and some of them leak steam. */
    private void overhead(BlockState[] column, Cell cell) {
        boolean along = Math.floorMod(cell.z, 7) == of(0, Math.floorDiv(cell.z, 7), 320) % 7, across = Math.floorMod(cell.x, 9) == of(Math.floorDiv(cell.x, 9), 0, 321) % 9;
        int y = cell.ceiling - 1;
        if (!along && !across || !column[y].isAir() || y < cell.stand + 2) return;
        Block block = along && !across && percent(cell.x, cell.z, 322, 4) && !cell.clear ? ModBlocks.LEAKING_PIPE : percent(cell.x, cell.z, 323, 12) ? ModBlocks.FLANGED_PIPE : ModBlocks.PIPE;
        column[y] = state(block).setValue(PipeBlock.EAST, along).setValue(PipeBlock.WEST, along).setValue(PipeBlock.NORTH, across).setValue(PipeBlock.SOUTH, across);
    }

    private static BlockState pipe(boolean up, boolean down, boolean north, boolean south, boolean east, boolean west) {
        return state(ModBlocks.FLANGED_PIPE).setValue(PipeBlock.UP, up).setValue(PipeBlock.DOWN, down).setValue(PipeBlock.NORTH, north)
                .setValue(PipeBlock.SOUTH, south).setValue(PipeBlock.EAST, east).setValue(PipeBlock.WEST, west);
    }
}
