package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import io.github.backrooms.level0.block.AxisPropBlock;
import io.github.backrooms.level0.block.CarBlock;
import io.github.backrooms.level0.block.FixtureBlock;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.RampBlock;
import io.github.backrooms.level0.block.RoadMarkingBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.StencilBlock;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Turns {@link GarageLayout} into blocks. The slab under one floor is the ceiling of the one below. */
final class GarageBuilder {
    private static final int STOREY = GarageLayout.STOREY;
    private static final Direction.Axis X = Direction.Axis.X, Z = Direction.Axis.Z;

    /** The y of a floor's slab. People stand one higher. */
    static int base(int floor) {
        return FLOOR_Y + floor * STOREY;
    }

    static void build(GarageLayout layout, BlockState[] column, int x, int z) {
        int top = base(GarageLayout.HIGHEST + 1);
        column[base(GarageLayout.LOWEST) - 1] = BEDROCK;
        column[top] = layout.isGarden(Math.floorDiv(x, GarageLayout.MODULE), Math.floorDiv(z, GarageLayout.MODULE))
                ? state(ModBlocks.FOG_BANK) : state(ModBlocks.HUB_CONCRETE);
        column[top + 1] = BEDROCK;
        for (int floor = GarageLayout.LOWEST; floor <= GarageLayout.HIGHEST; floor++) floor(layout, column, x, floor, z);
    }

    private static BlockState concrete(int roll) {
        return state(roll < 7 ? ModBlocks.REBAR_CONCRETE : roll < 34 ? ModBlocks.CRACKED_CONCRETE : ModBlocks.HUB_CONCRETE);
    }

