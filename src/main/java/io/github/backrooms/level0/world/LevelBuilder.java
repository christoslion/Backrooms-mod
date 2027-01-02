package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import io.github.backrooms.level0.block.AxisPropBlock;
import io.github.backrooms.level0.block.ClearWindowBlock;
import io.github.backrooms.level0.block.FixtureBlock;
import io.github.backrooms.level0.block.FogBankBlock;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Turns a {@link LevelLayout} into blocks. */
final class LevelBuilder {
    /** In the order of {@link LevelLayout#SIDES}. */
    static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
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

    /** One storey below Level 2's floor, where the drainage pits end. */
    private static final int PIT_Y = FLOOR_Y - 8;
    /** The top of Level 4's open spaces. */
    private static final int SKY_Y = 60;

    static void build(LevelLayout layout, BlockState[] column, int x, int z) {
        LevelBuilder builder = new LevelBuilder(layout, column, x, z);
        // Solid rock next to a drainage pit has to go down as far as the pit does.
        if (builder.spot == LevelLayout.Spot.VOID || builder.spot == LevelLayout.Spot.FOG) {
            builder.nothing();
            return;
        }
        if (builder.isSuspended()) builder.suspended();
        else if (layout.level == Sublevel.ELECTROPOLIS) builder.city();
        else builder.indoors();
    }

    private boolean isSuspended() {
        return spot == LevelLayout.Spot.FRAGMENT || spot == LevelLayout.Spot.BRIDGE || spot == LevelLayout.Spot.BRIDGE_RAIL;
    }

    // ------------------------------------------------------------------ materials

    private BlockState floor() {
        return state(switch (layout.level) {
            case CORRIDOR -> wrong(60) ? misplaced(61) : LevelLayout.sector(x) == 4 ? (x + z & 1) == 0 ? Blocks.CONCRETE.black() : Blocks.CONCRETE.white() : ModBlocks.BLUE_TILE;
            case MALIGNANCE -> layout.isDetoxLine(x, z) ? Blocks.CONCRETE.lime()
                    : layout.isDecayed(x, z) ? ModBlocks.DECAYED_TILE : ModBlocks.PRISTINE_TILE;
            case INVERTED -> LevelLayout.isDark(x) ? ModBlocks.SHADED_WALL : ModBlocks.DROP_CEILING_TILE;
            case LEVEL_2 -> outpost() ? ModBlocks.HUB_CONCRETE : layout.isLocked(cx, cz) ? Blocks.CONCRETE.brown() : ModBlocks.CRACKED_CONCRETE;
            case LEVEL_3 -> sanctum() ? Blocks.QUARTZ_BRICKS : roll < 30 ? ModBlocks.CRACKED_CONCRETE : ModBlocks.HUB_CONCRETE;
            case LEVEL_4 -> ModBlocks.OFFICE_CARPET;
            default -> ModBlocks.BRUTALIST_CONCRETE;
        });
    }

    private BlockState wall() {
        return state(switch (layout.level) {
            case CORRIDOR -> wrong(62) ? misplaced(63) : switch (LevelLayout.sector(x)) {
                case 2 -> roll < 25 ? ModBlocks.WHITE_BRICK : ModBlocks.PAINTED_CINDER_BLOCK;
                case 4 -> (x & 1) == 0 ? Blocks.CONCRETE.white() : Blocks.CONCRETE.black();
                default -> ModBlocks.PAINTED_CINDER_BLOCK;
            };
            case MALIGNANCE -> layout.isDecayed(x, z) ? ModBlocks.DECAYED_TILE : ModBlocks.PRISTINE_TILE;
            case INVERTED -> LevelLayout.isDark(x) ? ModBlocks.SHADED_WALL : ModBlocks.PALE_WALL;
            case LEVEL_2 -> outpost() ? ModBlocks.PAINTED_CINDER_BLOCK : layout.isLocked(cx, cz) ? ModBlocks.WHITE_BRICK : ModBlocks.CHALKY_CONCRETE;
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
            case CORRIDOR -> wrong(64) ? misplaced(65) : ModBlocks.PAINTED_CINDER_BLOCK;
            // Upside down: what should be the floor is overhead.
            case INVERTED -> LevelLayout.isDark(x) ? ModBlocks.SHADED_WALL : ModBlocks.FADED_CARPET;
            case LEVEL_2 -> ModBlocks.CHALKY_CONCRETE;
            case LEVEL_3 -> sanctum() ? Blocks.SMOOTH_QUARTZ : ModBlocks.GRAY_STATION_BRICKS;
            default -> ModBlocks.HUB_CONCRETE;
        });
    }

