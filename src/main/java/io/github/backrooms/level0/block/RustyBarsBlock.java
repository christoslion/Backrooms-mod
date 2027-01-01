package io.github.backrooms.level0.block;

import net.minecraft.world.level.block.IronBarsBlock;

/** Level 3's white bars. Exists because the vanilla constructor is protected. */
public class RustyBarsBlock extends IronBarsBlock {
    public RustyBarsBlock(Properties properties) {
        super(properties);
    }
}
