package io.github.backrooms.level0.world;

/** Smooth random numbers made from a layout's hash. No Minecraft imports. */
final class Noise {
    /** 0 to 1, changing gently over the given number of blocks. */
    static double smooth(Sites.Hash hash, int x, int z, int scale, int salt) {
        int x0 = Math.floorDiv(x, scale), z0 = Math.floorDiv(z, scale);
        double fx = ease(Math.floorMod(x, scale) / (double) scale), fz = ease(Math.floorMod(z, scale) / (double) scale);
        double north = lerp(fx, corner(hash, x0, z0, salt), corner(hash, x0 + 1, z0, salt));
        double south = lerp(fx, corner(hash, x0, z0 + 1, salt), corner(hash, x0 + 1, z0 + 1, salt));
        return lerp(fz, north, south);
    }

    /** Two sizes of bumps on top of each other. 0 to 1. */
    static double rough(Sites.Hash hash, int x, int z, int scale, int salt) {
        return smooth(hash, x, z, scale, salt) * 0.7 + smooth(hash, x, z, Math.max(2, scale / 3), salt + 1) * 0.3;
    }

    private static double corner(Sites.Hash hash, int x, int z, int salt) {
        return (hash.of(x, z, salt) & 0xFFFF) / 65535.0;
    }

    private static double ease(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    static double lerp(double t, double a, double b) {
        return a + (b - a) * t;
    }

    private Noise() {}
}
