package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import io.github.backrooms.level0.block.AxisPropBlock;
import io.github.backrooms.level0.block.FixtureBlock;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.block.VendingMachineBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Turns a {@link LevelLayout} into blocks. */
final class LevelBuilder {
    /** In the order of {@link LevelLayout#SIDES}. */
    private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    /** Walls continue this far above the floor, so that high rooms never look into the gap above low ones. */
    private static final int SHELL = 13;
    private static final int STOREY = 6;

    private final LevelLayout layout;
    private final BlockState[] column;
    private final int x, z, cx, cz;
    private final LevelLayout.Spot spot;
    private final int roll;

    private LevelBuilder(LevelLayout layout, BlockState[] column, int x, int z) {
        this.layout = layout;
        this.column = column;
        this.x = x;
        this.z = z;
        this.cx = layout.cell(x);
        this.cz = layout.cell(z);
        this.spot = layout.spot(x, z);
        this.roll = layout.hash(x, z, 40) % 100;
    }

    static void build(LevelLayout layout, BlockState[] column, int x, int z) {
        LevelBuilder builder = new LevelBuilder(layout, column, x, z);
        if (builder.spot == LevelLayout.Spot.VOID) return;
        if (layout.level == Sublevel.ELECTROPOLIS) builder.city();
        else builder.indoors();
    }

    // ------------------------------------------------------------------ materials

    private BlockState floor() {
        return state(switch (layout.level) {
            case LEVEL_1 -> layout.isGarden(cx, cz) ? Blocks.GRASS_BLOCK : spot == LevelLayout.Spot.PUDDLE ? ModBlocks.WET_CONCRETE
                    : roll < 12 ? ModBlocks.CRACKED_CONCRETE : ModBlocks.HUB_CONCRETE;
            case CORRIDOR -> LevelLayout.sector(x) == 4 ? (x + z & 1) == 0 ? Blocks.CONCRETE.black() : Blocks.CONCRETE.white() : ModBlocks.BLUE_TILE;
            case MALIGNANCE -> layout.isDetoxLine(x, z) ? Blocks.CONCRETE.lime()
                    : layout.isDecayed(x, z) ? ModBlocks.DECAYED_TILE : ModBlocks.PRISTINE_TILE;
            case INVERTED -> LevelLayout.isDark(x) ? ModBlocks.SHADED_WALL : ModBlocks.DROP_CEILING_TILE;
            case LEVEL_2 -> layout.isLocked(cx, cz) ? Blocks.CONCRETE.brown() : ModBlocks.CRACKED_CONCRETE;
            case LEVEL_3 -> sanctum() ? Blocks.QUARTZ_BRICKS : roll < 30 ? ModBlocks.CRACKED_CONCRETE : ModBlocks.HUB_CONCRETE;
            case LEVEL_4 -> ModBlocks.OFFICE_CARPET;
            default -> ModBlocks.BRUTALIST_CONCRETE;
        });
    }

    private BlockState wall() {
        return state(switch (layout.level) {
            case LEVEL_1 -> roll < 16 ? ModBlocks.REBAR_CONCRETE : roll < 50 ? ModBlocks.CRACKED_CONCRETE : ModBlocks.HUB_CONCRETE;
            case CORRIDOR -> switch (LevelLayout.sector(x)) {
                case 2 -> roll < 25 ? ModBlocks.WHITE_BRICK : ModBlocks.PAINTED_CINDER_BLOCK;
                case 4 -> (x & 1) == 0 ? Blocks.CONCRETE.white() : Blocks.CONCRETE.black();
                default -> ModBlocks.PAINTED_CINDER_BLOCK;
            };
            case MALIGNANCE -> layout.isDecayed(x, z) ? ModBlocks.DECAYED_TILE : ModBlocks.PRISTINE_TILE;
            case INVERTED -> LevelLayout.isDark(x) ? ModBlocks.SHADED_WALL : ModBlocks.PALE_WALL;
            case LEVEL_2 -> layout.isLocked(cx, cz) ? ModBlocks.WHITE_BRICK : ModBlocks.CHALKY_CONCRETE;
            case LEVEL_3 -> layout.hash(x >> 3, z >> 3, 41) % 100 < 6 ? Blocks.PURPUR_BLOCK
                    : layout.hash(cx >> 1, cz >> 1, 42) % 2 == 0 ? ModBlocks.STATION_BRICKS : ModBlocks.GRAY_STATION_BRICKS;
            case LEVEL_4 -> ModBlocks.OFFICE_WALL;
            default -> ModBlocks.BRUTALIST_CONCRETE;
        });
    }

