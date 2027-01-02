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
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Level 5.3, Promethei Bibliotheca: seven floors of books. Wells in the floor let people look from one into the next. */
final class Library extends Indoor {
    private static final FloorPlan.Style STACKS = new FloorPlan.Style(80, 7, 5, 48, 40, 1, true, 70);

    enum Kind { HALL, AISLES, READING, ARCHIVE, STUDY }

    /** A hole in the floor, as positions in the tile. */
    private record Well(int x0, int z0, int x1, int z1) {}

    Library(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.LIBRARY, seed, features, placement, 14, 11, STACKS, STACKS, STACKS, STACKS, STACKS, STACKS, STACKS);
    }

    static Kind kind(FloorPlan.Room room) {
        int roll = room.roll(3, 100);
        if (room.street) return Kind.HALL;
        if (room.area() < 90) return roll < 50 ? Kind.STUDY : Kind.ARCHIVE;
        return roll < 60 ? Kind.AISLES : roll < 88 ? Kind.READING : Kind.ARCHIVE;
    }

    @Override
    int height(int storey, FloorPlan.Room room) {
        if (room.tower) return gap - 3;
        return switch (kind(room)) {
            case ARCHIVE, STUDY -> 4;
            case HALL -> 6;
            default -> 7;
        };
    }

    @Override
    BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z) {
        boolean column = Math.floorMod(x + z, 6) == 0;
        return state(height < 1 || height == height(storey, room) ? Blocks.POLISHED_TUFF : column ? Blocks.TUFF_BRICKS : height == 1 ? Blocks.POLISHED_GRANITE : LIBRARY_MARBLE);
    }

    @Override
    BlockState floor(Cell cell) {
        return state(switch (kind(cell.room)) {
            case HALL -> cell.edge() == 2 ? Blocks.POLISHED_GRANITE : LIBRARY_MARBLE;
            case READING -> cell.edge() > 1 ? HOTEL_CARPET : LIBRARY_MARBLE;
            case STUDY -> WALNUT_FLOOR;
            case ARCHIVE -> Blocks.POLISHED_TUFF;
            default -> (cell.x + cell.z) % 2 == 0 ? LIBRARY_MARBLE : Blocks.POLISHED_TUFF;
        });
    }

    @Override
    BlockState ceiling(Cell cell) {
        return state(Math.floorMod(cell.x, 4) == 0 || Math.floorMod(cell.z, 4) == 0 ? Blocks.POLISHED_TUFF : LIBRARY_MARBLE);
    }

    @Override
    Block filler() {
        return LIBRARY_MARBLE;
    }

    @Override
    Block stairs(int storey) {
        return Blocks.DARK_OAK_STAIRS;
    }

    @Override
    BlockState railing(boolean alongX) {
        return axis(BALCONY_RAILING, alongX);
    }

    @Override
    BlockState threshold(int storey) {
        return state(Blocks.POLISHED_GRANITE);
    }

    @Override
    BlockState frame() {
        return state(HOTEL_WAINSCOT);
    }

    @Override
    int storeyOf(Sites.@Nullable Exit exit, int cx, int cz) {
        return of(cx, cz, 420) % plans.length;
    }

    @Override
    void light(BlockState[] column, Cell cell) {
        column[cell.stand + 2] = facing(WALL_SCONCE, cell.inwards());
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        super.paint(column, x, z);
        for (int storey = 1; storey < plans.length; storey++) well(column, storey, x, z);
    }

    private void well(BlockState[] column, int storey, int x, int z) {
        FloorPlan plan = plans[storey];
        FloorPlan.Tile tile = plan.at(x, z);
        int lx = plan.local(x), lz = plan.local(z);
        FloorPlan.Room room = tile.room(lx, lz);
        if (room == null || kind(room) != Kind.READING && kind(room) != Kind.AISLES) return;
        Well well = find(tile, room, x - lx, z - lz, storey);
        if (well == null || lx < well.x0 - 1 || lx > well.x1 + 1 || lz < well.z0 - 1 || lz > well.z1 + 1) return;
        boolean rimX = lx < well.x0 || lx > well.x1, rimZ = lz < well.z0 || lz > well.z1;
        int stand = floorY(storey) + room.floor + 1;
        if (rimX || rimZ) {
            fill(column, stand, stand + height(storey, room), AIR);
            column[stand] = rimX && rimZ ? state(Blocks.TUFF_BRICKS) : axis(BALCONY_RAILING, rimZ);
            if (rimX && rimZ) column[stand + 1] = state(Blocks.LANTERN);
            return;
        }
        fill(column, stand - 1, stand + height(storey, room), AIR);
        FloorPlan.Room below = roomAt(storey - 1, x, z);
        int from = below == null ? floorY(storey) - 3 : floorY(storey - 1) + below.floor + height(storey - 1, below) + 1;
        fill(column, from, stand, AIR);
    }

    /** Somewhere in the room where nobody has to walk. */
    private @Nullable Well find(FloorPlan.Tile tile, FloorPlan.Room room, int ox, int oz, int storey) {
        if (room.area() < 130 || room.roll(20, 100) > 75) return null;
        int w = 2 + room.roll(21, 3), d = 2 + room.roll(22, 3);
        for (int i = 0; i < 4; i++) {
            int x = (i & 1) == 0 ? room.midX() + 3 : room.midX() - 4 - w, z = (i & 2) == 0 ? room.midZ() + 3 : room.midZ() - 4 - d;
            if (x - 3 < room.x0 || x + w + 3 > room.x1 || z - 3 < room.z0 || z + d + 3 > room.z1) continue;
            boolean free = true;
            for (int px = x - 1; px <= x + w + 1 && free; px++) {
                for (int pz = z - 1; pz <= z + d + 1 && free; pz++) free = !tile.isClear(px, pz) && !isDoorstep(ox + px, oz + pz, floorY(storey) + 1, 4);
            }
            if (free) return new Well(x, z, x + w, z + d);
        }
        return null;
    }

    // ------------------------------------------------------------------ furniture

    private BlockState books(Cell cell, Direction facing, int y) {
        return facing(DUSTY_BOOKCASE, facing).setValue(SearchableBlock.SEARCHED, y != 1 || cell.roll(421, 100) < 88);
    }

    @Override
    void dress(BlockState[] column, Cell cell) {
        Kind kind = kind(cell.room);
        int gx = Math.floorMod(cell.dx(), 7), gz = Math.floorMod(cell.dz(), 7);
        if (kind != Kind.ARCHIVE && cell.edge() >= 1 && gx == 0 && gz == 0) column[cell.ceiling - 1] = state(HOTEL_CHANDELIER);
        if (cell.edge() == 0 && !cell.isCorner() && !cell.isByDoor() && cell.along() % 8 == 4 && kind != Kind.AISLES) column[cell.stand + 2] = facing(WALL_SCONCE, cell.inwards());
        if (cell.clear) return;
        switch (kind) {
            case HALL -> {
                if (cell.edge() != 0) return;
                if (cell.along() % 8 == 0) fill(column, cell.stand, cell.ceiling, state(Blocks.TUFF_BRICKS));
                else if (cell.along() % 8 != 4) shelves(column, cell, 3);
                else column[cell.stand + 3] = facing(HOTEL_PAINTING, cell.inwards());
            }
            case AISLES -> aisles(column, cell);
            case READING -> reading(column, cell);
            case ARCHIVE -> archive(column, cell);
            case STUDY -> {
                if (cell.edge() == 0) {
                    if (cell.along() % 5 < 3) shelves(column, cell, 3);
                } else if (cell.edge() == 2 && cell.roll(422, 5) == 0) {
                    column[cell.stand] = facing(READING_DESK, cell.inwards());
                }
            }
        }
    }

    private void shelves(BlockState[] column, Cell cell, int high) {
        for (int y = 0; y < high; y++) column[cell.stand + y] = books(cell, cell.inwards(), y);
    }

    /** Cases back to back, with gaps to slip through, not always in the same direction or equally long. */
    private void aisles(BlockState[] column, Cell cell) {
        if (cell.edge() == 0) {
            shelves(column, cell, 4);
            return;
        }
        boolean alongX = cell.room.roll(7, 2) == 0;
        int run = alongX ? cell.dx() : cell.dz(), row = alongX ? cell.dz() : cell.dx();
        int length = 7 + cell.room.roll(8, 5), r = Math.floorMod(row + 2, 5), k = Math.floorMod(run + Math.floorDiv(row + 2, 5) * 4, length + 2);
        if (cell.edge() < 2 || k >= length || r > 1) return;
        int high = 4 + of(Math.floorDiv(run, 3) + cell.room.hash, row, 423) % 2;
        // Some have been pulled over.
        if (cell.roll(424, 30) == 0) high = 1;
        Direction facing = alongX ? r == 0 ? Direction.NORTH : Direction.SOUTH : r == 0 ? Direction.WEST : Direction.EAST;
        for (int y = 0; y < high; y++) column[cell.stand + y] = books(cell, facing, y);
    }

    private void reading(BlockState[] column, Cell cell) {
        if (cell.edge() == 0) {
            if (cell.along() % 6 < 4) shelves(column, cell, 5);
            return;
        }
        int x = Math.floorMod(cell.dx() + 2, 4), z = Math.floorMod(cell.dz() + 2, 5);
        if (cell.edge() < 3) return;
        if (z == 0 && x < 2) column[cell.stand] = facing(READING_DESK, Direction.SOUTH);
        else if (z == 1 && x == 0) column[cell.stand] = facing(VELVET_ARMCHAIR, Direction.NORTH);
    }

    /** Behind bars like those of Level 3: whatever somebody did not want to be read. */
    private void archive(BlockState[] column, Cell cell) {
        if (cell.dx() == 3 && cell.dz() == 3) column[cell.ceiling - 1] = state(HOTEL_CHANDELIER);
        if (cell.edge() == 0) {
            if (cell.roll(425, 3) > 0) shelves(column, cell, 3);
            return;
        }
        if (cell.edge() == 2 && cell.along() % 5 != 0) fill(column, cell.stand, cell.ceiling, state(ModBlocks.RUSTY_BARRIER_BARS));
        else if (cell.edge() == 4 && cell.roll(426, 6) == 0) column[cell.stand] = facing(ModBlocks.SUPPLY_CRATE, cell.inwards()).setValue(SearchableBlock.SEARCHED, false);
    }
}
