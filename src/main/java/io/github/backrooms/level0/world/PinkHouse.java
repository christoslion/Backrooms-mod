package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.block.GlowBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.jspecify.annotations.Nullable;

/**
 * Level 974: one pink house, two storeys, a lot of plush animals, and somebody who likes visitors. There is nothing outside. The light
 * in the windows comes from right behind the glass.
 */
final class PinkHouse extends Realm {
    /** Where it is, along x. The one at 0 is from before 0.10.2, and stays the way people have left it. */
    static final int MIDDLE = 1024;
    private static final int FLOOR = 24, STOREY = 6, HALF_U = 12, HALF_V = 9;

    /*
     * # wall  W window  D door  . floor  r rug  s sofa (faces north)  n armchair (faces south)  t table  l lamp on a table
     * C computer on a desk  c chair (faces north)  F fridge  K counter  S sink  O oven  P pantry shelf  B bed (head to the north)
     * p plush animal  h shelf full of them  b bath  U stairs (up to the east)  _ hole above the stairs  m mirror  w wardrobe  q plant  k cake
     */
    private static final String[] GROUND = {
        "####WWWW#####WWWW####WW##",
        "#hhq....p..#KSKOKKF#b.S.#",
        "#h.........#......F#b...#",
        "W..rrrrr...#......P#....#",
        "W..rntnr...D......P#...m#",
        "W..rrtrr...#..tk..##D####",
        "W..rrsrr...#..tt........W",
        "W..rrrrr...#..........p.W",
        "#p.........##D###.......#",
        "#......................q#",
        "##D####..............####",
        "#.....#.....UUUUUUU.....#",
        "W..C..#.....UUUUUUU....p#",
        "W..c..#.................W",
        "#l....#..rrrrr..........W",
        "#h....D..rrrrr..sssn....#",
        "#hhh..#..rrrrr..rrr....q#",
        "#q....#..rrrrr..p.....hh#",
        "####WWW####WWWW##WWWW####"
    };
    private static final String[] UPPER = {
        "####WWWW#####WWWW####WW##",
        "#B.l...w#hhhhhhhhh#b.b.S#",
        "#.......#........p#b.b..#",
        "W.rrrr..#..rrrrr..#.....#",
        "W.rrrr..D..rrprr..D....m#",
        "W.rrrr..#..rrrrr..#######",
        "#p.....p#........h#l.B.w#",
        "#hh....w#hh......h#.....W",
        "####D####..####D###.rrr.W",
        "#..................Drrr.#",
        "#..qq..............#rrr.#",
        "#......p....______.#...p#",
        "W...........______.#p...#",
        "W..................######",
        "#..rrrrrr..............q#",
        "#h.rrnnrr..qq....p......W",
        "#h.rrrrrr..........rrr..W",
        "#hh..p........hhh..rrr.p#",
        "####WWWW#####WWWW####WW##"
    };
    private static final Block[] PLUSHES = {PLUSH_CAT, PLUSH_BUNNY, PLUSH_BEAR};

