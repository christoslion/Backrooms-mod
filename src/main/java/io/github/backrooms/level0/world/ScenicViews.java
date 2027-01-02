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
 * Level 5.2, Scenic Views: the outside of the hotel. Thin buildings without an end or a ground floor face each other across
 * a drop, with a walkway on every storey and stairs here and there. Every part was built by somebody with other taste.
 */
final class ScenicViews extends Realm {
    /** From one building to the next, and how deep a building is, without its walkways. */
    private static final int PERIOD = 60, DEPTH = 16, WALK = 4;
    private static final int STOREY = 6, LOWEST = 16, STOREYS = 14;
    /** One stairwell in every stretch of this many blocks. */
    private static final int STRETCH = 44, STAIRWELL = 11;
    private static final int REGION = 96;

    private record Look(Block wall, Block floor, Block accent, Block stairs) {}

    private static final Look[] LOOKS = {
            new Look(FACADE_PLASTER, WALNUT_FLOOR, HOTEL_WAINSCOT, Blocks.DARK_OAK_STAIRS),
            new Look(ModBlocks.BRUTALIST_CONCRETE, ModBlocks.CATWALK_GRATE, ModBlocks.CORRUGATED_METAL, Blocks.STONE_STAIRS),
            new Look(ModBlocks.WHITE_BRICK, HOTEL_MARBLE, HOTEL_WALLPAPER, Blocks.QUARTZ_STAIRS),
            new Look(ModBlocks.STATION_BRICKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_LOG, Blocks.SPRUCE_STAIRS)};

