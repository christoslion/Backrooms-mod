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

/**
 * Level Fun =): two hundred by two hundred blocks of somebody's birthday. A round hall with bouncy castles in the
 * middle, party rooms of every size around it. Whoever comes in finds no doorway back. There are two others.
 */
final class PartyRooms extends Indoor {
    /** From the middle to the outer walls. One tile of the floor plan is half of the whole level. */
    static final int HALF = 100;
    private static final int HALL = 26, RING = 32, HIGH = 23;
    private static final Block[] CASTLES = {BOUNCY_RED, BOUNCY_YELLOW, BOUNCY_BLUE}, SLIDES = {RED_SLIDE, YELLOW_SLIDE, BLUE_SLIDE}, BALLOONS = {RED_BALLOON, YELLOW_BALLOON, BLUE_BALLOON};

    enum Kind { PASSAGE, BANQUET, CAKES, BALL_PIT, CINEMA, GIFTS, EMPTY }

    PartyRooms(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.LEVEL_FUN, seed, features, placement, 20, 30, new FloorPlan.Style(HALF, 9, 4, 30, 30, 2, false, 70));
        // In opposite corners, as far from the hall as possible.
        sites().pin(-6, -6, Sites.Kind.RARE, Sublevel.SUBLIMITY);
        sites().pin(5, 5, Sites.Kind.RARE, Sublevel.LEVEL_RUN);
        sites().onlyPins(Sites.Kind.values());
    }

    static Kind kind(FloorPlan.Room room) {
        if (room.street) return Kind.PASSAGE;
        int roll = room.roll(3, 100);
        return roll < 30 ? Kind.BANQUET : roll < 46 ? Kind.CAKES : roll < 62 ? Kind.BALL_PIT : roll < 74 ? Kind.CINEMA : roll < 90 ? Kind.GIFTS : Kind.EMPTY;
    }

    @Override
    int height(int storey, FloorPlan.Room room) {
        return room.street ? 5 : 5 + room.roll(4, 4) + (room.area() > 400 ? 3 : 0);
    }

    @Override
    BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z) {
        Block stripe = CASTLES[room.roll(5, 3)];
        return state(height == 1 || height == 4 && room.roll(6, 2) == 0 ? stripe : PARTY_WALLPAPER);
    }

    @Override
    BlockState floor(Cell cell) {
        return state(cell.room.roll(7, 4) == 0 && !cell.room.street ? CHECKER_TILE : CONFETTI_CARPET);
    }

    @Override
    BlockState ceiling(Cell cell) {
        return state(Math.floorMod(cell.dx(), 6) < 2 && Math.floorMod(cell.dz(), 5) == 0 ? ModBlocks.FLUORESCENT_LIGHT : ModBlocks.DROP_CEILING_TILE);
    }

    @Override
    Block filler() {
        return PARTY_WALLPAPER;
    }

    @Override
    Block stairs(int storey) {
        return Blocks.BIRCH_STAIRS;
    }

    @Override
    BlockState railing(boolean alongX) {
        return AIR;
    }

    @Override
    BlockState frame() {
        return state(PARTY_WALLPAPER);
    }

    @Override
    void light(BlockState[] column, Cell cell) {}

    private static boolean isOutside(int x, int z) {
        return x <= -HALF || z <= -HALF || x >= HALF || z >= HALF;
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        double d = Math.hypot(x, z);
        if (isOutside(x, z)) {
            fill(column, 1, column.length - 1, state(PARTY_WALLPAPER));
            column[0] = column[column.length - 1] = BEDROCK;
            return;
        }
        super.paint(column, x, z);
        if (d < RING) hall(column, x, z, d);
    }

    /** The big top: castles one can really jump on, a gallery, and slides down from it. */
    private void hall(BlockState[] column, int x, int z, double d) {
        int base = floorY(0), stand = base + 1;
        double angle = Math.atan2(z, x) / (Math.PI * 2.0) + 0.5;
        if (d >= HALL + 1) {
            // A way around it, so that every door of the hall leads somewhere.
            column[base] = state(CONFETTI_CARPET);
            for (int y = base - 1; y > 0 && column[y].isAir(); y--) column[y] = state(PARTY_WALLPAPER);
            fill(column, stand, stand + 6, AIR);
            column[stand + 6] = state(Math.floorMod(x + z, 9) == 0 ? ModBlocks.FLUORESCENT_LIGHT : ModBlocks.DROP_CEILING_TILE);
            return;
        }
        boolean opening = Math.abs(angle * 8.0 - Math.round(angle * 8.0)) < 0.13;
        if (d >= HALL) {
            fill(column, base, stand + HIGH, state(PARTY_WALLPAPER));
            column[stand + 7] = column[stand + 14] = state(CASTLES[(int) (angle * 24.0) % 3]);
            if (opening) {
                column[base] = state(CONFETTI_CARPET);
                fill(column, stand, stand + 4, AIR);
            }
            return;
        }
        fill(column, base - 1, base + 1, state(CONFETTI_CARPET));
        fill(column, stand, stand + HIGH, AIR);
        // A tent roof in stripes, higher in the middle.
        int roof = stand + HIGH - (int) (d / 4.0);
        fill(column, roof, stand + HIGH + 1, state(CASTLES[(int) (angle * 24.0) % 3]));
        if (Math.floorMod(x, 7) == 0 && Math.floorMod(z, 7) == 0) column[roof] = state(ModBlocks.FLUORESCENT_LIGHT);
        // Four castles, turned against each other.
        for (int k = 0; k < 4; k++) {
            int cx = k % 2 == 0 ? -11 : 11, cz = k / 2 == 0 ? -10 : 11;
            castle(column, x - cx, z - cz, stand, k);
        }
        if (d > HALL - 4 && !opening) {
            int up = stand + 8;
            column[up] = state(Blocks.BIRCH_PLANKS);
            if (d < HALL - 3) column[up + 1] = axis(BUNTING, Math.abs(z) > Math.abs(x));
        } else if (d > HALL - 4) {
            column[stand + 8] = state(Blocks.BIRCH_PLANKS);
        }
        // Ladders up to the gallery, and a slide back down, on each axis.
        if (x == 0 && z == HALL - 2 || x == 0 && z == -HALL + 2) {
            for (int y = stand; y <= stand + 8; y++) column[y] = facing(Blocks.LADDER, z > 0 ? Direction.NORTH : Direction.SOUTH);
        }
        if (x == 0 && (z == HALL - 1 || z == -HALL + 1)) fill(column, stand, stand + 8, state(Blocks.BIRCH_PLANKS));
        int s = HALL - 5 - Math.abs(z);
        if (Math.abs(x) == 4 && s >= 0 && s < 9) {
            fill(column, stand, stand + 8 - s, state(CASTLES[1]));
            column[stand + 8 - s] = facing(SLIDES[x > 0 ? 0 : 2], z > 0 ? Direction.NORTH : Direction.SOUTH);
        }
        if (d < 3.0) {
            fill(column, stand, stand + 1, state(CASTLES[2]));
            if (x == 0 && z == 0) column[stand + 1] = state(PARTY_CAKE);
        }
    }

    /** Thirteen by eleven blocks: a floor that bounces, towers in the corners, and a low wall with a way in. */
    private void castle(BlockState[] column, int dx, int dz, int stand, int k) {
        int ax = Math.abs(dx), az = Math.abs(dz);
        if (ax > 6 || az > 5) return;
        fill(column, stand, stand + 1, state(CASTLES[k % 3]));
        boolean corner = ax >= 5 && az >= 4, edge = ax == 6 || az == 5;
        if (corner) {
            fill(column, stand + 1, stand + 6, state(CASTLES[(k + 1) % 3]));
            if (ax == 6 && az == 5) column[stand + 6] = state(CASTLES[(k + 2) % 3]);
        } else if (edge && !(az == 5 && ax < 2)) {
            fill(column, stand + 1, stand + 3, state(CASTLES[(k + 1) % 3]));
            if (Math.floorMod(dx + dz, 2) == 0) column[stand + 3] = state(CASTLES[(k + 1) % 3]);
        }
    }

    @Override
    void dress(BlockState[] column, Cell cell) {
        FloorPlan.Room room = cell.room;
        int dx = cell.dx(), dz = cell.dz(), edge = cell.edge(), high = cell.ceiling - cell.stand;
        boolean far = Math.hypot(cell.x, cell.z) > RING + 1;
        if (!far) return;
        if (edge == 0 && !cell.isCorner() && !cell.isByDoor() && high > 4) column[cell.stand + 3] = axis(BUNTING, cell.inwards().getAxis() == Direction.Axis.Z);
        // Balloons that have come loose.
        if (cell.roll(810, 60) == 0) column[cell.ceiling - 1] = state(BALLOONS[cell.roll(811, 3)]);
        if (cell.clear) return;
        switch (kind(room)) {
            case PASSAGE -> {
                if (edge == 0 && cell.roll(812, 9) == 0) column[cell.stand] = state(BALLOONS[cell.roll(811, 3)]);
            }
            case BANQUET -> {
                // Long tables, laid for children. Nobody has touched anything.
                boolean alongX = room.width() > room.depth();
                int row = Math.floorMod(alongX ? dz : dx, 5), run = alongX ? dx : dz;
                if (edge < 1 || Math.abs(run) > (alongX ? room.width() : room.depth()) / 2 - 3) return;
                if (row == 2) {
                    column[cell.stand] = state(ModBlocks.LONG_TABLE);
                    if (Math.floorMod(run, 7) == 3) column[cell.stand + 1] = state(PARTY_CAKE);
                } else if ((row == 1 || row == 3) && Math.floorMod(run, 2) == 0) {
                    column[cell.stand] = facing(DINER_SEAT, alongX ? row == 1 ? Direction.SOUTH : Direction.NORTH : row == 1 ? Direction.EAST : Direction.WEST);
                }
            }
            case CAKES -> {
                if (edge == 1 && cell.along() % 3 == 0) column[cell.stand] = state(ModBlocks.LONG_TABLE);
                if (edge == 1 && cell.along() % 6 == 0) column[cell.stand + 1] = state(PARTY_CAKE);
                if (edge > 2 && cell.roll(813, 11) == 0) column[cell.stand] = state(BALLOONS[cell.roll(811, 3)]);
            }
            case BALL_PIT -> {
                if (edge == 1) {
                    column[cell.stand] = state(CASTLES[room.roll(8, 3)]);
                } else if (edge > 1) {
                    column[cell.floor] = state(CASTLES[cell.roll(814, 3)]);
                    if (edge > 3 && edge < 6 && cell.roll(815, 5) == 0) fill(column, cell.stand, cell.stand + 1 + cell.roll(816, 3), state(CASTLES[cell.roll(814, 3)]));
                }
            }
            case CINEMA -> {
                if (cell.north == 0 && Math.abs(dx) < room.width() / 2 - 1) fill(column, cell.stand + 1, Math.min(cell.ceiling, cell.stand + 4), state(ModBlocks.PAINTED_WALL));
                else if (cell.north > 2 && cell.north % 2 == 0 && cell.west > 0 && cell.east > 0) column[cell.stand] = facing(VELVET_ARMCHAIR, Direction.NORTH);
            }
            case GIFTS -> {
                if (edge > 0 && cell.roll(817, 22) == 0) column[cell.stand] = facing(ModBlocks.SUPPLY_CRATE, SIDES[cell.roll(818, 4)]).setValue(SearchableBlock.SEARCHED, cell.roll(819, 100) < 60);
                else if (edge > 0 && cell.roll(820, 7) == 0) fill(column, cell.stand, cell.stand + 1 + cell.roll(821, 2), state(new Block[] {Blocks.WOOL.red(), Blocks.WOOL.lime(), Blocks.WOOL.purple(), Blocks.WOOL.cyan()}[cell.roll(822, 4)]));
            }
            case EMPTY -> {
                // One chair, one balloon. Somebody is late.
                if (dx == 2 && dz == 1) column[cell.stand] = facing(ModBlocks.OFFICE_CHAIR, Direction.WEST);
                if (dx == 3 && dz == 1) column[cell.stand] = state(RED_BALLOON);
            }
        }
    }

    /** Right in the middle of it all. */
    @Override
    public Spot arrival(int x, int z) {
        return new Spot(0, floorY(0) + 1, 6);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        return isOutside(x, z) || Math.hypot(x, z) < RING + 8 ? null : super.stand(cx, cz);
    }

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        Spot spot = stand(chunkX, chunkZ);
        if (spot != null && spot.x() >> 4 == chunkX && spot.z() >> 4 == chunkZ && of(chunkX, chunkZ, 823) % 100 < 42) found.add(new Resident(ModEntities.PARTYGOER, spot.x(), spot.y(), spot.z(), of(chunkX, chunkZ, 824) % 360));
        return found;
    }
}