    private BlockState top() {
        return state(switch (layout.level) {
            case LEVEL_4 -> ModBlocks.DROP_CEILING_TILE;
            case MALIGNANCE -> layout.isDecayed(x, z) ? ModBlocks.DECAYED_TILE : ModBlocks.PRISTINE_TILE;
            case CORRIDOR -> ModBlocks.PAINTED_CINDER_BLOCK;
            // Upside down: what should be the floor is overhead.
            case INVERTED -> LevelLayout.isDark(x) ? ModBlocks.SHADED_WALL : ModBlocks.FADED_CARPET;
            case LEVEL_2 -> ModBlocks.CHALKY_CONCRETE;
            case LEVEL_3 -> sanctum() ? Blocks.SMOOTH_QUARTZ : ModBlocks.GRAY_STATION_BRICKS;
            default -> ModBlocks.HUB_CONCRETE;
        });
    }

    private boolean sanctum() {
        return layout.level == Sublevel.LEVEL_3 && layout.room(cx, cz) == LevelLayout.Room.SANCTUM;
    }

    // ------------------------------------------------------------------ columns

    private void indoors() {
        int ceiling = FLOOR_Y + layout.ceiling(x, z);
        BlockState wall = wall();
        column[FLOOR_Y - 1] = BEDROCK;
        column[FLOOR_Y] = floor();
        fill(column, ceiling, FLOOR_Y + SHELL, wall);
        column[ceiling] = top();
        column[FLOOR_Y + SHELL] = BEDROCK;
        contents(ceiling, wall);
        overhead(ceiling);
    }