    private static void floor(GarageLayout layout, BlockState[] column, int x, int floor, int z) {
        int mx = Math.floorDiv(x, GarageLayout.MODULE), mz = Math.floorDiv(z, GarageLayout.MODULE);
        int lx = Math.floorMod(x, GarageLayout.MODULE), lz = Math.floorMod(z, GarageLayout.MODULE);
        int base = base(floor), stand = base + 1, ceiling = base + STOREY, roll = layout.percent(x, z * 8 + floor, 30);
        GarageLayout.Spot spot = layout.spot(x, floor, z);
        boolean garden = layout.isGarden(mx, mz), outpost = floor == 0 && layout.outpost(mx, mz) != null;

        if (spot == GarageLayout.Spot.HOLE || spot == GarageLayout.Spot.SHAFT) return;
        column[base] = garden && floor == 0 ? state(Blocks.GRASS_BLOCK) : spot == GarageLayout.Spot.PUDDLE ? state(ModBlocks.WET_CONCRETE)
                : outpost ? state(Blocks.CONCRETE.lightGray()) : state(roll < 9 ? ModBlocks.CRACKED_CONCRETE : ModBlocks.HUB_CONCRETE);

        switch (spot) {
            case WALL -> {
                fill(column, stand, ceiling, outpost ? state(ModBlocks.PAINTED_CINDER_BLOCK) : concrete(roll));
                // Whoever lives here has painted the bottom of every wall, so that people find it.
                if (outpost) column[stand] = state(layout.outpost(mx, mz) == Outpost.BASE_ALPHA ? Blocks.CONCRETE.blue() : Blocks.CONCRETE.orange());
                if (lx == 0 && lz % 16 == 2 || lz == 0 && lx % 16 == 8) column[stand + 2] = stencil(layout, x, floor, z);
            }
            case PILLAR -> {
                fill(column, stand, ceiling, garden ? state(Blocks.MOSSY_STONE_BRICKS) : concrete(roll));
                if (!garden) {
                    column[stand + 1] = stencil(layout, x, floor, z);
                    column[stand] = state(ModBlocks.HAZARD_CONCRETE);
                }
            }
            case FRAME -> fill(column, stand, ceiling, state(ModBlocks.CRACKED_CONCRETE));
            case THRESHOLD -> {
                Sites.Exit exit = layout.sites().at(mx, mz);
                BlockState door = ModBlocks.THRESHOLD.defaultBlockState()
                        .setValue(ThresholdBlock.TARGET, ThresholdBlock.Target.to(exit == null ? null : exit.target()));
                fill(column, stand, stand + 2, door);
                column[stand + 2] = ModBlocks.EXIT_SIGN.defaultBlockState().setValue(PropBlock.FACING, Direction.WEST);
                fill(column, stand + 3, ceiling, state(ModBlocks.CRACKED_CONCRETE));
            }
            case RAMP, RAMP_SIDE -> ramp(column, stand, ceiling, lz, spot == GarageLayout.Spot.RAMP_SIDE, roll);
            case RAIL_X, RAIL_Z -> column[stand] = axis(ModBlocks.CONCRETE_BARRIER, spot == GarageLayout.Spot.RAIL_X ? X : Z);
            case CAR -> {
                GarageLayout.CarPart part = layout.car(x, floor, z);
                if (part != null) column[stand] = CarBlock.part(ModBlocks.CARS.get(part.model()), part.frontSouth() ? Direction.SOUTH : Direction.NORTH,
                        part.frontSouth() ? 1 - part.across() : part.across(), part.along(), layout.percent(x >> 2, z >> 3, 31) >= 60);
            }
            case CRATE -> column[stand] = prop(ModBlocks.SUPPLY_CRATE, lz % 16 < 8 ? Direction.SOUTH : Direction.NORTH)
                    .setValue(SearchableBlock.SEARCHED, !outpost && roll >= 50);
            case CART -> column[stand] = prop(ModBlocks.SHOPPING_CART, LevelBuilder.SIDES[roll % 4]);
            case BOLLARD -> column[stand] = state(ModBlocks.BOLLARD);
            case BUMP -> column[stand] = axis(ModBlocks.SPEED_BUMP, Z);
            case PUDDLE -> column[stand] = state(ModBlocks.PUDDLE);
            case REBAR -> column[stand] = state(ModBlocks.REBAR);
            case RUIN -> {
                column[stand] = state(roll < 50 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.MOSSY_STONE_BRICKS);
                if (roll < 25) column[stand + 1] = state(Blocks.MOSSY_COBBLESTONE_WALL);
            }
            case PLANT -> column[stand] = LevelBuilder.flower(roll);
            case SHUTTER -> fill(column, stand + 3, ceiling, state(ModBlocks.ROLLER_SHUTTER));
            case COT -> column[stand] = prop(ModBlocks.CAMP_COT, lx < 24 ? Direction.EAST : Direction.WEST);
            case TABLE -> column[stand] = state(ModBlocks.LONG_TABLE);
            case CHAIR -> column[stand] = prop(ModBlocks.OFFICE_CHAIR, Direction.NORTH);
            case LOCKER -> column[stand] = prop(ModBlocks.STEEL_LOCKER, lx % 24 < 12 ? Direction.EAST : Direction.WEST).setValue(SearchableBlock.SEARCHED, false);
            case COUNTER -> column[stand] = state(ModBlocks.TRADE_COUNTER);
            case COMPUTER -> {
                column[stand] = prop(ModBlocks.OFFICE_DESK, Direction.SOUTH);
                column[stand + 1] = prop(roll < 30 ? ModBlocks.CRT_MONITOR : ModBlocks.DEAD_MONITOR, Direction.SOUTH);
            }
            case DRUM -> column[stand] = prop(ModBlocks.OIL_DRUM, Direction.SOUTH);
            case COOLER -> column[stand] = prop(ModBlocks.WATER_COOLER, lx % 24 < 12 ? Direction.EAST : Direction.WEST).setValue(SearchableBlock.SEARCHED, false);
            case SHELF -> column[stand] = prop(ModBlocks.ARCHIVE_SHELF, lx % 24 < 12 ? Direction.EAST : Direction.WEST);
            case FLOOR -> {
                GarageLayout.Paint paint = outpost || garden ? GarageLayout.Paint.NONE : layout.paint(x, floor, z);
                GarageLayout.Paint trail = outpost || garden ? null : layout.trail(x, floor, z);
                int people = outpost || garden ? -1 : layout.outpostTrail(x, floor, z);
                if (people >= 0) column[stand] = ExitClues.state(new ExitClues.Mark(people), true);
                else if (trail != null) column[stand] = paint(trail, true);
                else if (paint != GarageLayout.Paint.NONE) column[stand] = paint(paint, false);
            }
            default -> { }
        }
        if (garden && floor > 0) return;
        overhead(layout, column, x, floor, z, lx, lz, mx, mz, ceiling, garden);
    }

