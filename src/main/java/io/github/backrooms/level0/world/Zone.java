package io.github.backrooms.level0.world;

import java.util.Arrays;

import net.minecraft.world.level.block.state.BlockState;

import static io.github.backrooms.level0.world.Furniture.AIR;
import static io.github.backrooms.level0.world.Furniture.BEDROCK;

/**
 * A level that lies inside another one, so that people can simply walk in. It is built by its own {@link Realm}, which
 * knows nothing about that, except that it has no doorways back. Everything in it is moved up by {@link #lift} blocks.
 */
final class Zone {
    /** Tells a {@link Realm} that it is a zone. Otherwise the same as the real thing. */
    record Inside(Placement real) implements Placement {
        @Override
        public boolean exists(Feature what, int tileX, int tileZ, int roll, double distance) {
            return real.exists(what, tileX, tileZ, roll, distance);
        }

        @Override
        public boolean wouldExist(Feature what, int tileX, int tileZ, int roll, double distance) {
            return real.wouldExist(what, tileX, tileZ, roll, distance);
        }

        @Override
        public int[] outpost(Outpost outpost, int[] suggested) {
            return real.outpost(outpost, suggested);
        }

        @Override
        public int[] unique(String id, int[] suggested) {
            return real.unique(id, suggested);
        }

        @Override
        public boolean isOld() {
            return real.isOld();
        }

        @Override
        public int exitWindow() {
            return real.exitWindow();
        }
    }

    final Realm realm;
    /** The middle. */
    final int x, z;
    /** Half the width of a square, or the radius of a circle. */
    final int radius;
    private final int x0, z0, x1, z1;
    private final boolean round;
    final int lift;
    /** The part of the level's own columns that is used: everything below this. */
    private final int top;
    /** Where people who come through a doorway arrive, more or less. */
    int gateX, gateZ;

    private Zone(Realm realm, int x0, int z0, int x1, int z1, boolean round, int lift, int top) {
        this.realm = realm;
        this.x0 = x0;
        this.z0 = z0;
        this.x1 = x1;
        this.z1 = z1;
        this.x = (x0 + x1) / 2;
        this.z = (z0 + z1) / 2;
        this.radius = Math.max(x1 - x0, z1 - z0) / 2;
        this.round = round;
        this.lift = lift;
        this.top = top;
        gateX = x;
        gateZ = z;
    }

    static Zone circle(Realm realm, int x, int z, int radius, int lift, int top) {
        return new Zone(realm, x - radius, z - radius, x + radius, z + radius, true, lift, top);
    }

    /** All of these are included. */
    static Zone square(Realm realm, int x0, int z0, int x1, int z1, int lift, int top) {
        return new Zone(realm, x0, z0, x1, z1, false, lift, top);
    }

    int x0() {
        return x0;
    }

    int x1() {
        return x1;
    }

    /** Blocks to the edge: zero or more inside, negative outside. */
    int depth(int px, int pz) {
        int flat = Math.min(Math.min(px - x0, x1 - px), Math.min(pz - z0, z1 - pz));
        if (flat < -400) return flat;
        if (round) return (int) Math.floor(radius - Math.hypot(px - x, pz - z));
        if (flat >= 0) return flat;
        double dx = Math.max(0, Math.max(x0 - px, px - x1)), dz = Math.max(0, Math.max(z0 - pz, pz - z1));
        return Math.min(-1, (int) -Math.hypot(dx, dz));
    }

    void build(BlockState[] column, int px, int pz) {
        if (lift == 0 && top >= column.length) {
            realm.build(column, px, pz);
            return;
        }
        BlockState[] own = new BlockState[Realms.height(realm.sublevel)];
        Arrays.fill(own, AIR);
        realm.build(own, px, pz);
        column[0] = BEDROCK;
        for (int y = 1; y <= lift; y++) column[y] = own[1];
        for (int y = 1; y < top && y + lift < column.length - 1; y++) column[y + lift] = own[y];
    }
}