    private boolean outpost() {
        return layout.room(cx, cz) == LevelLayout.Room.OUTPOST;
    }

    /** Level 1.1: whether this block belongs somewhere else, or nowhere. Comes in streaks. */
    private boolean wrong(int salt) {
        int corruption = LevelLayout.corruption(x);
        return layout.hash(x >> 1, z, salt) % 100 < corruption / 2 && layout.hash(x, z, salt + 10) % 100 < 70;
    }

    private Block misplaced(int salt) {
        return switch (layout.hash(x >> 2, z >> 1, salt) % 7) {
            case 0 -> ModBlocks.DAMP_CARPET;
            case 1 -> ModBlocks.YELLOW_WALLPAPER;
            case 2 -> ModBlocks.OFFICE_WALL;
            case 3 -> ModBlocks.HUB_CONCRETE;
            default -> ModBlocks.CORRUPTED_TILE;
        };
    }

    private boolean sanctum() {
        return layout.level == Sublevel.LEVEL_3 && layout.room(cx, cz) == LevelLayout.Room.SANCTUM;
    }

    // ------------------------------------------------------------------ columns

    /** Columns without a floor: gaps in Level 1.1, and the dead space between Level 4's offices. */
    private void nothing() {
        if (layout.level == Sublevel.LEVEL_4) {
            int ceiling = FLOOR_Y + layout.ceiling(x, z);
            BlockState fog = fog(x, z), dim = state(ModBlocks.FOG_BANK);
            if (layout.isAbyss(cx, cz) || layout.isAbyss(cx - 1, cz) && layout.isAbyss(cx, cz - 1)) {
                abyss(fog, dim);
                return;
            }
            if (spot == LevelLayout.Spot.FOG) {
                fill(column, 4, ceiling + 1, dim);
                column[FLOOR_Y + 2] = fog;
            } else {
                column[4] = fog;
                column[ceiling] = fog;
            }
            column[FLOOR_Y + SHELL] = BEDROCK;
            return;
        }
        if (layout.level != Sublevel.CORRIDOR || x < 0 || Math.abs(z) > 7) return;
        int ceiling = FLOOR_Y + layout.ceiling(x, z);
        if (!layout.isMissing(x, z, 1)) fill(column, ceiling, ceiling + 2, top());
        // Pieces of the floor that have not finished falling.
        int slab = layout.hash(x >> 2, z >> 1, 66);
        if (slab % 100 < 30) column[FLOOR_Y - 5 + slab / 100 % (ceiling - FLOOR_Y + 2)] = floor();
    }

    /** Light enough to hurt. Only every fourth block really gives light, which is plenty and much faster. */
    static BlockState fog(int x, int z) {
        return ModBlocks.FOG_BANK.defaultBlockState().setValue(FogBankBlock.BRIGHT, (x & 3) == 0 && (z & 3) == 0);
    }

    /** Ten chunks of nothing: fog below, fog above, clouds in between. */
    private void abyss(BlockState fog, BlockState dim) {
        column[4] = fog;
        column[SKY_Y] = fog;
        column[SKY_Y + 1] = BEDROCK;
        if (spot != LevelLayout.Spot.FOG) return;
        double thickness = (layout.cloud(x, z) - 0.5) * 2.0;
        int middle = 24 + layout.hash(x >> 5, z >> 5, 68) % 18, half = 2 + (int) (thickness * 22.0);
        fill(column, Math.max(5, middle - half), Math.min(SKY_Y, middle + half + 1), dim);
    }

