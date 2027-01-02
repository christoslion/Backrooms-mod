package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Level 6.2, the Neon Maze. An ordinary maze that has been bent, until no wall is straight and no floor level. */
final class NeonMaze extends Realm {
    private static final int CELL = 11, FLOOR = 28, TOP = 62;
    private static final double WALL = 2.6, BEND = 9.0;
    private final Labyrinth maze = new Labyrinth(this, 520, 26);

    NeonMaze(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.NEON_MAZE, seed, features, placement);
    }

    @Override
    BlockState frame() {
        return state(VANTABLACK);
    }

    private double bentX(int x, int z) {
        return x + (Noise.smooth(this, x, z, 34, 521) - 0.5) * BEND * 2.0;
    }

    private double bentZ(int x, int z) {
        return z + (Noise.smooth(this, x, z, 34, 522) - 0.5) * BEND * 2.0;
    }

    private boolean isWall(int x, int z) {
        double u = bentX(x, z), v = bentZ(x, z);
        int cx = (int) Math.floor(u / CELL), cz = (int) Math.floor(v / CELL);
        double fu = u - cx * CELL, fv = v - cz * CELL;
        boolean west = fu < WALL, north = fv < WALL;
        if (west && north) {
            // A pillar where four cells meet, unless all the walls around it are gone.
            return !maze.westOpen(cx, cz) || !maze.northOpen(cx, cz) || !maze.westOpen(cx, cz - 1) || !maze.northOpen(cx - 1, cz);
        }
        return west && !maze.westOpen(cx, cz) || north && !maze.northOpen(cx, cz);
    }

    private int floor(int x, int z) {
        return FLOOR + (int) Math.round(Noise.smooth(this, x, z, 46, 523) * 16.0);
    }

    private int height(int x, int z) {
        return 4 + (int) Math.round(Noise.smooth(this, x, z, 27, 524) * 7.0);
    }

    /** Large areas of one colour, which fade into the next. */
    private Block neon(int x, int z) {
        double hue = Noise.smooth(this, x, z, 70, 525) + (of(x >> 2, z >> 2, 526) % 100 - 50) * 0.0012;
        return hue < 0.38 ? CYAN_NEON : hue < 0.62 ? VIOLET_NEON : PINK_NEON;
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        column[0] = BEDROCK;
        fill(column, 1, TOP + 1, state(VANTABLACK));
        column[TOP + 1] = BEDROCK;
        int y = floor(x, z), high = height(x, z);
        if (isWall(x, z)) {
            boolean edge = !isWall(x - 1, z) || !isWall(x + 1, z) || !isWall(x, z - 1) || !isWall(x, z + 1);
            if (edge && of((int) Math.floor(bentX(x, z) / CELL), (int) Math.floor(bentZ(x, z) / CELL), 527) % 10 < 8) {
                column[y + 1 + of(Math.floorDiv(x, 40), Math.floorDiv(z, 40), 528) % 3] = state(neon(x, z));
            }
            return;
        }
        fill(column, y + 1, y + 1 + high, AIR);
        double u = bentX(x, z), v = bentZ(x, z);
        int cx = (int) Math.floor(u / CELL), cz = (int) Math.floor(v / CELL);
        double du = u - cx * CELL - (CELL + WALL) / 2.0, dv = v - cz * CELL - (CELL + WALL) / 2.0;
        int kind = of(cx, cz, 529) % 100;
        // The trail: a line in the floor through every cell that has one.
        if (kind < 46 && Math.abs(kind % 2 == 0 ? du : dv) < 0.5) column[y] = state(neon(x, z));
        else if (kind > 88 && Math.abs(Math.hypot(du, dv) - 2.6) < 0.5) column[y + high + 1] = state(neon(x, z));
        else if (kind == 50 || kind == 51) {
            if (Math.abs(du - 2.5) < 0.5 && Math.abs(dv - 2.5) < 0.5) column[y + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, false);
        } else if (kind > 51 && kind < 58 && Math.max(Math.abs(du), Math.abs(dv)) < 0.8) {
            fill(column, y + 1, y + 1 + high, state(Math.floorMod(x + z, 2) == 0 ? neon(x, z) : VANTABLACK));
        }
    }

    /** The middle of a cell, as a position in the world. Bending is gentle, so a few steps towards it are enough. */
    private int[] middle(int x, int z) {
        double wantU = Math.floor(bentX(x, z) / CELL) * CELL + (CELL + WALL) / 2.0, wantV = Math.floor(bentZ(x, z) / CELL) * CELL + (CELL + WALL) / 2.0;
        for (int i = 0; i < 12; i++) {
            x += (int) Math.round(wantU - bentX(x, z));
            z += (int) Math.round(wantV - bentZ(x, z));
        }
        return new int[] {x, z};
    }

    private boolean isPillar(int x, int z) {
        int kind = of((int) Math.floor(bentX(x, z) / CELL), (int) Math.floor(bentZ(x, z) / CELL), 529) % 100;
        return kind > 51 && kind < 58;
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int[] at = middle(cx * SITE + 8, cz * SITE + 8);
        Direction side = SIDES[of(cx, cz, 530) % 4];
        for (int i = 0; i < 4; i++) {
            Direction way = SIDES[(side.ordinal() + i) % 4];
            if (!isWall(at[0] + way.getStepX() * 3, at[1] + way.getStepZ() * 3) && !isWall(at[0] + way.getStepX() * 2, at[1] + way.getStepZ() * 2)) {
                side = way;
                break;
            }
        }
        return new Door(at[0], floor(at[0] + side.getStepX() * 2, at[1] + side.getStepZ() * 2) + 1, at[1], side, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        int[] at = middle(cx * SITE + 8, cz * SITE + 8);
        if (isWall(at[0], at[1]) || isPillar(at[0], at[1]) || sites().at(cx, cz) != null) return null;
        return new Spot(at[0], floor(at[0], at[1]) + 1, at[1]);
    }
}
