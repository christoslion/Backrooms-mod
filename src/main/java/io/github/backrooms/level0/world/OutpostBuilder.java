package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import io.github.backrooms.level0.block.AxisPropBlock;
import io.github.backrooms.level0.block.FixtureBlock;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.VendingMachineBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Turns one column of an {@link OutpostPlan} into blocks. Floor, ceiling and bedrock are already there. */
final class OutpostBuilder {
    /** EL3A has offices above its shelves. In blocks from its west side. */
    private static final int LOFT_FROM = 5, LOFT_TO = 11, LOFT_Y = FLOOR_Y + 5, LADDER_Z = 16;

    static void build(BlockState[] column, Outpost outpost, int x, int z, int ceiling, int roll) {
        char letter = OutpostPlan.at(outpost, x, z);
        BlockState stripe = state(switch (outpost) {
            case BASE_ALPHA -> Blocks.CONCRETE.blue();
            case TRADERS_VAULT, EL3A -> Blocks.CONCRETE.orange();
            case OFFICE_MARKET -> Blocks.CONCRETE.green();
        });
        Block inner = switch (outpost) {
            case BASE_ALPHA -> ModBlocks.PAINTED_CINDER_BLOCK;
            case TRADERS_VAULT -> ModBlocks.CORRUGATED_METAL;
            case EL3A -> Blocks.SPRUCE_PLANKS;
            case OFFICE_MARKET -> ModBlocks.OFFICE_WALL;
        };
        Block floor = switch (outpost) {
            case BASE_ALPHA -> roll < 12 ? Blocks.CONCRETE.gray() : Blocks.CONCRETE.lightGray();
            case TRADERS_VAULT -> roll < 25 ? ModBlocks.CRACKED_CONCRETE : ModBlocks.HUB_CONCRETE;
            case EL3A -> roll < 20 ? ModBlocks.CRACKED_CONCRETE : ModBlocks.HUB_CONCRETE;
            case OFFICE_MARKET -> ModBlocks.OFFICE_CARPET;
        };
        column[FLOOR_Y] = state(letter == ',' ? outpost == Outpost.OFFICE_MARKET ? ModBlocks.DRY_RED_CARPET : ModBlocks.FADED_CARPET : floor);
        boolean loft = outpost == Outpost.EL3A && x >= LOFT_FROM && x <= LOFT_TO && z >= 5 && z <= 34;
        switch (letter) {
            case '#' -> {
                // Patched together from whatever there was.
                fill(column, STAND, ceiling, state(roll < 45 ? ModBlocks.CORRUGATED_METAL : roll < 75 ? ModBlocks.REBAR_CONCRETE : inner));
                column[STAND] = stripe;
            }
            case '=' -> {
                fill(column, STAND, ceiling, state(inner));
                column[STAND] = stripe;
            }
            case 'G' -> {
                fill(column, STAND, STAND + 3, state(ModBlocks.SECURITY_GATE));
                fill(column, STAND + 3, ceiling, state(ModBlocks.CORRUGATED_METAL));
            }
            case 'B' -> {
                column[STAND] = prop(ModBlocks.SCRAP_BARRICADE, outpost, x, z);
                if (roll < 45) column[STAND + 1] = prop(ModBlocks.SCRAP_BARRICADE, outpost, x, z);
            }
            case 'S' -> fill(column, STAND, STAND + 1 + roll % 2, state(ModBlocks.SANDBAGS));
            case 'c' -> column[STAND] = prop(ModBlocks.CAMP_COT, outpost, x, z);
            case 'u' -> column[STAND] = prop(ModBlocks.BUNK_BED, outpost, x, z);
            case 'l' -> column[STAND] = search(ModBlocks.STEEL_LOCKER, outpost, x, z, roll < 40);
            case 'k' -> {
                column[STAND] = search(ModBlocks.SUPPLY_CRATE, outpost, x, z, roll < 45);
                if (roll % 3 == 0) column[STAND + 1] = search(ModBlocks.SUPPLY_CRATE, outpost, x, z, false);
            }
            case 'h' -> fill(column, STAND, STAND + 2 + roll % 2, prop(ModBlocks.ARCHIVE_SHELF, outpost, x, z));
            case 't' -> {
                column[STAND] = state(ModBlocks.LONG_TABLE);
                if (roll < 18) column[STAND + 1] = state(Blocks.CANDLE);
            }
            case 'r' -> column[STAND] = prop(ModBlocks.OFFICE_CHAIR, outpost, x, z);
            case 'n' -> column[STAND] = state(ModBlocks.TRADE_COUNTER);
            case 'N' -> {
                column[STAND] = state(ModBlocks.TRADE_COUNTER);
                // Goods on the counter, cloth above it.
                if (roll < 14) column[STAND + 1] = prop(ModBlocks.TOOLBOX, outpost, x, z);
                else if (roll < 22) column[STAND + 1] = prop(ModBlocks.DEAD_MONITOR, outpost, x, z);
                column[STAND + 2] = state((x / 6 + z / 6) % 2 == 0 ? ModBlocks.STALL_AWNING : ModBlocks.BLUE_STALL_AWNING);
            }
            case 'C' -> {
                column[STAND] = prop(ModBlocks.OFFICE_DESK, outpost, x, z);
                column[STAND + 1] = prop(roll < 40 ? ModBlocks.CRT_MONITOR : ModBlocks.DEAD_MONITOR, outpost, x, z);
            }
            case 'w' -> column[STAND] = search(ModBlocks.WATER_COOLER, outpost, x, z, true);
            case 'd' -> column[STAND] = prop(ModBlocks.OIL_DRUM, outpost, x, z);
            case 'v' -> {
                BlockState machine = search(ModBlocks.VENDING_MACHINE, outpost, x, z, true);
                column[STAND] = machine;
                column[STAND + 1] = machine.setValue(VendingMachineBlock.HALF, DoubleBlockHalf.UPPER);
            }
            case 'f' -> column[STAND] = state(ModBlocks.FIRE_BARREL);
            case 'L' -> column[STAND] = prop(ModBlocks.FLOODLIGHT, outpost, x, z);
            case 'p' -> column[STAND] = state(ModBlocks.PLANTER);
            case 'g' -> column[STAND] = prop(ModBlocks.GENERATOR, outpost, x, z);
            case 'm' -> fill(column, STAND, STAND + 2, prop(ModBlocks.MEDICINE_SHELF, outpost, x, z));
            case 'b' -> column[STAND] = prop(ModBlocks.NOTICE_BOARD, outpost, x, z);
            case 'Z' -> column[STAND] = prop(ModBlocks.CAP_PRESS, outpost, x, z);
            case 's' -> column[STAND] = Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3);
            default -> { }
        }
        if (loft) loft(column, x, z, roll);
        int light = ceiling - 1;
        if (x % 6 == 2 && z % 6 == 2 && column[light].isAir()) {
            column[light] = ModBlocks.HANGING_LIGHT.defaultBlockState().setValue(AxisPropBlock.AXIS, z % 12 == 2 ? Direction.Axis.X : Direction.Axis.Z)
                    .setValue(FixtureBlock.LIT, true);
        }
    }

    private static void loft(BlockState[] column, int x, int z, int roll) {
        if (x == LOFT_FROM && z == LADDER_Z) {
            fill(column, STAND, LOFT_Y + 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
            return;
        }
        column[LOFT_Y] = state(ModBlocks.CATWALK_GRATE);
        int y = LOFT_Y + 1;
        if (x == LOFT_TO) column[y] = ModBlocks.CONCRETE_BARRIER.defaultBlockState().setValue(AxisPropBlock.AXIS, Direction.Axis.Z);
        else if (z == 20 && x != 8 && x != 9) fill(column, y, y + 3, state(Blocks.SPRUCE_PLANKS));
        else if (x == LOFT_FROM && z < 14 && z % 3 == 1) column[y] = side(ModBlocks.BUNK_BED, Direction.EAST);
        else if (x == LOFT_FROM && z > 22 && z % 3 == 0) column[y] = side(ModBlocks.CONTROL_DESK, Direction.EAST);
        else if (x == LOFT_FROM && z > 22 && z % 3 == 1 && roll < 60) column[y] = side(ModBlocks.FILING_CABINET, Direction.EAST).setValue(SearchableBlock.SEARCHED, roll > 25);
        else if (x == 8 && (z == 9 || z == 28)) column[y] = state(ModBlocks.LONG_TABLE);
    }

    private static BlockState side(Block block, Direction facing) {
        return block.defaultBlockState().setValue(PropBlock.FACING, facing);
    }

    private static BlockState prop(Block block, Outpost outpost, int x, int z) {
        return side(block, LevelBuilder.SIDES[OutpostPlan.front(outpost, x, z)]);
    }

    private static BlockState search(Block block, Outpost outpost, int x, int z, boolean full) {
        return prop(block, outpost, x, z).setValue(SearchableBlock.SEARCHED, !full);
    }

    private OutpostBuilder() {}
}