    /** The bridge across, and the pieces of office that are still hanging there. */
    private void suspended() {
        column[4] = fog(x, z);
        column[SKY_Y] = fog(x, z);
        column[SKY_Y + 1] = BEDROCK;
        if (spot == LevelLayout.Spot.FRAGMENT) {
            int y = 14 + layout.hash(cx, cz, 69) % 36;
            column[y] = state(ModBlocks.OFFICE_CARPET);
            column[y - 1] = state(ModBlocks.DROP_CEILING_TILE);
            if (roll < 9) column[y + 1] = ModBlocks.OFFICE_DESK.defaultBlockState();
            else if (roll < 15) column[y + 1] = ModBlocks.OFFICE_CHAIR.defaultBlockState().setValue(PropBlock.FACING, SIDES[roll % 4]);
            else if (roll < 21) fill(column, y + 1, y + 4, state(ModBlocks.OFFICE_WALL));
            return;
        }
        column[FLOOR_Y - 1] = state(ModBlocks.DROP_CEILING_TILE);
        column[FLOOR_Y] = state(ModBlocks.OFFICE_CARPET);
        if (spot == LevelLayout.Spot.BRIDGE_RAIL) {
            column[STAND] = state(ModBlocks.OFFICE_WALL);
            // Some of the panes have gone.
            if (roll < 60) column[STAND + 1] = ModBlocks.CLEAR_WINDOW.defaultBlockState().setValue(AxisPropBlock.AXIS,
                    layout.spot(x + 1, z) == LevelLayout.Spot.BRIDGE_RAIL ? Direction.Axis.X : Direction.Axis.Z);
        }
    }

    private void indoors() {
        int ceiling = FLOOR_Y + layout.ceiling(x, z);
        BlockState wall = wall();
        column[FLOOR_Y - 1] = BEDROCK;
        column[FLOOR_Y] = floor();
        fill(column, ceiling, FLOOR_Y + SHELL, wall);
        column[ceiling] = top();
        column[FLOOR_Y + SHELL] = BEDROCK;
        int[] area = outpost() ? layout.outpostArea(layout.outpostAt(x, z)) : null;
        // The outermost ring belongs to the level: that is where its doors are.
        if (area != null && x > area[0] && z > area[1] && x < area[2] - 1 && z < area[3] - 1) {
            OutpostBuilder.build(column, layout.outpostAt(x, z), x - area[0], z - area[1], ceiling, roll);
            return;
        }
        contents(ceiling, wall);
        // Seen from the side, a broken floor should not show bedrock.
        if (layout.level == Sublevel.CORRIDOR && x >= LevelLayout.HOLES_FROM) column[FLOOR_Y - 1] = column[FLOOR_Y];
        if (layout.level == Sublevel.CORRIDOR && layout.isMissing(x, z, 1)) {
            // Nothing above, either.
            fill(column, ceiling, FLOOR_Y + SHELL + 1, AIR);
            return;
        }
        if (layout.isPitWall(x, z)) fill(column, PIT_Y - 1, FLOOR_Y, wall);
        if (spot == LevelLayout.Spot.PIT || spot == LevelLayout.Spot.CATWALK || spot == LevelLayout.Spot.PIT_LADDER || spot == LevelLayout.Spot.SHAFT_PIPE) pit(ceiling);
        overhead(ceiling);
    }

