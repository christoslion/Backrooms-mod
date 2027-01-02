package io.github.backrooms.level0.block;

import io.github.backrooms.level0.world.Sublevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

/**
 * The darkness in a doorway between levels. Like a Nether portal it has no item and cannot be mined;
 * {@link io.github.backrooms.level0.world.NoclipHandler} moves whoever stands in it.
 */
public class ThresholdBlock extends Block {
    public enum Target implements StringRepresentable {
        LEVEL_0("level_0", null),
        LEVEL_0_1("level_0_1", Sublevel.ZENITH),
        LEVEL_0_5("level_0_5", Sublevel.INFIRMARY),
        LEVEL_0_7("level_0_7", Sublevel.REMINISCENCE),
        THE_HUB("the_hub", Sublevel.HUB),
        LEVEL_1("level_1", Sublevel.LEVEL_1),
        LEVEL_1_1("level_1_1", Sublevel.CORRIDOR),
        LEVEL_1_3("level_1_3", Sublevel.MALIGNANCE),
        LEVEL_1_5("level_1_5", Sublevel.INVERTED),
        LEVEL_2("level_2", Sublevel.LEVEL_2),
        LEVEL_3("level_3", Sublevel.LEVEL_3),
        LEVEL_3_5("level_3_5", Sublevel.ELECTROPOLIS),
        LEVEL_4("level_4", Sublevel.LEVEL_4),
        LEVEL_5("level_5", Sublevel.LEVEL_5),
        LEVEL_5_1("level_5_1", Sublevel.CASINO),
        LEVEL_5_2("level_5_2", Sublevel.SCENIC_VIEWS),
        LEVEL_5_3("level_5_3", Sublevel.LIBRARY),
        LEVEL_5_5("level_5_5", Sublevel.MONASTERIES),
        /** Out of the Backrooms, to the player's respawn point. */
        OUTSIDE("outside", null);

        private final String name;
        public final @Nullable Sublevel sublevel;

        Target(String name, @Nullable Sublevel sublevel) {
            this.name = name;
            this.sublevel = sublevel;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        /** Null is Level 0. */
        public static Target to(@Nullable Sublevel sublevel) {
            if (sublevel == null) return LEVEL_0;
            for (Target target : values()) {
                if (target.sublevel == sublevel) return target;
            }
            throw new IllegalArgumentException("No doorway leads to " + sublevel);
        }
    }

    public static final EnumProperty<Target> TARGET = EnumProperty.create("target", Target.class);

    public ThresholdBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TARGET, Target.LEVEL_0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TARGET);
    }
}
