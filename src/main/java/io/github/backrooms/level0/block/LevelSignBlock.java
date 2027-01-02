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
    /** {@link HubLayout.Door#symbol()} as a block state property. */
    public enum Symbol implements StringRepresentable {
        LEVEL_0, LEVEL_0_1, LEVEL_0_5, LEVEL_0_7, LEVEL_1, LEVEL_1_1, LEVEL_1_3, LEVEL_1_5, LEVEL_2, LEVEL_3, LEVEL_3_5, LEVEL_4,
        LEVEL_5, LEVEL_5_1, LEVEL_5_2, LEVEL_5_3, LEVEL_5_5, LEVEL_6, LEVEL_6_1, LEVEL_6_2, LEVEL_6_3, LEVEL_6_31, LEVEL_7, LEVEL_7_6, LEVEL_7_7,
        HADAL_ZONE, TARTAREAL_ZONE, LEVEL_8, LEVEL_9, LEVEL_10, LEVEL_11, SUBLIMITY, LEVEL_FUN, CRIMSON_FOREST, LEVEL_0ZERO, SEALED;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Symbol of(HubLayout.Door door) {
            return valueOf(door.symbol().toUpperCase(Locale.ROOT));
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