    /** Level 2: a drainage pit, its catwalks, and the pipes that come up out of it. */
    private void pit(int ceiling) {
        fill(column, PIT_Y, FLOOR_Y + 1, AIR);
        column[PIT_Y - 1] = BEDROCK;
        column[PIT_Y] = state(ModBlocks.CHALKY_CONCRETE);
        column[PIT_Y + 1] = state(Blocks.WATER);
        switch (spot) {
            case CATWALK -> column[FLOOR_Y] = state(ModBlocks.CATWALK_GRATE);
            case PIT_LADDER -> fill(column, PIT_Y + 1, FLOOR_Y + 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
            case SHAFT_PIPE -> {
                for (int y = PIT_Y + 1; y < ceiling; y++) {
                    Block pipe = y % 5 == 0 ? ModBlocks.FLANGED_PIPE : ModBlocks.PIPE;
                    column[y] = pipe.defaultBlockState().setValue(PipeBlock.UP, true).setValue(PipeBlock.DOWN, true);
                }
            }
            default -> { }
        }
    }

    private void contents(int ceiling, BlockState wall) {
        switch (spot) {
            case WALL, FRAME -> {
                fill(column, STAND, ceiling, wall);
                // The outposts paint the bottom of their walls, so that people find them.
                if (outpost()) column[STAND] = state(layout.level == Sublevel.LEVEL_2 ? Blocks.CONCRETE.orange() : Blocks.CONCRETE.green());
            }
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
                Block window = layout.hash(cx, cz, 43) % 100 < (layout.level == Sublevel.INVERTED ? 45 : 0)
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
            }
            case LOCKER -> {
                column[STAND] = search(ModBlocks.STEEL_LOCKER, 75);
                if (roll % 2 == 0) column[STAND + 1] = facing(ModBlocks.STEEL_LOCKER);
            }
            case CABINET -> column[STAND] = search(ModBlocks.FILING_CABINET, 80);
            case WATER_COOLER -> column[STAND] = search(ModBlocks.WATER_COOLER, 45);
            case PUDDLE -> {
                column[STAND] = state(ModBlocks.PUDDLE);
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
            case SAFE_WINDOW, HAUNTED_WINDOW, OPEN_WINDOW -> {
                fill(column, STAND, ceiling, wall);
                boolean alongX = Math.floorMod(z, layout.size) == 0;
                BlockState pane = (spot == LevelLayout.Spot.OPEN_WINDOW ? ModBlocks.WINDOW_FRAME : ModBlocks.CLEAR_WINDOW).defaultBlockState()
                        .setValue(AxisPropBlock.AXIS, alongX ? Direction.Axis.X : Direction.Axis.Z);
                if (spot == LevelLayout.Spot.HAUNTED_WINDOW) pane = pane.setValue(ClearWindowBlock.GLARE, false);
                fill(column, STAND + 1, STAND + (layout.isNearAbyss(cx, cz) ? 4 : 3), pane);
            }
            case TRANSFORMER -> column[STAND] = facing(ModBlocks.TRANSFORMER);
            case CONTROL_DESK -> {
                column[STAND] = facing(ModBlocks.CONTROL_DESK);
                if (roll < 30) column[STAND + 2] = facing(roll < 15 ? ModBlocks.BREAKER_PANEL : ModBlocks.FUSE_BOX);
            }
            case TABLE -> column[STAND] = state(ModBlocks.LONG_TABLE);
            case RACK -> fill(column, STAND, STAND + 2 + roll % 2, facing(ModBlocks.SERVER_RACK));
            case SHELF -> fill(column, STAND, STAND + 2 + roll % 2, facing(ModBlocks.ARCHIVE_SHELF));
            case COPIER -> column[STAND] = facing(ModBlocks.PHOTOCOPIER);
            case COUNTER -> column[STAND] = state(ModBlocks.TRADE_COUNTER);
            case FLOOR -> {
                ExitClues.Mark mark = ExitClues.mark(layout.sites(), x, z, layout.size);
                int people = mark != null || outpost() ? -1 : layout.outpostTrail(x, z);
                if (mark != null) column[STAND] = ExitClues.state(mark, false);
                else if (people >= 0) column[STAND] = ExitClues.state(new ExitClues.Mark(people), true);
                else if (!outpost()) wallFixture();
            }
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
        column[STAND] = flower(layout.hash(x, z, 45));
    }

    static BlockState flower(int roll) {
        return state(switch (roll % 12) {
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
        int panels = level3 ? 14 : level2 ? 3 : 0;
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
