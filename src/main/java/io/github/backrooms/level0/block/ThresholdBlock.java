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
        LEVEL_6("level_6", Sublevel.LEVEL_6),
        LEVEL_6_1("level_6_1", Sublevel.SNACKROOMS),
        LEVEL_6_2("level_6_2", Sublevel.NEON_MAZE),
        LEVEL_6_3("level_6_3", Sublevel.VANTABLACK),
        LEVEL_6_31("level_6_31", Sublevel.PIERCE_THE_VEIL),
        LEVEL_7("level_7", Sublevel.LEVEL_7),
        LEVEL_7_6("level_7_6", Sublevel.EVACUATION),
        LEVEL_7_7("level_7_7", Sublevel.FORSAKEN_DEBRIS),
        LEVEL_7_8("level_7_8", Sublevel.IMPALED_OCEAN),
        HADAL_ZONE("hadal_zone", Sublevel.HADAL_ZONE),
        TARTAREAL_ZONE("tartareal_zone", Sublevel.TARTAREAL_ZONE),
        LEVEL_8("level_8", Sublevel.LEVEL_8),
        LEVEL_8_1("level_8_1", Sublevel.DEAD_CAVERNS),
        SANCTUM_SUBTERRANEOUS("sanctum_subterraneous", Sublevel.SANCTUM),
        LEVEL_9("level_9", Sublevel.LEVEL_9),
        LEVEL_9_2("level_9_2", Sublevel.BLACK_MARKET),
        LEVEL_10("level_10", Sublevel.LEVEL_10),
        LEVEL_10_2("level_10_2", Sublevel.HAY_BALE_HEAVEN),
        LEVEL_11("level_11", Sublevel.LEVEL_11),
        LEVEL_11_2("level_11_2", Sublevel.REFUGE),
        SUBLIMITY("sublimity", Sublevel.SUBLIMITY),
        LEVEL_FUN("level_fun", Sublevel.LEVEL_FUN),
        CRIMSON_FOREST("crimson_forest", Sublevel.CRIMSON_FOREST),
        LEVEL_974("level_974", Sublevel.KITTYS_HOUSE),
        LEVEL_RUN("level_run", Sublevel.LEVEL_RUN),
        LEVEL_0ZERO("level_0zero", Sublevel.GREY_JUNGLE),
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
