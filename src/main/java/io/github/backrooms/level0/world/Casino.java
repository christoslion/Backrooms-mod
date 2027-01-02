package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Level 5.1, the casino of the hotel: halls of machines, tables in sunken pits, bars, and a booth to buy chips at. */
final class Casino extends Indoor {
    private static final FloorPlan.Style HALLS = new FloorPlan.Style(88, 9, 5, 34, 46, 2, false, 88);

    enum Kind { PROMENADE, SLOTS, TABLES, BAR, CASHIER, LOUNGE, BACK_ROOM }

    Casino(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.CASINO, seed, features, placement, 32, 14, HALLS);
    }

    static Kind kind(FloorPlan.Room room) {
        int roll = room.roll(3, 100);
        if (room.street) return Kind.PROMENADE;
        if (room.area() < 110) return roll < 35 ? Kind.CASHIER : roll < 65 ? Kind.LOUNGE : roll < 85 ? Kind.BACK_ROOM : Kind.SLOTS;
        return roll < 42 ? Kind.SLOTS : roll < 72 ? Kind.TABLES : roll < 84 ? Kind.BAR : roll < 93 ? Kind.CASHIER : Kind.LOUNGE;
    }

    @Override
    int height(int storey, FloorPlan.Room room) {
        return switch (kind(room)) {
            case BACK_ROOM -> 3;
            case CASHIER, LOUNGE -> 5;
            case PROMENADE -> 7;
            default -> 6 + room.roll(4, 3);
        };
    }

    @Override
    BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z) {
        if (kind(room) == Kind.BACK_ROOM) return state(ModBlocks.OFFICE_WALL);
        return state(height <= 1 ? HOTEL_WAINSCOT : height == height(0, room) ? HOTEL_WAINSCOT : CASINO_WALL);
    }

    @Override
    BlockState floor(Cell cell) {
        return state(switch (kind(cell.room)) {
            case BACK_ROOM -> ModBlocks.OFFICE_CARPET;
            case PROMENADE, BAR -> cell.edge() == 0 ? WALNUT_FLOOR : HOTEL_MARBLE;
            case CASHIER -> HOTEL_CARPET;
            default -> CASINO_CARPET;
        });
    }

    @Override
    BlockState ceiling(Cell cell) {
        if (kind(cell.room) == Kind.BACK_ROOM) return state(ModBlocks.DROP_CEILING_TILE);
        return state(Math.floorMod(cell.x, 5) == 0 || Math.floorMod(cell.z, 5) == 0 ? HOTEL_WAINSCOT : GILDED_CEILING);
    }

    @Override
    Block filler() {
        return CASINO_WALL;
    }

    @Override
    BlockState threshold(int storey) {
        return state(HOTEL_MARBLE);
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
    BlockState frame() {
        return state(HOTEL_WAINSCOT);
    }

    @Override
    void light(BlockState[] column, Cell cell) {}

    // ------------------------------------------------------------------ furniture

    @Override
    void dress(BlockState[] column, Cell cell) {
        Kind kind = kind(cell.room);
        lights(column, cell, kind);
        switch (kind) {
            case PROMENADE -> {
                if (!cell.clear && cell.edge() == 0 && cell.along() % 8 == 4) column[cell.stand] = state(ModBlocks.PLANTER);
                if (!cell.clear && cell.edge() == 1 && cell.along() % 13 == 6) column[cell.stand] = axis(VELVET_ROPE, cell.inwards().getAxis() == Direction.Axis.Z);
            }
            case SLOTS -> slots(column, cell);
            case TABLES -> tables(column, cell);
            case BAR -> bar(column, cell);
            case CASHIER -> cashier(column, cell);
            case LOUNGE -> lounge(column, cell);
            case BACK_ROOM -> backRoom(column, cell);
        }
    }

    private void lights(BlockState[] column, Cell cell, Kind kind) {
        int x = Math.floorMod(cell.dx(), 6), z = Math.floorMod(cell.dz(), 6);
        if (kind == Kind.BACK_ROOM) {
            if (cell.edge() > 0 && x == 0 && z == 0) column[cell.ceiling - 1] = axis(ModBlocks.RECESSED_LIGHT, true);
            return;
        }
        if (cell.edge() >= 1 && x == 0 && z == 0) {
            // Large halls hang theirs lower. Most of the glow comes from the machines.
            int drop = cell.ceiling - cell.stand > 7 ? 2 : 1;
            if (drop == 2) column[cell.ceiling - 1] = state(Blocks.IRON_CHAIN);
            column[cell.ceiling - drop] = state(HOTEL_CHANDELIER);
        }
        if (cell.edge() == 0 && !cell.isCorner() && !cell.isByDoor() && cell.along() % 6 == 2) column[cell.stand + 2] = facing(WALL_SCONCE, cell.inwards());
    }

    /** Islands of machines, back to back. The islands run the long way, and not every hall has the same gaps. */
    private void slots(BlockState[] column, Cell cell) {
        if (cell.clear) return;
        boolean alongX = cell.room.width() >= cell.room.depth();
        int run = alongX ? cell.dx() : cell.dz(), row = alongX ? cell.dz() : cell.dx();
        int length = 6 + cell.room.roll(6, 4), pitch = 5 + cell.room.roll(7, 2);
        int r = Math.floorMod(row, pitch), k = Math.floorMod(run + (Math.floorDiv(row, pitch) & 1) * 3, length + 3);
        if (cell.edge() == 0) {
            if (cell.along() % 2 == 0 && !cell.isCorner() && cell.roll(330, 100) < 50 && !cell.isByDoor()) column[cell.stand] = facing(SLOT_MACHINE, cell.inwards());
            return;
        }
        if (cell.edge() < 2 || k >= length) return;
        if (r == 2 || r == 3) {
            column[cell.stand] = facing(SLOT_MACHINE, alongX ? r == 2 ? Direction.NORTH : Direction.SOUTH : r == 2 ? Direction.WEST : Direction.EAST);
        } else if ((r == 1 || r == 4 && pitch > 5) && k % 2 == 0 && cell.edge() > 2) {
            column[cell.stand] = state(BAR_STOOL);
        }
    }

    /** What stands at a place in a hall of tables: 0 nothing, 1 roulette, 2 blackjack, 3 the dealer, 4 a stool. */
    private int table(Cell cell) {
        if (cell.edge() < 2) return 0;
        int x = Math.floorMod(cell.dx() + 3, 7), z = Math.floorMod(cell.dz() + 3, 7);
        int which = of(Math.floorDiv(cell.dx() + 3, 7) + cell.room.hash, Math.floorDiv(cell.dz() + 3, 7), 331) % 10;
        if (which > 7) return 0;
        boolean roulette = which < 3;
        if (x == 3 && z == 5) return roulette ? 1 : 2;
        if (x == 3 && z == 4) return 3;
        if (z == 6 && (x == 2 || x == 4) && !roulette) return 4;
        return 0;
    }

    private void tables(BlockState[] column, Cell cell) {
        if (cell.clear) return;
        switch (table(cell)) {
            // The wheel of a roulette table is one block to the left, as its dealer sees it.
            case 1 -> column[cell.stand] = facing(ROULETTE_TABLE, Direction.SOUTH);
            case 2 -> column[cell.stand] = facing(BLACKJACK_TABLE, Direction.NORTH);
            case 4 -> column[cell.stand] = state(BAR_STOOL);
            default -> {
                if (cell.edge() == 1 && cell.along() % 4 != 0 && cell.room.roll(8, 2) == 0) column[cell.stand] = axis(VELVET_ROPE, cell.inwards().getAxis() == Direction.Axis.Z);
            }
        }
    }

    /** An island of a counter with bottles in the middle of it. */
    private void bar(BlockState[] column, Cell cell) {
        if (cell.clear) return;
        int dx = Math.abs(cell.dx() - cell.room.width() / 4), dz = Math.abs(cell.dz() - 1);
        int reach = Math.min(5, cell.room.width() / 4 - 1);
        if (cell.edge() < 2) {
            if (cell.edge() == 0 && cell.along() % 5 == 2) column[cell.stand] = facing(VELVET_ARMCHAIR, cell.inwards());
            return;
        }
        if (dx == reach && dz <= 2 || dz == 2 && dx <= reach) {
            // There is a gap for whoever works here.
            if (dx != 0 || cell.dz() < 1) column[cell.stand] = state(ModBlocks.TRADE_COUNTER);
        } else if (dz == 0 && dx <= reach - 2) {
            fill(column, cell.stand, cell.stand + 2, facing(ModBlocks.MEDICINE_SHELF, Direction.SOUTH));
        } else if ((dx == reach + 1 && dz <= 1 || dz == 3 && dx < reach) && (cell.lx + cell.lz) % 2 == 0) {
            column[cell.stand] = state(BAR_STOOL);
        } else if (cell.edge() >= 3 && dx > reach + 2 && Math.floorMod(cell.lx, 4) == 0 && Math.floorMod(cell.lz, 4) == 0) {
            column[cell.stand] = state(ModBlocks.LONG_TABLE);
        }
    }

    /** A row of booths along the quietest wall. */
    private void cashier(BlockState[] column, Cell cell) {
        if (cell.clear) return;
        if (cell.north == 2 && Math.abs(cell.dx()) <= cell.room.width() / 2 - 1) {
            column[cell.stand] = facing(CASHIER_BOOTH, Direction.SOUTH);
        } else if (cell.north == 5 && cell.west % 4 < 2 && cell.south > 1) {
            column[cell.stand] = axis(VELVET_ROPE, true);
        } else if (cell.north > 2 && cell.edge() == 0 && cell.along() % 5 == 3) {
            column[cell.stand] = facing(VELVET_ARMCHAIR, cell.inwards());
        } else if (cell.north == 0 && cell.roll(332, 4) == 0) {
            column[cell.stand] = facing(ModBlocks.STEEL_LOCKER, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, cell.roll(333, 2) == 0);
        }
    }

    private void lounge(BlockState[] column, Cell cell) {
        if (cell.clear) return;
        if (cell.edge() == 0) {
            if (cell.along() % 4 == 2) column[cell.stand] = facing(VELVET_ARMCHAIR, cell.inwards());
            else if (cell.along() % 8 == 4) column[cell.stand + 1] = facing(HOTEL_PAINTING, cell.inwards());
        } else if (cell.edge() >= 2 && Math.floorMod(cell.dx() + 2, 5) == 0 && Math.floorMod(cell.dz() + 2, 4) == 0) {
            column[cell.stand] = cell.roll(334, 3) == 0 ? state(MAHJONG_TABLE) : state(ModBlocks.LONG_TABLE);
        }
    }

    private void backRoom(BlockState[] column, Cell cell) {
        if (cell.clear || cell.edge() != 0) return;
        int roll = cell.roll(335, 100);
        Direction in = cell.inwards();
        if (roll < 14) column[cell.stand] = facing(ModBlocks.STEEL_LOCKER, in).setValue(SearchableBlock.SEARCHED, roll < 6);
        else if (roll < 24) column[cell.stand] = facing(ModBlocks.SUPPLY_CRATE, in).setValue(SearchableBlock.SEARCHED, roll < 17);
        else if (roll < 34) column[cell.stand] = facing(ModBlocks.OFFICE_DESK, in);
        else if (roll < 42) column[cell.stand] = facing(SLOT_MACHINE, in);
        else if (roll < 50) column[cell.stand] = facing(ModBlocks.FILING_CABINET, in).setValue(SearchableBlock.SEARCHED, roll < 46);
    }

    // ------------------------------------------------------------------ staff

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        FloorPlan plan = plans[0];
        for (int x = chunkX << 4; x < (chunkX << 4) + 16; x++) {
            for (int z = chunkZ << 4; z < (chunkZ << 4) + 16; z++) {
                int lx = plan.local(x), lz = plan.local(z);
                FloorPlan.Tile tile = plan.at(x, z);
                FloorPlan.Room room = tile.room(lx, lz);
                if (room == null || tile.isClear(lx, lz) || isDoorstep(x, z, floorY(0) + 1, 3)) continue;
                Cell cell = new Cell();
                cell.room = room;
                cell.lx = lx;
                cell.lz = lz;
                cell.west = lx - room.x0;
                cell.east = room.x1 - lx;
                cell.north = lz - room.z0;
                cell.south = room.z1 - lz;
                Kind kind = kind(room);
                boolean dealer = kind == Kind.TABLES && table(cell) == 3 && !tile.isClear(lx, Math.min(lz + 1, room.z1));
                boolean cashier = kind == Kind.CASHIER && cell.north == 1 && cell.dx() == 2;
                if (dealer || cashier) found.add(new Resident(ModEntities.CROUPIER, x, floorY(0) + room.floor + 1, z, 0.0F));
                else if (kind != Kind.BACK_ROOM && kind != Kind.CASHIER && cell.edge() == 1 && percent(x, z, 336, 1)) {
                    found.add(new Resident(ModEntities.FACELING, x, floorY(0) + room.floor + 1, z, of(x, z, 337) % 360));
                }
            }
        }
        return found;
    }

    static @Nullable Kind at(FloorPlan.@Nullable Room room) {
        return room == null ? null : kind(room);
    }
}