    ScenicViews(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.SCENIC_VIEWS, seed, features, placement);
    }

    @Override
    boolean isVoidDeadly() {
        return true;
    }

    @Override
    BlockState frame() {
        return state(HOTEL_WAINSCOT);
    }

    private Look look(int x, int building) {
        // The border between two styles is not a straight line from top to bottom.
        return LOOKS[of(Math.floorDiv(x, REGION), building, 400) % LOOKS.length];
    }

    private int stairs(int stretch, int building, boolean south) {
        return stretch * STRETCH + 2 + of(stretch, building * 2 + (south ? 1 : 0), 401) % (STRETCH - STAIRWELL - 4);
    }

    /** Position in the stairwell of this stretch, or -1. */
    private int inStairs(int x, int building, boolean south) {
        int at = x - stairs(Math.floorDiv(x, STRETCH), building, south);
        return at >= 0 && at < STAIRWELL ? at : -1;
    }

    private int wallAt(int i, int building, int storey, boolean south) {
        return i * 9 + of(i, building * 64 + storey * 2 + (south ? 1 : 0), 402) % 5;
    }

    /** The room somebody at x is in front of: its first and last block. */
    private int[] room(int x, int building, int storey, boolean south) {
        int i = Math.floorDiv(x, 9);
        if (wallAt(i, building, storey, south) > x) i--;
        return new int[] {wallAt(i, building, storey, south), wallAt(i + 1, building, storey, south), i};
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        int building = Math.floorDiv(z + WALK, PERIOD), lz = z - building * PERIOD;
        if (lz >= DEPTH + WALK) {
            bridge(column, x, lz - DEPTH - WALK, building);
            return;
        }
        Look look = look(x, building);
        boolean south = lz >= DEPTH / 2;
        // Steps into the building, counted from its face: negative on the walkway.
        int in = south ? DEPTH - 1 - lz : lz;
        if (in >= 0) fill(column, 0, column.length, state(look.wall));
        for (int storey = 0; storey < STOREYS; storey++) {
            int y = LOWEST + storey * STOREY;
            if (in < 0) walkway(column, x, in, building, storey, south, look, y);
            else inside(column, x, in, building, storey, south, look, y);
        }
    }

    private void walkway(BlockState[] column, int x, int in, int building, int storey, boolean south, Look look, int y) {
        int segment = Math.floorDiv(x, 12), roll = of(segment, building * 64 + storey * 2 + (south ? 1 : 0), 403) % 100;
        boolean broken = roll < 7, edge = in == -WALK;
        if (broken && in < -2) return;
        column[y] = state(edge ? look.accent : look.floor);
        int s = Math.floorMod(x, 12);
        if (edge) {
            column[y + 1] = s == 0 ? state(look.accent) : axis(BALCONY_RAILING, true);
            if (s == 0) fill(column, y + 1, y + STOREY, state(look.accent));
        } else if (!broken && in == -3 && s == 6 && roll < 45) {
            column[y + 1] = state(roll < 25 ? ModBlocks.PLANTER : ModBlocks.LONG_TABLE);
        }
        // Poles that go on for ever, close to the wall.
        if (in == -1 && of(x, building * 2 + (south ? 1 : 0), 404) % 90 == 0) fill(column, 0, column.length, state(Blocks.IRON_CHAIN));
        // Lamps hang where two doors meet.
        int[] room = room(x, building, storey, south);
        if (in == -1 && x == room[0] && inStairs(x, building, south) < 0 && column[y + 3].isAir()) column[y + 3] = facing(WALL_SCONCE, south ? Direction.SOUTH : Direction.NORTH);
    }

    private void inside(BlockState[] column, int x, int in, int building, int storey, boolean south, Look look, int y) {
        int well = inStairs(x, building, south);
        if (well >= 0) {
            stairwell(column, well, in, storey, south, look, y);
            return;
        }
        int[] room = room(x, building, storey, south);
        int width = room[1] - room[0], middle = (room[0] + room[1]) / 2, depth = 6 + of(room[2], building * 64 + storey, 405) % 2;
        int kind = of(room[2], building * 64 + storey * 2 + (south ? 1 : 0), 406) % 100;
        boolean cut = touchesStairs(room, building, south);
        // Closed doors, for those who knock.
        boolean closed = kind < 42 || cut;
        if (in == 0) {
            if (x == middle && !closed) fill(column, y + 1, y + 3, AIR);
            else if (x != room[0] && Math.abs(x - middle) >= 2 && x != room[1] - 1 && kind % 3 > 0) fill(column, y + 2, y + 4, state(kind % 2 == 0 ? Blocks.TINTED_GLASS : Blocks.GLASS));
            return;
        }
        if (closed || x == room[0] || in > depth) return;
        fill(column, y + 1, y + 5, AIR);
        column[y] = state(kind % 4 == 0 ? HOTEL_CARPET : WALNUT_FLOOR);
        if (x == middle && in == 3) column[y + 4] = state(HOTEL_CHANDELIER);
        Direction out = south ? Direction.SOUTH : Direction.NORTH;
        int west = x - room[0] - 1, east = room[1] - 1 - x;
        if (kind < 50 || Math.abs(x - middle) < 1) return;
        if (in == depth && west == 1 && width > 6) column[y + 1] = facing(HOTEL_BED, out);
        else if (in == depth && west == 2 && width > 6) column[y + 1] = facing(NIGHTSTAND_LAMP, out);
        else if (in == depth && east == 0) column[y + 1] = facing(WARDROBE, out).setValue(SearchableBlock.SEARCHED, kind % 5 < 2);
        else if (in == 2 && east == 0) column[y + 1] = facing(kind % 2 == 0 ? ModBlocks.WATER_COOLER : VELVET_ARMCHAIR, Direction.WEST);
        else if (in == 4 && west == 0 && kind > 90) column[y + 4] = state(Blocks.COBWEB);
    }

    private boolean touchesStairs(int[] room, int building, boolean south) {
        for (int x = room[0]; x <= room[1]; x++) {
            if (inStairs(x, building, south) >= 0) return true;
        }
        return false;
    }

    /** Open towards the walkway. Flights change sides with every storey, and the last two blocks go right through the building. */
    private void stairwell(BlockState[] column, int at, int in, int storey, boolean south, Look look, int y) {
        if (at >= STAIRWELL - 2) {
            fill(column, y + 1, y + 4, AIR);
            column[y] = state(look.floor);
            if (in == DEPTH / 2 - 1 && at == STAIRWELL - 1) column[y + 3] = facing(WALL_SCONCE, Direction.WEST);
            return;
        }
        if (in > 4) return;
        int rise = at - 1, from = storey % 2 == 0 ? 1 : 3, below = storey % 2 == 0 ? 3 : 1;
        fill(column, y + 1, y + STOREY, AIR);
        // The hole that the flight from below comes up through.
        boolean hole = storey > 0 && (in == below || in == below + 1) && rise >= 3 && rise < STOREY;
        column[y] = hole ? AIR : state(look.floor);
        if ((in == from || in == from + 1) && rise >= 1 && rise <= STOREY && storey + 1 < STOREYS) {
            fill(column, y + 1, y + rise, state(look.accent));
            if (rise < STOREY) column[y + rise] = facing(look.stairs, Direction.EAST);
            else fill(column, y + 1, y + STOREY, state(look.accent));
        }
        if (hole) {
            // What is left of the flight below.
            column[y - STOREY + rise] = facing(look.stairs, Direction.EAST);
        }
        if (in == 0 && at == 0) column[y + 3] = facing(WALL_SCONCE, Direction.EAST);
    }

    /** Somebody was brave enough to build these. */
    private void bridge(BlockState[] column, int x, int out, int building) {
        int stretch = Math.floorDiv(x, 168), at = stretch * 168 + 10 + of(stretch, building, 407) % 140, storey = 3 + of(stretch, building, 408) % (STOREYS - 6);
        int across = x - at, y = LOWEST + storey * STOREY;
        // It sags.
        double t = (out + 0.5) / (PERIOD - DEPTH - WALK * 2);
        y -= (int) Math.round(Math.sin(t * Math.PI) * 4.0);
        if (Math.abs(across) > 1) return;
        column[y] = state(out % 7 == 3 && across == 1 ? Blocks.AIR : Blocks.SPRUCE_PLANKS);
        if (Math.abs(across) == 1) column[y + 1] = axis(BALCONY_RAILING, false);
        if (out % 9 == 4 && across == -1) column[y + 2] = state(Blocks.LANTERN);
    }

    private static int walkwayZ(int building, boolean south, int in) {
        return building * PERIOD + (south ? DEPTH - 1 - in : in);
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int z = cz * SITE + SITE / 2, building = Math.round((z - DEPTH / 2.0F) / PERIOD);
        boolean south = z > building * PERIOD + DEPTH / 2;
        int storey = 3 + of(cx, cz, 409) % (STOREYS - 6), x = cx * SITE + 4 + of(cx, cz, 410) % 8;
        for (int i = 0; i < 24; i++) {
            int px = x + (i % 2 == 0 ? i / 2 : -i / 2 - 1);
            if (inStairs(px - 2, building, south) < 0 && inStairs(px + 2, building, south) < 0 && inStairs(px, building, south) < 0 && !isBroken(px - 1, building, storey, south) && !isBroken(px + 1, building, storey, south)) {
                x = px;
                break;
            }
        }
        return new Door(x, LOWEST + storey * STOREY + 1, walkwayZ(building, south, 0), south ? Direction.SOUTH : Direction.NORTH, exit);
    }

    private boolean isBroken(int x, int building, int storey, boolean south) {
        return of(Math.floorDiv(x, 12), building * 64 + storey * 2 + (south ? 1 : 0), 403) % 100 < 7;
    }

    @Override
    Spot stand(int cx, int cz) {
        int z = cz * SITE + SITE / 2, building = Math.round((z - DEPTH / 2.0F) / PERIOD), storey = of(cx, cz, 411) % STOREYS;
        boolean south = z > building * PERIOD + DEPTH / 2;
        return new Spot(cx * SITE + 8, LOWEST + storey * STOREY + 1, walkwayZ(building, south, -2));
    }

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        int roll = of(chunkX, chunkZ, 412) % 100;
        Spot spot = stand(chunkX, chunkZ);
        if (roll < 30 && spot.z() >> 4 == chunkZ) found.add(new Resident(ModEntities.FACELING, spot.x(), spot.y(), spot.z(), roll * 12));
        return found;
    }
}
