package io.github.backrooms.level0.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.block.FlickeringLightBlock;
import io.github.backrooms.level0.block.LevelSignBlock;
import io.github.backrooms.level0.block.ParticleBlock;
import io.github.backrooms.level0.block.SparkingLightBlock;
import io.github.backrooms.level0.block.TapeBlock;
import io.github.backrooms.level0.block.ThresholdBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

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

    // Manila Room
    public static final Block MANILA_WALLPAPER = block("manila_wallpaper", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));

    // Red Rooms
    public static final Block CRIMSON_WALLPAPER = block("crimson_wallpaper", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block TALLIED_CRIMSON_WALLPAPER = block("tallied_crimson_wallpaper", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block STICKY_RED_CARPET = block("sticky_red_carpet", Block::new,
            p -> tough(p).sound(DAMP_SOUNDS).speedFactor(0.6F).jumpFactor(0.8F));
    public static final Block DARKROOM_LIGHT = block("darkroom_light", Block::new,
            p -> tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 9));

    // Level 0.1, Zenith Station
    public static final Block STATION_PANEL = block("station_panel", Block::new,
            p -> tough(p).sound(BlockSoundSets.METAL));
    public static final Block STATION_FLOOR = block("station_floor", Block::new,
            p -> tough(p).sound(BlockSoundSets.METAL));
    public static final Block STATION_LIGHT = block("station_light", Block::new,
            p -> tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 15));
    public static final Block EXPOSED_WIRING = block("exposed_wiring",
            p -> new ParticleBlock(p, ParticleTypes.ELECTRIC_SPARK, 4),
            p -> tough(p).sound(BlockSoundSets.METAL));

    // Level 0.2, Remodeled Mess
    public static final Block PAINTED_WALL = block("painted_wall", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block DRY_RED_CARPET = block("dry_red_carpet", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOL));

    // Level 0.3, The Icy Rooms
    public static final Block FROZEN_WALLPAPER = block("frozen_wallpaper", Block::new,
            p -> tough(p).sound(BlockSoundSets.GLASS));
    public static final Block FROSTED_CARPET = block("frosted_carpet", Block::new,
            p -> tough(p).sound(BlockSoundSets.SNOW));
    public static final Block RUSTY_VENT = block("rusty_vent",
            p -> new ParticleBlock(p, ParticleTypes.SNOWFLAKE, 2),
            p -> tough(p).sound(BlockSoundSets.METAL));

    // Level 0.5, Aquaclaustrophobic Infirmary
    public static final Block WATERLOGGED_WALLPAPER = block("waterlogged_wallpaper", Block::new,
            p -> tough(p).sound(DAMP_SOUNDS));
    public static final Block ROTTEN_WALL = block("rotten_wall", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block BLUE_FLUORESCENT_LIGHT = block("blue_fluorescent_light", SparkingLightBlock::new,
            p -> tough(p).sound(BlockSoundSets.GLASS).randomTicks()
                    .lightLevel(state -> state.getValue(FlickeringLightBlock.LIT) ? 11 : 0));

    // Level 0.7, The Reminiscence District
    public static final Block FADED_WALLPAPER = block("faded_wallpaper", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block FADED_CARPET = block("faded_carpet", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOL));

    // The Hub
    public static final Block HUB_CONCRETE = block("hub_concrete", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block ASPHALT = block("asphalt", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE).speedFactor(1.1F));
    public static final Block MARKED_ASPHALT = block("marked_asphalt", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE).speedFactor(1.1F));
    public static final Block INDUSTRIAL_LIGHT = block("industrial_light", Block::new,
            p -> tough(p).sound(BlockSoundSets.METAL).lightLevel(state -> 13));
    /** Object 50. As good as indestructible, and there is no friction on it at all. */
    public static final Block VOIDSTONE = block("voidstone", Block::new,
            p -> p.strength(100.0F, 3600000.0F).requiresCorrectToolForDrops().friction(0.99F)
                    .sound(BlockSoundSets.DEEPSLATE).pushReaction(PushReaction.IMMOVEABLE));
    /** No item: it is part of the building. */
    public static final Block LEVEL_SIGN = blockOnly("level_sign", LevelSignBlock::new,
            p -> p.strength(-1.0F, 3600000.0F).noLootTable().sound(BlockSoundSets.STONE).lightLevel(state -> 5));

    /** Placed by the Sticky Tape item. */
    public static final Block TAPE = blockOnly("tape", TapeBlock::new,
            p -> p.instabreak().noCollision().noOcclusion().noLootTable().sound(BlockSoundSets.WOOL)
                    .pushReaction(PushReaction.POPPED));

    /** No item on purpose: it is a portal, not a building block. */
    public static final Block THRESHOLD = blockOnly("threshold", ThresholdBlock::new,
            p -> p.strength(-1.0F, 3600000.0F).noCollision().noLootTable().noTerrainParticles());

    /** Very slow to mine, blast proof, and needs a pickaxe to drop anything. */
    private static BlockBehaviour.Properties tough(BlockBehaviour.Properties properties) {
        return properties.strength(30.0F, 1200.0F).requiresCorrectToolForDrops();
    }

    private static Block blockOnly(String name, Function<BlockBehaviour.Properties, Block> factory,
            UnaryOperator<BlockBehaviour.Properties> settings) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, BackroomsMod.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key,
                factory.apply(settings.apply(BlockBehaviour.Properties.of().setId(key))));
    }

    private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory,
            UnaryOperator<BlockBehaviour.Properties> settings) {
        Block block = blockOnly(name, factory, settings);

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, BackroomsMod.id(name));
        Item item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        BLOCK_ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));
        return block;
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModBlocks() {}
}
