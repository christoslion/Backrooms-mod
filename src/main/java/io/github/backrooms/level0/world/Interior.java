package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** A level that is one building, and nothing around it. Positions are blocks from its middle: u to the east, v to the south. */
abstract class Interior extends Realm {
    /** A doorway in an outer wall. People walk out of it towards the side. */
    private record Way(int u, int v, Direction side, @Nullable Sublevel target) {}

    final int midX, midZ;
    /** Half its size, without the walls. */
    final int halfU, halfV;
    /** The floor block. */
    final int floor;
    private final List<Way> ways = new ArrayList<>();

    Interior(Sublevel sublevel, long seed, Set<Feature> features, Placement placement, int halfU, int halfV, int floor) {
        super(sublevel, seed, features, placement);
        this.halfU = halfU;
        this.halfV = halfV;
        this.floor = floor;
        int[] middle = placement.unique(sublevel.id, new int[] {Realms.farHome(placement), 0});
        midX = middle[0];
        midZ = middle[1];
        sites().onlyPins(Sites.Kind.values());
    }

    /** Only for constructors. Not two in the same sixteen blocks. */
    final void way(int u, int v, Direction side, Sites.Kind kind, @Nullable Sublevel target) {
        ways.add(new Way(u, v, side, target));
        sites().pin(Math.floorDiv(midX + u, SITE), Math.floorDiv(midZ + v, SITE), kind, target);
    }

    /** What is outside of the walls. */
    abstract Block filler();

    /** A column inside of the outer walls, which begin one block further out. Everything up to the roof is already air. */
    abstract void inside(BlockState[] column, int u, int v);

    /** The inner face of the outer walls. h: from the floor, which is 0. */
    abstract BlockState wall(int u, int v, int h);

    /** Blocks of air above the floor. */
    abstract int height();

    @Override
    final void paint(BlockState[] column, int x, int z) {
        int u = x - midX, v = z - midZ;
        column[0] = BEDROCK;
        fill(column, 1, column.length - 1, state(filler()));
        column[column.length - 1] = BEDROCK;
        int out = Math.max(Math.abs(u) - halfU, Math.abs(v) - halfV);
        if (out > 1) return;
        if (out == 1) {
            for (int h = 0; h <= height(); h++) column[floor + h] = wall(u, v, h);
            return;
        }
        fill(column, floor + 1, floor + height() + 1, AIR);
        inside(column, u, v);
    }

    final int edge(int u, int v) {
        return Math.min(halfU - Math.abs(u), halfV - Math.abs(v));
    }

    /** Away from the closest outer wall. */
    final Direction inwards(int u, int v) {
        boolean onU = halfU - Math.abs(u) < halfV - Math.abs(v);
        return onU ? u < 0 ? Direction.EAST : Direction.WEST : v < 0 ? Direction.SOUTH : Direction.NORTH;
    }

    final boolean isInFrontOfDoor(int u, int v, int reach) {
        for (Way way : ways) {
            int out = (u - way.u) * way.side.getStepX() + (v - way.v) * way.side.getStepZ(), across = Math.abs((u - way.u) * way.side.getStepZ()) + Math.abs((v - way.v) * way.side.getStepX());
            if (out >= -1 && out <= reach && across <= 2) return true;
        }
        return false;
    }

    final Resident someone(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> who, int u, int v, int up, float yRot, io.github.backrooms.level0.entity.Survivor.@Nullable Role role) {
        return new Resident(who, midX + u, floor + 1 + up, midZ + v, yRot, role);
    }

    /** Those of a list who live in one chunk. */
    static List<Resident> in(List<Resident> all, int chunkX, int chunkZ) {
        return all.stream().filter(one -> one.x() >> 4 == chunkX && one.z() >> 4 == chunkZ).toList();
    }

    @Override
    final Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        for (Way way : ways) {
            if (Math.floorDiv(midX + way.u, SITE) == cx && Math.floorDiv(midZ + way.v, SITE) == cz) return new Door(midX + way.u, floor + 1, midZ + way.v, way.side, exit);
        }
        return new Door(midX, floor + 1, midZ, Direction.NORTH, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        return null;
    }
}