    private static void overhead(GarageLayout layout, BlockState[] column, int x, int floor, int z, int lx, int lz, int mx, int mz,
            int ceiling, boolean garden) {
        if (!column[ceiling - 1].isAir()) return;
        if (layout.isLight(x, floor, z)) {
            column[ceiling - 1] = axis(ModBlocks.HANGING_LIGHT, lx == 24 ? Z : X)
                    .setValue(FixtureBlock.LIT, garden || layout.percent(x, z * 8 + floor, 32) >= 10);
        } else if (lz == GarageLayout.RAMP_LOW + 2 && lx >= GarageLayout.RAMP_WEST && lx <= GarageLayout.RAMP_EAST && layout.hasRamp(mx, mz, floor)) {
            // Maximum height, as far as anybody ever checked.
            column[ceiling - 2] = axis(ModBlocks.CLEARANCE_BAR, X);
        }
    }

    /** Rises a quarter of a block per block. Solid underneath, with a parapet along both sides. */
    private static void ramp(BlockState[] column, int stand, int ceiling, int lz, boolean side, int roll) {
        int run = GarageLayout.RAMP_LOW - lz, y = stand + run / 4;
        fill(column, stand, y, concrete(roll));
        if (side) {
            column[y] = state(ModBlocks.HUB_CONCRETE);
            if (y + 1 < ceiling) column[y + 1] = axis(ModBlocks.CONCRETE_BARRIER, Z);
        } else {
            column[y] = ModBlocks.GARAGE_RAMP.defaultBlockState().setValue(RampBlock.FACING, Direction.NORTH).setValue(RampBlock.STEP, run % 4);
        }
    }

    private static BlockState stencil(GarageLayout layout, int x, int floor, int z) {
        return ModBlocks.SECTOR_STENCIL.defaultBlockState().setValue(StencilBlock.LETTER, layout.sector(x, z) - 'A')
                .setValue(StencilBlock.NUMBER, layout.level(floor));
    }

    private static BlockState paint(GarageLayout.Paint paint, boolean worn) {
        RoadMarkingBlock.Kind kind = worn ? RoadMarkingBlock.Kind.WORN_ARROW : switch (paint) {
            case STALL_LINE -> RoadMarkingBlock.Kind.LINE;
            case TWO_WAY_X, TWO_WAY_Z -> RoadMarkingBlock.Kind.TWO_WAY;
            default -> RoadMarkingBlock.Kind.ARROW;
        };
        Direction facing = switch (paint) {
            case ARROW_EAST, TWO_WAY_X -> Direction.EAST;
            case ARROW_WEST -> Direction.WEST;
            case ARROW_SOUTH -> Direction.SOUTH;
            default -> Direction.NORTH;
        };
        return ModBlocks.ROAD_MARKING.defaultBlockState().setValue(RoadMarkingBlock.KIND, kind).setValue(RoadMarkingBlock.FACING, facing);
    }

    private static BlockState axis(Block block, Direction.Axis axis) {
        return block.defaultBlockState().setValue(AxisPropBlock.AXIS, axis);
    }

    private static BlockState prop(Block block, Direction facing) {
        return block.defaultBlockState().setValue(PropBlock.FACING, facing);
    }

    private GarageBuilder() {}
}
