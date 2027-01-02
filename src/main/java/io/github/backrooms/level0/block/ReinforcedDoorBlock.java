package io.github.backrooms.level0.block;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Steel in front of wood. Opens by hand, and nothing down here has hands it would work for. */
public class ReinforcedDoorBlock extends DoorBlock {
    public ReinforcedDoorBlock(Properties properties) {
        super(BlockSetType.COPPER, properties);
    }
}