    PinkHouse(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.KITTYS_HOUSE, seed, features, placement);
        sites().onlyPins(Sites.Kind.values());
    }

    @Override
    BlockState frame() {
        return state(KITTY_WALLPAPER);
    }

    private BlockState plush(int x, int z, Direction facing) {
        return facing(PLUSHES[of(x, z, 840) % 3], facing);
    }

    @Override
    void paint(BlockState[] column, int worldX, int z) {
        int x = worldX - MIDDLE;
        fill(column, 0, column.length, state(Blocks.CONCRETE.pink()));
        column[0] = column[column.length - 1] = BEDROCK;
        if (Math.abs(x) <= HALF_U && Math.abs(z) <= HALF_V) {
            house(column, x, z);
            return;
        }
        // Daylight, or something like it, behind every window.
        int ix = Math.clamp(x, -HALF_U, HALF_U), iz = Math.clamp(z, -HALF_V, HALF_V);
        if (Math.abs(x - ix) + Math.abs(z - iz) != 1) return;
        if (at(GROUND, ix, iz) == 'W') fill(column, FLOOR + 2, FLOOR + 4, state(Blocks.PEARLESCENT_FROGLIGHT));
        if (at(UPPER, ix, iz) == 'W') fill(column, FLOOR + STOREY + 2, FLOOR + STOREY + 4, state(Blocks.PEARLESCENT_FROGLIGHT));
    }

    private static char at(String[] plan, int x, int z) {
        int u = x + HALF_U, v = z + HALF_V;
        return u < 0 || v < 0 || u > HALF_U * 2 || v > HALF_V * 2 ? ' ' : plan[v].charAt(u);
    }

    private void house(BlockState[] column, int x, int z) {
        storey(column, x, z, GROUND, FLOOR);
        storey(column, x, z, UPPER, FLOOR + STOREY);
        // The stairs, over both.
        if (at(GROUND, x, z) == 'U') {
            int step = x + HALF_U - 12, y = FLOOR + 1 + step;
            fill(column, FLOOR + 1, y, state(KITTY_WALLPAPER));
            if (step < STOREY) column[y] = facing(Blocks.CHERRY_STAIRS, Direction.EAST);
            fill(column, y + 1, Math.max(y + 2, FLOOR + STOREY + 3), AIR);
        }
    }

    private void storey(BlockState[] column, int x, int z, String[] plan, int floor) {
        char c = at(plan, x, z);
        int y = floor + 1, roof = floor + STOREY;
        boolean outer = Math.abs(x) == HALF_U || Math.abs(z) == HALF_V, tiled = floor == FLOOR ? z < -3 && x > -1 : z < -4 && x > 5;
        column[floor] = state(c == 'r' || c == 'n' && floor > FLOOR ? PINK_RUG : tiled ? CHECKER_TILE : Blocks.CHERRY_PLANKS);
        fill(column, y, roof, AIR);
        column[roof] = state(Blocks.CONCRETE.white());
        switch (c) {
            case '#' -> fill(column, y, roof, state(outer ? Blocks.CONCRETE.pink() : KITTY_WALLPAPER));
            case 'W' -> {
                fill(column, y, roof, state(Blocks.CONCRETE.pink()));
                fill(column, y + 1, y + 3, state(Blocks.STAINED_GLASS.pink()));
            }
            case 'D' -> fill(column, y + 3, roof, state(outer ? Blocks.CONCRETE.pink() : KITTY_WALLPAPER));
            case '_' -> column[floor] = AIR;
            case 's' -> column[y] = facing(SOFA, Direction.NORTH);
            case 'n' -> column[y] = facing(SOFA, Direction.SOUTH);
            case 't' -> column[y] = state(ModBlocks.LONG_TABLE);
            case 'k' -> {
                column[y] = state(ModBlocks.LONG_TABLE);
                column[y + 1] = state(Blocks.CAKE);
            }
            case 'l' -> {
                column[y] = state(ModBlocks.LONG_TABLE);
                column[y + 1] = facing(WARM_DESK_LAMP, Direction.SOUTH);
            }
            case 'C' -> {
                column[y] = state(ModBlocks.LONG_TABLE);
                column[y + 1] = facing(PINK_COMPUTER, Direction.SOUTH);
            }
            case 'c' -> column[y] = facing(ModBlocks.OFFICE_CHAIR, Direction.NORTH);
            case 'F' -> column[y] = facing(FRIDGE, Direction.WEST).setValue(SearchableBlock.SEARCHED, false);
            case 'P' -> fill(column, y, y + 2, facing(PANTRY_SHELF, Direction.WEST).setValue(SearchableBlock.SEARCHED, false));
            case 'K' -> column[y] = facing(KITCHEN_COUNTER, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, of(x, z, 843) % 2 == 0);
            case 'O' -> column[y] = facing(Blocks.SMOKER, Direction.SOUTH);
            case 'S' -> column[y] = facing(PINK_SINK, Direction.SOUTH);
            case 'B' -> column[y] = facing(HOTEL_BED, Direction.SOUTH);
            case 'b' -> column[y] = Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3);
            case 'w' -> column[y] = facing(WARDROBE, Direction.WEST).setValue(SearchableBlock.SEARCHED, false);
            case 'q' -> column[y] = state(ModBlocks.PLANTER);
            case 'm' -> column[y + 1] = facing(FRAMED_PHOTO, Direction.WEST);
            case 'p' -> column[y] = plush(x, z, SIDES[of(x, z, 842) % 4]);
            case 'h' -> {
                Direction out = z < -HALF_V + 2 ? Direction.SOUTH : z > HALF_V - 3 ? Direction.NORTH : x < 0 ? Direction.EAST : Direction.WEST;
                column[y] = state(Blocks.CHERRY_SLAB).setValue(BlockStateProperties.SLAB_TYPE, net.minecraft.world.level.block.state.properties.SlabType.DOUBLE);
                column[y + 1] = plush(x, z, out);
                column[y + 2] = state(Blocks.CHERRY_SLAB);
                column[y + 3] = plush(z, x, out);
            }
            default -> {}
        }
        // Lamps in the middle of things, wherever there is a ceiling.
        if (!outer && Math.floorMod(x, 5) == 1 && Math.floorMod(z, 4) == 1 && column[roof - 1].isAir()) column[roof - 1] = axis(ModBlocks.RECESSED_LIGHT, true);
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        return new Door(MIDDLE - 8, FLOOR + STOREY + 1, -3, Direction.SOUTH, exit);
    }

    /** In a bedroom upstairs. */
    @Override
    public Spot arrival(int x, int z) {
        return new Spot(MIDDLE - 8, FLOOR + STOREY + 1, -4);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        return null;
    }

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
// In the corridor outside the bedroom.
        int x = MIDDLE - 3, z = 2;
        return chunkX == x >> 4 && chunkZ == z >> 4 ? List.of(new Resident(ModEntities.KITTY, x, FLOOR + STOREY + 1, z, 180.0F)) : List.of();
    }
}
