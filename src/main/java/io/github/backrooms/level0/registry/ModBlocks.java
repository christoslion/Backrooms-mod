package io.github.backrooms.level0.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.block.FlickeringLightBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    /** Every block item, in creative-tab order. */
    public static final List<Item> BLOCK_ITEMS = new ArrayList<>();

    /** Defined in data/backrooms_level0/block_sound_set/damp_carpet.json. */
    private static final ResourceKey<BlockSoundSet> DAMP_SOUNDS =
            ResourceKey.create(Registries.BLOCK_SOUND_SET, BackroomsMod.id("damp_carpet"));

    public static final Block DAMP_CARPET = block("damp_carpet", Block::new,
            p -> tough(p).sound(DAMP_SOUNDS).speedFactor(0.85F));
    public static final Block YELLOW_WALLPAPER = block("yellow_wallpaper", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block WALLPAPER_BASEBOARD = block("wallpaper_baseboard", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block DROP_CEILING_TILE = block("drop_ceiling_tile", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block FLUORESCENT_LIGHT = block("fluorescent_light", Block::new,
            p -> tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 14));
    public static final Block FLICKERING_FLUORESCENT_LIGHT = block("flickering_fluorescent_light", FlickeringLightBlock::new,
            p -> tough(p).sound(BlockSoundSets.GLASS).randomTicks()
                    .lightLevel(state -> state.getValue(FlickeringLightBlock.LIT) ? 13 : 0));
    public static final Block VENT_GRATE = block("vent_grate", Block::new,
            p -> tough(p).sound(BlockSoundSets.METAL));

    /** Very slow to mine, blast proof, and needs a pickaxe to drop anything. */
    private static BlockBehaviour.Properties tough(BlockBehaviour.Properties properties) {
        return properties.strength(30.0F, 1200.0F).requiresCorrectToolForDrops();
    }

    private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory,
            UnaryOperator<BlockBehaviour.Properties> settings) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, BackroomsMod.id(name));
        Block block = factory.apply(settings.apply(BlockBehaviour.Properties.of().setId(blockKey)));
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, BackroomsMod.id(name));
        Item item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        BLOCK_ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));
        return block;
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModBlocks() {}
}
