package io.github.backrooms.level0.block;

import java.util.Locale;

import io.github.backrooms.level0.world.HubLayout;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** The symbol carved above a door in the Hub. Part of the building, so it has no item. */
public class LevelSignBlock extends Block {
    /** {@link HubLayout.Door} as a block state property. */
    public enum Symbol implements StringRepresentable {
        LEVEL_0, LEVEL_0_1, LEVEL_0_5, LEVEL_0_7, LEVEL_1, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6, LEVEL_7, LEVEL_8, LEVEL_9, LEVEL_10, LEVEL_11, SEALED;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Symbol of(HubLayout.Door door) {
            return valueOf(door.name());
        }
    }

    public static final EnumProperty<Symbol> LEVEL = EnumProperty.create("level", Symbol.class);

    public LevelSignBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LEVEL, Symbol.SEALED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }
}