    private void contents(int ceiling, BlockState wall) {
        switch (spot) {
            case WALL, FRAME -> fill(column, STAND, ceiling, wall);
            case PILLAR -> fill(column, STAND, ceiling, sanctum() ? state(Blocks.QUARTZ_PILLAR) : wall);
            case THRESHOLD -> {
                fill(column, STAND + 2, ceiling, wall);
                doorway(layout.exit(cx, cz));
            }
            case LOCKED_DOOR -> {
                fill(column, STAND, ceiling, wall);
                int side = layout.front(x, z);
                BlockState door = Blocks.IRON_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, SIDES[side].getOpposite());
                column[STAND] = door;
                column[STAND + 1] = door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
            }
            case MACHINE -> {
                boolean free = layout.room(cx, cz) == LevelLayout.Room.ASSEMBLY;
                if (!free) fill(column, STAND, ceiling, wall);
                column[STAND] = facing(ModBlocks.UTILITY_MACHINE);
                if (roll < 50) column[STAND + 1] = facing(roll < 25 ? ModBlocks.UTILITY_MACHINE : ModBlocks.GENERATOR);
            }
            case WINDOW -> {
                fill(column, STAND, ceiling, wall);
                Block window = layout.hash(cx, cz, 43) % 100 < (layout.level == Sublevel.INVERTED ? 45 : 8)
                        ? ModBlocks.WATCHING_WINDOW : ModBlocks.BLACKED_OUT_WINDOW;
                boolean alongX = layout.spot(x + 1, z) == LevelLayout.Spot.WINDOW || layout.spot(x - 1, z) == LevelLayout.Spot.WINDOW;
                fill(column, STAND + 1, STAND + 3, window.defaultBlockState()
                        .setValue(AxisPropBlock.AXIS, alongX ? Direction.Axis.X : Direction.Axis.Z));
            }
            case BARS -> {
                BlockState bars = state(ModBlocks.RUSTY_BARRIER_BARS);
                for (int i = 0; i < 4; i++) {
                    LevelLayout.Spot next = layout.spot(x + LevelLayout.SIDES[i][0], z + LevelLayout.SIDES[i][1]);
                    bars = bars.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(SIDES[i]),
                            next == LevelLayout.Spot.BARS || next == LevelLayout.Spot.WALL);
                }
                fill(column, STAND, ceiling, bars);
            }
            case RUIN -> {
                column[STAND] = state(roll < 50 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.MOSSY_STONE_BRICKS);
                if (roll < 25) column[STAND + 1] = state(Blocks.MOSSY_COBBLESTONE_WALL);
            }
            case VENDING_MACHINE -> {
                BlockState machine = facing(ModBlocks.VENDING_MACHINE).setValue(SearchableBlock.SEARCHED, roll < 35);
                column[STAND] = machine;
                column[STAND + 1] = machine.setValue(VendingMachineBlock.HALF, DoubleBlockHalf.UPPER);
            }
            case COMPUTER -> {
                column[STAND] = facing(ModBlocks.OFFICE_DESK);
                column[STAND + 1] = facing(roll < 12 ? ModBlocks.CRT_MONITOR : ModBlocks.DEAD_MONITOR);
            }
            case CRATE -> {
                column[STAND] = search(ModBlocks.SUPPLY_CRATE, 55);
                if (layout.level == Sublevel.LEVEL_1 && roll % 4 == 0) {
                    column[STAND + 1] = facing(ModBlocks.SUPPLY_CRATE).setValue(SearchableBlock.SEARCHED, roll < 50);
                }
            }
            case LOCKER -> {
                column[STAND] = search(ModBlocks.STEEL_LOCKER, 75);
                if (roll % 2 == 0) column[STAND + 1] = facing(ModBlocks.STEEL_LOCKER);
            }
            case CABINET -> column[STAND] = search(ModBlocks.FILING_CABINET, 80);
            case WATER_COOLER -> column[STAND] = search(ModBlocks.WATER_COOLER, 45);
            case PUDDLE -> {
                if (!layout.isGarden(cx, cz)) column[STAND] = state(ModBlocks.PUDDLE);
            }
            case PLANT -> plant();
            case SLUDGE -> column[STAND] = state(ModBlocks.BLACK_SLUDGE);
            case REBAR -> column[STAND] = state(ModBlocks.REBAR);
            case TROLLEY -> column[STAND] = facing(ModBlocks.FLATBED_TROLLEY);
            case DRUM -> column[STAND] = facing(ModBlocks.OIL_DRUM);
            case TOOLBOX -> column[STAND] = facing(ModBlocks.TOOLBOX);
            case GENERATOR -> column[STAND] = facing(ModBlocks.GENERATOR);
            case STATUE -> column[STAND] = facing(ModBlocks.ANGEL_STATUE);
            case DESK -> column[STAND] = facing(ModBlocks.OFFICE_DESK);
            case CHAIR -> column[STAND] = facing(ModBlocks.OFFICE_CHAIR);
            case FALLEN_CHAIR -> column[STAND] = ModBlocks.OVERTURNED_CHAIR.defaultBlockState().setValue(PropBlock.FACING, SIDES[roll % 4]);
            case PARTITION_X, PARTITION_Z -> column[STAND] = ModBlocks.CUBICLE_PARTITION.defaultBlockState()
                    .setValue(AxisPropBlock.AXIS, spot == LevelLayout.Spot.PARTITION_X ? Direction.Axis.X : Direction.Axis.Z);
            case FLOOR -> wallFixture();
            default -> { }
        }
    }

    private void doorway(Sublevel target) {
        BlockState threshold = ModBlocks.THRESHOLD.defaultBlockState().setValue(ThresholdBlock.TARGET, ThresholdBlock.Target.to(target));
        column[STAND] = threshold;
        column[STAND + 1] = threshold;
        column[STAND + 2] = facing(ModBlocks.EXIT_SIGN);
    }

    private BlockState facing(Block block) {
        return block.defaultBlockState().setValue(PropBlock.FACING, SIDES[layout.front(x, z)]);
    }

    /** Most containers have been emptied already. The chance is that of finding one untouched. */
    private BlockState search(Block block, int chance) {
        return facing(block).setValue(SearchableBlock.SEARCHED, layout.hash(x, z, 44) % 100 >= chance);
    }

    /** Level 1.2's flowers. */
    private void plant() {
        column[STAND] = state(switch (layout.hash(x, z, 45) % 12) {
            case 0 -> Blocks.POPPY;
            case 1 -> Blocks.DANDELION;
            case 2 -> Blocks.CORNFLOWER;
            case 3 -> Blocks.AZURE_BLUET;
            case 4 -> Blocks.ALLIUM;
            case 5 -> Blocks.FERN;
            default -> Blocks.SHORT_GRASS;
        });
    }

    /** Thin things on the walls, at eye level. */
    private void wallFixture() {
        int side = layout.wallSide(x, z);
        if (side < 0) return;
        Direction out = SIDES[side].getOpposite();
        boolean level2 = layout.level == Sublevel.LEVEL_2, level3 = layout.level == Sublevel.LEVEL_3;
        if (layout.isGarden(cx, cz)) {
            if (roll < 45) {
                fill(column, STAND + 1, STAND + 2 + roll % 5, Blocks.VINE.defaultBlockState()
                        .setValue(VineBlock.PROPERTY_BY_DIRECTION.get(SIDES[side]), true));
            }
            return;
        }
        int panels = level3 ? 14 : level2 ? 5 : layout.level == Sublevel.LEVEL_1 ? 2 : 0;
        if (roll >= panels || sanctum()) return;
        Block panel = roll % 3 == 0 ? ModBlocks.BREAKER_PANEL : roll % 3 == 1 ? ModBlocks.FUSE_BOX : ModBlocks.LOCKED_SERVICE_PANEL;
        column[STAND + 1] = panel.defaultBlockState().setValue(PropBlock.FACING, out);
    }

    /** Lights, pipes and cables. Only ever fills air. */
    private void overhead(int ceiling) {
        int y = ceiling - 1;
        if (layout.level == Sublevel.INVERTED) {
            // The fixtures are underfoot, and they give off darkness.
            if (layout.isLight(x, z)) column[STAND] = ModBlocks.DARK_FIXTURE.defaultBlockState();
            return;
        }
        if (!column[y].isAir() || spot == LevelLayout.Spot.THRESHOLD) return;
        if (layout.isLight(x, z)) {
            boolean recessed = layout.level == Sublevel.LEVEL_4 || layout.level == Sublevel.MALIGNANCE;
            boolean broken = layout.room(cx, cz) != LevelLayout.Room.EXIT && layout.hash(x, z, 46) % 100 < 12;
            column[y] = (recessed ? ModBlocks.RECESSED_LIGHT : ModBlocks.HANGING_LIGHT).defaultBlockState()
                    .setValue(AxisPropBlock.AXIS, layout.hash(cx, cz, 47) % 2 == 0 ? Direction.Axis.X : Direction.Axis.Z)
                    .setValue(FixtureBlock.LIT, !broken);
            return;
        }
        LevelLayout.Line line = layout.line(x, z);
        if (line != LevelLayout.Line.NONE) {
            column[y] = line(line);
            return;
        }
        if (layout.level == Sublevel.LEVEL_3 && !sanctum()) {
            int side = layout.wallSide(x, z);
            if (side >= 0 && layout.hash(x, z, 48) % 100 < 3) {
                fill(column, STAND + 1, ceiling, state(ModBlocks.LIVE_WIRE));
            } else if (layout.hash(z, cx, 49) % 7 == 0) {
                column[y] = ModBlocks.SAGGING_CABLE.defaultBlockState();
            }
        } else if (layout.level == Sublevel.CORRIDOR && LevelLayout.sector(x) == 2 && Math.abs(z) == 2) {
            column[y] = ModBlocks.PIPE.defaultBlockState().setValue(PipeBlock.EAST, true).setValue(PipeBlock.WEST, true);
        }
    }

    private BlockState line(LevelLayout.Line line) {
        Block block = ModBlocks.CONDUIT;
        if (line == LevelLayout.Line.PIPE) {
            int kind = layout.hash(x, z, 50) % 100;
            block = kind < 3 ? ModBlocks.LEAKING_PIPE : kind < 8 ? ModBlocks.VALVE_PIPE : kind < 24 ? ModBlocks.FLANGED_PIPE : ModBlocks.PIPE;
        }
        BlockState state = state(block);
        for (int i = 0; i < 4; i++) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(SIDES[i]),
                    layout.line(x + LevelLayout.SIDES[i][0], z + LevelLayout.SIDES[i][1]) == line
                            && !layout.isLight(x + LevelLayout.SIDES[i][0], z + LevelLayout.SIDES[i][1]));
        }
        return state;
    }

    // ------------------------------------------------------------------ Level 3.5

    private void city() {
        column[FLOOR_Y - 1] = BEDROCK;
        if (layout.isStreet(x, z)) {
            column[FLOOR_Y] = state(ModBlocks.ASPHALT);
            if (spot == LevelLayout.Spot.PYLON) {
                fill(column, STAND, STAND + 9, state(ModBlocks.RUSTY_BARRIER_BARS));
                column[STAND + 9] = ModBlocks.FLOODLIGHT.defaultBlockState();
            }
            return;
        }
        int storeys = layout.storeys(cx, cz), roof = FLOOR_Y + storeys * STOREY;
        BlockState concrete = state(ModBlocks.BRUTALIST_CONCRETE);
        for (int storey = 0; storey < storeys; storey++) {
            int floor = FLOOR_Y + storey * STOREY;
            column[floor] = concrete;
            if (spot == LevelLayout.Spot.PILLAR || spot == LevelLayout.Spot.WALL) fill(column, floor + 1, floor + STOREY, concrete);
            if (spot == LevelLayout.Spot.WALL && (x + z) % 4 != 0) {
                // Some panes are missing.
                int pane = layout.hash(x >> 1, z * 31 + storey, 51) % 100;
                boolean watching = storey == 0 && pane >= 7 && pane < 11;
                Direction.Axis along = Math.floorMod(x, LevelLayout.BLOCK) == LevelLayout.STREET || Math.floorMod(x, LevelLayout.BLOCK) == LevelLayout.BLOCK - 1
                        ? Direction.Axis.Z : Direction.Axis.X;
                fill(column, floor + 2, floor + 5, pane < 7 ? AIR : !watching ? state(ModBlocks.SKYSCRAPER_WINDOW)
                        : ModBlocks.WATCHING_WINDOW.defaultBlockState().setValue(AxisPropBlock.AXIS, along));
            }
            if (layout.isLight(x, z)) column[floor + STOREY - 1] = state(ModBlocks.HANGING_LIGHT);
        }
        column[roof] = concrete;
        // The way in, and the clutter on the ground floor.
        int lx = Math.floorMod(x, LevelLayout.BLOCK), lz = Math.floorMod(z, LevelLayout.BLOCK);
        if (lz == LevelLayout.STREET && (lx == 20 || lx == 21)) fill(column, STAND, STAND + 3, AIR);
        switch (spot) {
            case FRAME -> fill(column, STAND, FLOOR_Y + STOREY, concrete);
            case THRESHOLD -> {
                fill(column, STAND + 2, FLOOR_Y + STOREY, concrete);
                doorway(layout.exit(cx, cz));
            }
            case CRATE -> column[STAND] = search(ModBlocks.SUPPLY_CRATE, 60);
            case FALLEN_CHAIR -> column[STAND] = ModBlocks.OVERTURNED_CHAIR.defaultBlockState().setValue(PropBlock.FACING, SIDES[roll % 4]);
            case LADDER -> fill(column, STAND, roof + 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
            default -> { }
        }
    }
}
