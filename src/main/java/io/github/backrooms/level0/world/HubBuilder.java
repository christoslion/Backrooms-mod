package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.FixtureBlock;
import io.github.backrooms.level0.block.LevelSignBlock;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.RoadMarkingBlock;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Turns {@link HubLayout} into blocks. Every door is a real iron door. Its button powers the wall
 * beside it, as buttons do, so opening and closing (and the sound of it) is plain redstone.
 */
final class HubBuilder {
    /** The symbol above a door. */
    static final int SIGN = STAND + 2;

    static void build(SublevelLayout layout, Set<Feature> features, BlockState[] column, int x, int z) {
        if (!HubLayout.isInside(x, z)) return;
        int roll = layout.hash(x, z, 30) % 100, across = HubLayout.across(x, z), depth = Math.abs(across) - HubLayout.HALF_WIDTH;
        boolean north = across < 0;
        column[FLOOR_Y - 2] = BEDROCK;
        fill(column, FLOOR_Y - 1, FLOOR_Y + 11, state(ModBlocks.TUNNEL_CONCRETE));
        int offset = HubLayout.doorOffset(x);
        HubLayout.Door door = door(features, x, north);
        if (HubLayout.isOpen(x, z)) {
            tunnel(layout, column, x, z, across, offset, roll);
            if (depth == 0 && offset == 1) column[STAND + 1] = control(door, north);
            if (depth == 0 && offset == -1) column[STAND + 2] = beacon(door, north);
            return;
        }
        if (offset != 0) return;
        if (depth == 1) {
            BlockState leaf = Blocks.IRON_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, north ? Direction.NORTH : Direction.SOUTH);
            column[STAND] = leaf;
            column[STAND + 1] = leaf.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
            column[SIGN] = sign(door);
        } else if (depth == 2) {
            fill(column, STAND, STAND + 2, beyond(door));
        }
    }

    private static void tunnel(SublevelLayout layout, BlockState[] column, int x, int z, int across, int offset, int roll) {
        int side = Math.abs(across), ceiling = FLOOR_Y + HubLayout.ceiling(across), slot = HubLayout.slot(x);
        fill(column, STAND, ceiling, AIR);
        if (side <= HubLayout.ROAD) {
            // Water stands in patches, not in single blocks.
            boolean wet = layout.hash(Math.floorDiv(x, 3), Math.floorDiv(z, 3), 31) % 100 < 7;
            column[FLOOR_Y - 1] = state(wet ? ModBlocks.WET_CONCRETE : roll < 5 ? ModBlocks.CRACKED_ASPHALT : ModBlocks.ASPHALT);
            column[FLOOR_Y] = wet && roll < 60 ? state(ModBlocks.PUDDLE)
                    : side == HubLayout.ROAD || side == 2 && Math.floorMod(x, 8) < 3 ? ModBlocks.ROAD_MARKING.defaultBlockState()
                            .setValue(PropBlock.FACING, Direction.EAST).setValue(RoadMarkingBlock.KIND, RoadMarkingBlock.Kind.LINE) : AIR;
        } else if (side == HubLayout.STEP) {
            column[FLOOR_Y] = state(Blocks.STONE_SLAB);
        } else {
            column[FLOOR_Y] = state(ModBlocks.TUNNEL_CONCRETE);
        }
        // Four fans in a row, three blocks long. None of them turns.
        if ((side == 2 || side == 5) && Math.floorMod(slot, 3) == 1 && offset >= -3 && offset <= -1) column[ceiling - 1] = state(ModBlocks.JET_FAN);
        // A lamp over every door, and one between every two. Cables run along the walls behind them.
        if (side == HubLayout.HALF_WIDTH && Math.floorMod(x, HubLayout.SPACING / 2) == 0) {
            column[ceiling - 1] = ModBlocks.SODIUM_LAMP.defaultBlockState().setValue(FixtureBlock.LIT, offset == 0 || roll >= 15);
        } else if (side == HubLayout.HALF_WIDTH - 1) {
            column[ceiling - 1] = ModBlocks.CONDUIT.defaultBlockState()
                    .setValue(PipeBlock.EAST, HubLayout.across(x + 1, z) == across).setValue(PipeBlock.WEST, HubLayout.across(x - 1, z) == across);
        }
    }

    // ------------------------------------------------------------------ what differs from door to door, see HubDoors

    /** A door to a level that is switched off looks like any other sealed door, and so does a secret one. See {@link HubDoors} for when that changes. */
    static HubLayout.Door door(Set<Feature> features, int x, boolean north) {
        HubLayout.Door door = HubLayout.door(x, north);
        return features.contains(door.feature()) && !door.isSecret() ? door : HubLayout.Door.SEALED;
    }

    static BlockState sign(HubLayout.Door door) {
        return ModBlocks.LEVEL_SIGN.defaultBlockState().setValue(LevelSignBlock.LEVEL, LevelSignBlock.Symbol.of(door));
    }

    /** A sealed door has a locked panel where the button should be. */
    static BlockState control(HubLayout.Door door, boolean north) {
        Direction inward = north ? Direction.SOUTH : Direction.NORTH;
        return door == HubLayout.Door.SEALED ? ModBlocks.LOCKED_SERVICE_PANEL.defaultBlockState().setValue(PropBlock.FACING, inward)
                : ModBlocks.DOOR_BUTTON.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, inward);
    }

    /** Green light beside every door that opens. */
    static BlockState beacon(HubLayout.Door door, boolean north) {
        return door == HubLayout.Door.SEALED ? AIR : ModBlocks.EXIT_SIGN.defaultBlockState().setValue(PropBlock.FACING, north ? Direction.SOUTH : Direction.NORTH);
    }

    static BlockState beyond(HubLayout.Door door) {
        return door == HubLayout.Door.SEALED ? state(ModBlocks.TUNNEL_CONCRETE)
                : ModBlocks.THRESHOLD.defaultBlockState().setValue(ThresholdBlock.TARGET, ThresholdBlock.Target.to(door.destination()));
    }

    private HubBuilder() {}
}
