package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.FixtureBlock;
import io.github.backrooms.level0.block.LevelSignBlock;
import io.github.backrooms.level0.block.PropBlock;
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
    private static final int CEILING_Y = FLOOR_Y + HubLayout.CEILING;

    static void build(SublevelLayout layout, Set<Feature> features, BlockState[] column, int x, int z) {
        if (!HubLayout.isInside(x, z)) return;
        int roll = layout.hash(x, z, 30) % 100;
        BlockState wall = state(roll < 22 ? ModBlocks.CRACKED_CONCRETE : roll < 30 ? ModBlocks.REBAR_CONCRETE : ModBlocks.HUB_CONCRETE);
        column[FLOOR_Y - 1] = BEDROCK;
        fill(column, FLOOR_Y, CEILING_Y + 3, wall);

        int offset = HubLayout.doorOffset(x), depth = Math.abs(z) - HubLayout.HALF_WIDTH;
        boolean north = z < 0;
        HubLayout.Door door = openDoor(features, HubLayout.door(x, north));
        Direction inward = north ? Direction.SOUTH : Direction.NORTH;
        if (HubLayout.isOpen(x, z)) {
            corridor(column, x, z, offset, roll);
            if (depth == 0 && offset == 1) {
                // A sealed door has a locked panel where the button should be.
                column[STAND + 1] = door == HubLayout.Door.SEALED
                        ? ModBlocks.LOCKED_SERVICE_PANEL.defaultBlockState().setValue(PropBlock.FACING, inward)
                        : ModBlocks.DOOR_BUTTON.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, inward);
            }
            return;
        }
        if (offset != 0) return;
        if (depth == 1) {
            BlockState leaf = Blocks.IRON_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, inward.getOpposite());
            column[STAND] = leaf;
            column[STAND + 1] = leaf.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
            column[STAND + 2] = ModBlocks.LEVEL_SIGN.defaultBlockState().setValue(LevelSignBlock.LEVEL, LevelSignBlock.Symbol.of(door));
        } else if (depth == 2 && door != HubLayout.Door.SEALED) {
            fill(column, STAND, STAND + 2, ModBlocks.THRESHOLD.defaultBlockState()
                    .setValue(ThresholdBlock.TARGET, ThresholdBlock.Target.to(door.destination)));
        }
    }

    private static void corridor(BlockState[] column, int x, int z, int offset, int roll) {
        fill(column, STAND, CEILING_Y, AIR);
        column[FLOOR_Y] = state(roll < 18 ? ModBlocks.WET_CONCRETE : ModBlocks.ASPHALT);
        if (roll < 12) column[STAND] = state(ModBlocks.PUDDLE);
        // One weak tube for every second pair of doors. Most of the corridor stays dark.
        boolean tube = offset == 0 && z == 0 && Math.floorMod(x, HubLayout.SPACING * 2) == 0;
        if (tube) {
            column[CEILING_Y - 1] = ModBlocks.HANGING_LIGHT.defaultBlockState().setValue(FixtureBlock.LIT, x == 0 || roll < 70);
        } else if (z == -1) {
            column[CEILING_Y - 1] = ModBlocks.PIPE.defaultBlockState()
                    .setValue(PipeBlock.EAST, HubLayout.isOpen(x + 1, z)).setValue(PipeBlock.WEST, HubLayout.isOpen(x - 1, z));
        } else if (z == 1 && roll < 30) {
            column[CEILING_Y - 1] = state(ModBlocks.SAGGING_CABLE);
        }
    }

    /** A door to a level that is switched off looks like any other sealed door. */
    private static HubLayout.Door openDoor(Set<Feature> features, HubLayout.Door door) {
        return features.contains(door.feature) ? door : HubLayout.Door.SEALED;
    }

    private HubBuilder() {}
}
