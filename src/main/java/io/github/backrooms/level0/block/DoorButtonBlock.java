package io.github.backrooms.level0.block;

import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** The button beside a Hub door. Stays in long enough to walk through, then the door falls shut. */
public class DoorButtonBlock extends ButtonBlock {
    private static final int TICKS = 70;

    public DoorButtonBlock(Properties properties) {
        super(BlockSetType.IRON, TICKS, properties);
    }
}
