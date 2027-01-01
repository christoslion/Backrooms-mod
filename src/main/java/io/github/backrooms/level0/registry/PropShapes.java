package io.github.backrooms.level0.registry;

import static net.minecraft.world.level.block.Block.box;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Collision and selection boxes that follow the block models. The front faces north, or the block runs along x. */
final class PropShapes {
    static final VoxelShape OFFICE_DESK = shape(
            box(0, 13, 0, 16, 15, 16),
            box(1, 0, 1, 2, 13, 15),
            box(10, 0, 1, 15, 13, 15));
    static final VoxelShape OFFICE_CHAIR = shape(
            box(3, 7, 3, 13, 9, 13),
            box(3, 9, 12, 13, 16, 14),
            box(3, 0, 3, 13, 2, 13),
            box(7, 2, 7, 9, 7, 9));
    static final VoxelShape OVERTURNED_CHAIR = shape(
            box(3, 3, 7, 13, 13, 9),
            box(3, 0, 9, 13, 3, 16),
            box(3, 3, 1, 13, 13, 2),
            box(7, 7, 2, 9, 9, 7));
    static final VoxelShape FILING_CABINET = shape(box(2, 0, 2, 14, 16, 16));
    static final VoxelShape CRT_MONITOR = shape(
            box(4, 0, 7, 12, 4, 14),
            box(2, 3, 6, 14, 14, 15),
            box(2, 0, 1, 14, 1, 5));
    static final VoxelShape WATER_COOLER = shape(box(4, 0, 3, 12, 10, 13), box(5, 10, 5, 11, 16, 12));
    static final VoxelShape VENDING_MACHINE_LOWER = shape(box(1, 0, 2, 15, 16, 16));
    static final VoxelShape VENDING_MACHINE_UPPER = shape(box(1, 0, 2, 15, 15, 16));
    static final VoxelShape BREAKER_PANEL = shape(box(1, 1, 13, 14, 16, 16), box(1, 1, 8, 2, 15, 13));
    static final VoxelShape FUSE_BOX = shape(box(4, 4, 11, 12, 13, 16), box(7, 0, 14, 9, 16, 16));
    static final VoxelShape LOCKED_SERVICE_PANEL = shape(box(1, 0, 12, 15, 16, 16));
    static final VoxelShape EXIT_SIGN = shape(box(1, 5, 7, 15, 16, 9));
    static final VoxelShape SUPPLY_CRATE = shape(box(0, 0, 0, 16, 13, 16));
    static final VoxelShape OPENED_CRATE = shape(
            box(0, 0, 0, 16, 1, 16),
            box(0, 1, 0, 16, 11, 2),
            box(0, 1, 14, 16, 11, 16),
            box(0, 1, 2, 2, 11, 14),
            box(14, 1, 2, 16, 11, 14));
    static final VoxelShape FLATBED_TROLLEY = shape(box(1, 0, 0, 15, 6, 16), box(1, 6, 15, 15, 16, 16));
    static final VoxelShape OIL_DRUM = shape(box(1, 0, 3, 15, 16, 13), box(3, 0, 1, 13, 16, 15));
    static final VoxelShape TOOLBOX = shape(box(2, 0, 4, 14, 9, 12));
    static final VoxelShape UTILITY_MACHINE = shape(box(0, 0, 1, 16, 16, 16));
    static final VoxelShape GENERATOR = shape(
            box(0, 0, 0, 16, 2, 16),
            box(1, 2, 1, 15, 13, 15),
            box(13, 12, 6, 15, 16, 10));
    static final VoxelShape ANGEL_STATUE = shape(
            box(2, 0, 2, 14, 6, 14),
            box(5, 6, 4, 11, 16, 11),
            box(0, 10, 10, 16, 16, 12));
    static final VoxelShape STEEL_LOCKER = shape(box(1, 0, 3, 15, 16, 16));
    static final VoxelShape FLOODLIGHT = shape(box(7, 0, 7, 9, 5, 9), box(2, 5, 3, 14, 15, 13));
    static final VoxelShape HANGING_LIGHT = shape(box(0, 11, 5, 16, 13, 11), box(3, 13, 7, 13, 16, 9));
    static final VoxelShape RECESSED_LIGHT = shape(box(0, 14, 3, 16, 16, 13));
    static final VoxelShape SAGGING_CABLE = shape(box(0, 11, 7, 16, 15, 10));
    static final VoxelShape CUBICLE_PARTITION = shape(box(0, 0, 6.5, 16, 16, 9.5));
    static final VoxelShape BLACKED_OUT_WINDOW = shape(box(0, 0, 6, 16, 16, 10));
    static final VoxelShape WATCHING_WINDOW = shape(box(0, 0, 6, 16, 16, 10));
    static final VoxelShape DARK_FIXTURE = shape(box(0, 0, 3, 16, 2, 13));
    static final VoxelShape LIVE_WIRE = shape(box(6, 2, 7, 10, 16, 10));
    static final VoxelShape REBAR = shape(box(2, 0, 3, 13, 16, 12));
    static final VoxelShape PUDDLE = shape(box(0, 0, 0, 16, 0.25, 16));
    static final VoxelShape BLACK_SLUDGE = shape(box(0, 0, 0, 16, 1, 16));

    private static VoxelShape shape(VoxelShape first, VoxelShape... rest) {
        return Shapes.or(first, rest).optimize();
    }

    private PropShapes() {}
}
