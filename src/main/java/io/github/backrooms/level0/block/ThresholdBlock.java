package io.github.backrooms.level0.block;

import io.github.backrooms.level0.world.HubLayout;
import io.github.backrooms.level0.world.Sublevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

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
        /** Out of the Backrooms, to the player's respawn point. */
        OUTSIDE("outside", null);

        private final String name;
        public final Sublevel sublevel;

        Target(String name, Sublevel sublevel) {
            this.name = name;
            this.sublevel = sublevel;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        public static Target of(HubLayout.Door door) {
            return switch (door) {
                case LEVEL_0_1 -> LEVEL_0_1;
                case LEVEL_0_5 -> LEVEL_0_5;
                case LEVEL_0_7 -> LEVEL_0_7;
                default -> LEVEL_0;
            };
        }

        public static Target to(Sublevel sublevel) {
            for (Target target : values()) {
                if (target.sublevel == sublevel && sublevel != null) return target;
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
