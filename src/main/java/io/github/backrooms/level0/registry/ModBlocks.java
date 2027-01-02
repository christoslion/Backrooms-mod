package io.github.backrooms.level0.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.block.AxisPropBlock;
import io.github.backrooms.level0.block.CapPressBlock;
import io.github.backrooms.level0.block.CarBlock;
import io.github.backrooms.level0.block.ClearWindowBlock;
import io.github.backrooms.level0.block.ConnectingPipeBlock;
import io.github.backrooms.level0.block.DoorButtonBlock;
import io.github.backrooms.level0.block.FixtureBlock;
import io.github.backrooms.level0.block.FireBarrelBlock;
import io.github.backrooms.level0.block.FlareBlock;
import io.github.backrooms.level0.block.FlickeringFixtureBlock;
import io.github.backrooms.level0.block.FlickeringLightBlock;
import io.github.backrooms.level0.block.FogBankBlock;
import io.github.backrooms.level0.block.GlowBlock;
import io.github.backrooms.level0.block.LeakingPipeBlock;
import io.github.backrooms.level0.block.LevelSignBlock;
import io.github.backrooms.level0.block.LiveWireBlock;
import io.github.backrooms.level0.block.ParticleBlock;
import io.github.backrooms.level0.block.NoticeBoardBlock;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.RampBlock;
import io.github.backrooms.level0.block.RoadMarkingBlock;
import io.github.backrooms.level0.block.RustyBarsBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.SecurityGateBlock;
import io.github.backrooms.level0.block.ShapedBlock;
import io.github.backrooms.level0.block.SludgeBlock;
import io.github.backrooms.level0.block.SparkingLightBlock;
import io.github.backrooms.level0.block.StencilBlock;
import io.github.backrooms.level0.block.GreyClockBlock;
import io.github.backrooms.level0.block.PentagramBlock;
import io.github.backrooms.level0.block.TapeBlock;
import io.github.backrooms.level0.block.TerminalBlock;
import io.github.backrooms.level0.block.TrimmedBlock;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.block.ValvePipeBlock;
import io.github.backrooms.level0.block.VendingMachineBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    private static final java.util.Set<String> FIREWOOD = java.util.Set.of("rosewood_log", "rosewood_planks", "barn_planks", "walnut_floor");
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
    public static final Block MANILA_WALLPAPER = block("manila_wallpaper", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));

    // Red Rooms
    public static final Block CRIMSON_WALLPAPER = block("crimson_wallpaper", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block TALLIED_CRIMSON_WALLPAPER = block("tallied_crimson_wallpaper", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block STICKY_RED_CARPET = block("sticky_red_carpet", Block::new,
            p -> tough(p).sound(DAMP_SOUNDS).speedFactor(0.6F).jumpFactor(0.8F));
    public static final Block DARKROOM_LIGHT = block("darkroom_light", Block::new,
            p -> tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 9));

    // Level 0.1, Zenith Station
    public static final Block STATION_PANEL = block("station_panel", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.METAL));
    public static final Block STATION_FLOOR = block("station_floor", Block::new,
            p -> tough(p).sound(BlockSoundSets.METAL));
    public static final Block STATION_LIGHT = block("station_light", Block::new,
            p -> tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 15));
    public static final Block EXPOSED_WIRING = block("exposed_wiring",
            p -> new ParticleBlock(p, ParticleTypes.ELECTRIC_SPARK, 4),
            p -> tough(p).sound(BlockSoundSets.METAL));

    // Level 0.2, Remodeled Mess
    public static final Block PAINTED_WALL = block("painted_wall", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block DRY_RED_CARPET = block("dry_red_carpet", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOL));

    // Level 0.3, The Icy Rooms
    public static final Block FROZEN_WALLPAPER = block("frozen_wallpaper", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.GLASS));
    public static final Block FROSTED_CARPET = block("frosted_carpet", Block::new,
            p -> tough(p).sound(BlockSoundSets.SNOW));
    public static final Block RUSTY_VENT = block("rusty_vent",
            p -> new ParticleBlock(p, ParticleTypes.SNOWFLAKE, 2),
            p -> tough(p).sound(BlockSoundSets.METAL));

    // Level 0.5, Aquaclaustrophobic Infirmary
    public static final Block WATERLOGGED_WALLPAPER = block("waterlogged_wallpaper", TrimmedBlock::new,
            p -> tough(p).sound(DAMP_SOUNDS));
    public static final Block ROTTEN_WALL = block("rotten_wall", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block BLUE_FLUORESCENT_LIGHT = block("blue_fluorescent_light", SparkingLightBlock::new,
            p -> tough(p).sound(BlockSoundSets.GLASS).randomTicks()
                    .lightLevel(state -> state.getValue(FlickeringLightBlock.LIT) ? 11 : 0));

    // Level 0.7, The Reminiscence District
    public static final Block FADED_WALLPAPER = block("faded_wallpaper", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block FADED_CARPET = block("faded_carpet", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOL));

    // The Hub
    public static final Block HUB_CONCRETE = block("hub_concrete", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block TUNNEL_CONCRETE = block("tunnel_concrete", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block ASPHALT = block("asphalt", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE).speedFactor(1.1F));
    public static final Block CRACKED_ASPHALT = block("cracked_asphalt", Block::new,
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

    // ---------------------------------------------------------------- Levels 1 to 4. Shapes are in PropShapes.

    public static final Block CRACKED_CONCRETE = block("cracked_concrete", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block REBAR_CONCRETE = block("rebar_concrete", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block PAINTED_CINDER_BLOCK = block("painted_cinder_block", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block BLUE_TILE = block("blue_tile", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block PRISTINE_TILE = block("pristine_tile", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOL));
    public static final Block DECAYED_TILE = block("decayed_tile", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOL));
    public static final Block CHALKY_CONCRETE = block("chalky_concrete", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block WHITE_BRICK = block("white_brick", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block STATION_BRICKS = block("station_bricks", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block GRAY_STATION_BRICKS = block("gray_station_bricks", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block OFFICE_WALL = block("office_wall", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.WOOD));
    public static final Block OFFICE_CARPET = block("office_carpet", Block::new,
            p -> tough(p).sound(BlockSoundSets.WOOL));
    public static final Block PALE_WALL = block("pale_wall", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block SHADED_WALL = block("shaded_wall", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block BRUTALIST_CONCRETE = block("brutalist_concrete", TrimmedBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block SKYSCRAPER_WINDOW = block("skyscraper_window", Block::new,
            p -> tough(p).sound(BlockSoundSets.GLASS));
    /** Covered in a film of water: nearly as slippery as ice. */
    public static final Block WET_CONCRETE = block("wet_concrete", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE).friction(0.94F));
    public static final Block DAMP_CONCRETE = block("damp_concrete", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE));

    // Pipes and cables
    public static final Block PIPE = block("pipe", p -> new ConnectingPipeBlock(6.0F, ConnectingPipeBlock.PIPES, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block FLANGED_PIPE = block("flanged_pipe", p -> new ConnectingPipeBlock(6.0F, ConnectingPipeBlock.PIPES, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block VALVE_PIPE = block("valve_pipe", p -> new ValvePipeBlock(6.0F, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block LEAKING_PIPE = block("leaking_pipe", p -> new LeakingPipeBlock(6.0F, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block CONDUIT = block("conduit", p -> new ConnectingPipeBlock(3.0F, ConnectingPipeBlock.CONDUITS, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block SAGGING_CABLE = block("sagging_cable", p -> new AxisPropBlock(PropShapes.SAGGING_CABLE, p),
            p -> prop(p).noCollision().sound(BlockSoundSets.WOOL));
    public static final Block LIVE_WIRE = block("live_wire", p -> new LiveWireBlock(PropShapes.LIVE_WIRE, p),
            p -> prop(p).noCollision().sound(BlockSoundSets.WOOL).lightLevel(state -> 6));

    // Lights
    /** The same fitting as below, but the tube is on its way out. */
    public static final Block FLICKERING_RECESSED_LIGHT = block("flickering_recessed_light", p -> new FlickeringFixtureBlock(PropShapes.RECESSED_LIGHT, p),
            p -> prop(p).sound(BlockSoundSets.GLASS).randomTicks()
                    .lightLevel(state -> state.getValue(FixtureBlock.LIT) ? 12 : 0));
    public static final Block HANGING_LIGHT = block("hanging_light", p -> new FixtureBlock(PropShapes.HANGING_LIGHT, p),
            p -> prop(p).sound(BlockSoundSets.GLASS).randomTicks()
                    .lightLevel(state -> state.getValue(FixtureBlock.LIT) ? 13 : 0));
    public static final Block RECESSED_LIGHT = block("recessed_light", p -> new FixtureBlock(PropShapes.RECESSED_LIGHT, p),
            p -> prop(p).sound(BlockSoundSets.GLASS).randomTicks()
                    .lightLevel(state -> state.getValue(FixtureBlock.LIT) ? 14 : 0));
    /** Hangs over the walkways of the Hub. Orange, like every tunnel at night. */
    public static final Block SODIUM_LAMP = block("sodium_lamp", p -> new FixtureBlock(Block.box(1.0, 8.5, 3.0, 15.0, 16.0, 13.0), p),
            p -> prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> state.getValue(FixtureBlock.LIT) ? 14 : 0));
    public static final Block JET_FAN = block("jet_fan", p -> new AxisPropBlock(Block.box(0.0, -7.0, -2.0, 16.0, 16.0, 18.0), p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block EXIT_SIGN = block("exit_sign", p -> new PropBlock(PropShapes.EXIT_SIGN, p),
            p -> prop(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 5));
    public static final Block FLOODLIGHT = block("floodlight", p -> new PropBlock(PropShapes.FLOODLIGHT, p),
            p -> prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 15));
    public static final Block DARK_FIXTURE = block("dark_fixture", p -> new AxisPropBlock(PropShapes.DARK_FIXTURE, p),
            p -> prop(p).sound(BlockSoundSets.GLASS));

    // Furniture and equipment
    public static final Block OFFICE_DESK = block("office_desk", p -> new PropBlock(PropShapes.OFFICE_DESK, p),
            p -> prop(p).sound(BlockSoundSets.WOOD));
    public static final Block OFFICE_CHAIR = block("office_chair", p -> new PropBlock(PropShapes.OFFICE_CHAIR, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block OVERTURNED_CHAIR = block("overturned_chair", p -> new PropBlock(PropShapes.OVERTURNED_CHAIR, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block FLATBED_TROLLEY = block("flatbed_trolley", p -> new PropBlock(PropShapes.FLATBED_TROLLEY, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block OIL_DRUM = block("oil_drum", p -> new PropBlock(PropShapes.OIL_DRUM, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block TOOLBOX = block("toolbox", p -> new PropBlock(PropShapes.TOOLBOX, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block UTILITY_MACHINE = block("utility_machine", p -> new PropBlock(PropShapes.UTILITY_MACHINE, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block GENERATOR = block("generator", p -> new PropBlock(PropShapes.GENERATOR, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block BREAKER_PANEL = block("breaker_panel", p -> new PropBlock(PropShapes.BREAKER_PANEL, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block FUSE_BOX = block("fuse_box", p -> new PropBlock(PropShapes.FUSE_BOX, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block LOCKED_SERVICE_PANEL = block("locked_service_panel", p -> new PropBlock(PropShapes.LOCKED_SERVICE_PANEL, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block ANGEL_STATUE = block("angel_statue", p -> new PropBlock(PropShapes.ANGEL_STATUE, p),
            p -> prop(p).sound(BlockSoundSets.STONE));
    public static final Block CRT_MONITOR = block("crt_monitor", p -> new TerminalBlock(PropShapes.CRT_MONITOR, p),
            p -> prop(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 3));
    public static final Block DEAD_MONITOR = block("dead_monitor", p -> new PropBlock(PropShapes.CRT_MONITOR, p),
            p -> prop(p).sound(BlockSoundSets.GLASS));
    public static final Block SUPPLY_CRATE = block("supply_crate",
            p -> new SearchableBlock(PropShapes.SUPPLY_CRATE, "supply_crate", SoundEvents.BARREL_OPEN, p),
            p -> prop(p).sound(BlockSoundSets.WOOD));
    public static final Block FILING_CABINET = block("filing_cabinet",
            p -> new SearchableBlock(PropShapes.FILING_CABINET, "filing_cabinet", SoundEvents.IRON_TRAPDOOR_OPEN, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block STEEL_LOCKER = block("steel_locker",
            p -> new SearchableBlock(PropShapes.STEEL_LOCKER, "steel_locker", SoundEvents.IRON_DOOR_OPEN, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block WATER_COOLER = block("water_cooler",
            p -> new SearchableBlock(PropShapes.WATER_COOLER, "water_cooler", SoundEvents.BOTTLE_FILL, p),
            p -> prop(p).sound(BlockSoundSets.GLASS));
    public static final Block VENDING_MACHINE = block("vending_machine",
            p -> new VendingMachineBlock(PropShapes.VENDING_MACHINE_LOWER, PropShapes.VENDING_MACHINE_UPPER, p),
            p -> prop(p).sound(BlockSoundSets.METAL)
                    .lightLevel(state -> state.getValue(VendingMachineBlock.HALF) == DoubleBlockHalf.UPPER ? 9 : 0));

    // Windows, walls and floors
    public static final Block CUBICLE_PARTITION = block("cubicle_partition", p -> new AxisPropBlock(PropShapes.CUBICLE_PARTITION, p),
            p -> prop(p).sound(BlockSoundSets.WOOL));
    public static final Block BLACKED_OUT_WINDOW = block("blacked_out_window", p -> new AxisPropBlock(PropShapes.BLACKED_OUT_WINDOW, p),
            p -> prop(p).sound(BlockSoundSets.GLASS));
    /** Never look too long at a window that is not blacked out. */
    public static final Block WATCHING_WINDOW = block("watching_window", p -> new AxisPropBlock(PropShapes.WATCHING_WINDOW, p),
            p -> prop(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 7));
    public static final Block RUSTY_BARRIER_BARS = block("rusty_barrier_bars", RustyBarsBlock::new,
            p -> tough(p).noOcclusion().sound(BlockSoundSets.METAL));
    public static final Block REBAR = block("rebar", p -> new ShapedBlock(PropShapes.REBAR, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block PUDDLE = block("puddle", p -> new ShapedBlock(PropShapes.PUDDLE, p),
            p -> p.instabreak().noCollision().noOcclusion().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block BLACK_SLUDGE = block("black_sludge", p -> new SludgeBlock(PropShapes.BLACK_SLUDGE, p),
            p -> prop(p).noCollision().sound(BlockSoundSets.SLIME_BLOCK));
    // ---------------------------------------------------------------- The garage, and everything else since 0.5.0

    public static final Block HAZARD_CONCRETE = block("hazard_concrete", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block SECTOR_STENCIL = block("sector_stencil", StencilBlock::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block GARAGE_RAMP = block("garage_ramp", RampBlock::new,
            p -> tough(p).noOcclusion().sound(BlockSoundSets.STONE));
    public static final Block ROAD_MARKING = block("road_marking", RoadMarkingBlock::new,
            p -> p.instabreak().noCollision().noOcclusion().sound(BlockSoundSets.STONE).pushReaction(PushReaction.POPPED));
    public static final Block CONCRETE_BARRIER = block("concrete_barrier", p -> new AxisPropBlock(PropShapes.CONCRETE_BARRIER, p),
            p -> prop(p).sound(BlockSoundSets.STONE));
    public static final Block BOLLARD = block("bollard", p -> new ShapedBlock(PropShapes.BOLLARD, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block SPEED_BUMP = block("speed_bump", p -> new AxisPropBlock(PropShapes.SPEED_BUMP, p),
            p -> prop(p).sound(BlockSoundSets.WOOL).speedFactor(0.8F));
    public static final Block CLEARANCE_BAR = block("clearance_bar", p -> new AxisPropBlock(PropShapes.CLEARANCE_BAR, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block SHOPPING_CART = block("shopping_cart", p -> new PropBlock(PropShapes.SHOPPING_CART, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block ROLLER_SHUTTER = block("roller_shutter", Block::new,
            p -> tough(p).sound(BlockSoundSets.METAL));
    /** No items: nobody is going to carry a car. */
    public static final Block RUSTED_CAR = blockOnly("rusted_car", p -> new CarBlock(new int[] {13, 21, 21, 15}, p),
            p -> prop(p).sound(BlockSoundSets.METAL).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block BLUE_CAR = blockOnly("blue_car", p -> new CarBlock(new int[] {13, 21, 21, 15}, p),
            p -> prop(p).sound(BlockSoundSets.METAL).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block WHITE_VAN = blockOnly("white_van", p -> new CarBlock(new int[] {20, 27, 27, 27}, p),
            p -> prop(p).sound(BlockSoundSets.METAL).pushReaction(PushReaction.IMMOVEABLE));
    public static final List<Block> CARS = List.of(RUSTED_CAR, BLUE_CAR, WHITE_VAN);

    public static final Block STAINED_CEILING_TILE = block("stained_ceiling_tile", Block::new,
            p -> tough(p).sound(BlockSoundSets.STONE));
    public static final Block DAMP_CARPET_STEP = block("damp_carpet_step", p -> new ShapedBlock(PropShapes.DAMP_CARPET_STEP, p),
            p -> tough(p).noOcclusion().sound(DAMP_SOUNDS).speedFactor(0.85F));
    public static final Block WALL_OUTLET = block("wall_outlet", p -> new PropBlock(PropShapes.WALL_OUTLET, p),
            p -> prop(p).noCollision().sound(BlockSoundSets.STONE));
    public static final Block LIGHT_SWITCH = block("light_switch", p -> new PropBlock(PropShapes.LIGHT_SWITCH, p),
            p -> prop(p).noCollision().sound(BlockSoundSets.STONE));
    public static final Block CORRUPTED_TILE = block("corrupted_tile", Block::new,
            p -> tough(p).sound(BlockSoundSets.GLASS));

    public static final Block CATWALK_GRATE = block("catwalk_grate", p -> new ShapedBlock(PropShapes.CATWALK_GRATE, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block TRANSFORMER = block("transformer", p -> new PropBlock(PropShapes.TRANSFORMER, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block CONTROL_DESK = block("control_desk", p -> new PropBlock(PropShapes.CONTROL_DESK, p),
            p -> prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 5));
    public static final Block SERVER_RACK = block("server_rack", p -> new PropBlock(PropShapes.SERVER_RACK, p),
            p -> prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 3));
    public static final Block PHOTOCOPIER = block("photocopier", p -> new PropBlock(PropShapes.PHOTOCOPIER, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block ARCHIVE_SHELF = block("archive_shelf", p -> new PropBlock(PropShapes.ARCHIVE_SHELF, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block LONG_TABLE = block("long_table", p -> new ShapedBlock(PropShapes.LONG_TABLE, p),
            p -> prop(p).sound(BlockSoundSets.WOOD));
    public static final Block TRADE_COUNTER = block("trade_counter", p -> new ShapedBlock(PropShapes.TRADE_COUNTER, p),
            p -> prop(p).sound(BlockSoundSets.WOOD));
    public static final Block CAMP_COT = block("camp_cot", p -> new PropBlock(PropShapes.CAMP_COT, p),
            p -> prop(p).sound(BlockSoundSets.WOOL));
    public static final Block CLEAR_WINDOW = block("clear_window", p -> new ClearWindowBlock(PropShapes.CLEAR_WINDOW, p),
            p -> prop(p).sound(BlockSoundSets.GLASS));
    public static final Block WINDOW_FRAME = block("window_frame", p -> new AxisPropBlock(PropShapes.WINDOW_FRAME, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    // Outposts
    public static final Block CORRUGATED_METAL = block("corrugated_metal", Block::new,
            p -> tough(p).sound(BlockSoundSets.METAL));
    public static final Block SCRAP_BARRICADE = block("scrap_barricade", p -> new PropBlock(PropShapes.SCRAP_BARRICADE, p),
            p -> prop(p).strength(12.0F, 60.0F).sound(BlockSoundSets.METAL));
    public static final Block SANDBAGS = block("sandbags", p -> new ShapedBlock(PropShapes.SANDBAGS, p),
            p -> prop(p).sound(BlockSoundSets.GRAVEL));
    public static final Block SECURITY_GATE = block("security_gate", SecurityGateBlock::new,
            p -> prop(p).strength(20.0F, 1200.0F).noCollision().sound(BlockSoundSets.METAL).lightLevel(state -> 6));
    public static final Block FIRE_BARREL = block("fire_barrel", p -> new FireBarrelBlock(PropShapes.FIRE_BARREL, p),
            p -> prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 15));
    public static final Block BUNK_BED = block("bunk_bed", p -> new PropBlock(PropShapes.BUNK_BED, p),
            p -> prop(p).sound(BlockSoundSets.METAL));
    public static final Block MEDICINE_SHELF = block("medicine_shelf", p -> new PropBlock(PropShapes.MEDICINE_SHELF, p),
            p -> prop(p).sound(BlockSoundSets.GLASS));
    public static final Block PLANTER = block("planter", p -> new ShapedBlock(PropShapes.PLANTER, p),
            p -> prop(p).sound(BlockSoundSets.WOOD));
    public static final Block NOTICE_BOARD = block("notice_board", p -> new NoticeBoardBlock(PropShapes.NOTICE_BOARD, p),
            p -> prop(p).sound(BlockSoundSets.WOOD));
    public static final Block STALL_AWNING = block("stall_awning", p -> new ShapedBlock(PropShapes.STALL_AWNING, p),
            p -> prop(p).sound(BlockSoundSets.WOOL));
    public static final Block BLUE_STALL_AWNING = block("blue_stall_awning", p -> new ShapedBlock(PropShapes.STALL_AWNING, p),
            p -> prop(p).sound(BlockSoundSets.WOOL));
    /** Found in outposts only, where it also is the only place it works. */
    public static final Block CAP_PRESS = block("cap_press", p -> new CapPressBlock(PropShapes.CAP_PRESS, p),
            p -> prop(p).sound(BlockSoundSets.ANVIL));
    /** No item of its own: the Flare places it. */
    public static final Block FLARE = blockOnly("flare", p -> new FlareBlock(PropShapes.FLARE, p),
            p -> p.instabreak().noCollision().noOcclusion().noLootTable().sound(BlockSoundSets.METAL).pushReaction(PushReaction.POPPED)
                    .lightLevel(state -> 15 - state.getValue(FlareBlock.STAGE) * 2));

    /** Looks solid. Is not. */
    public static final Block FOG_BANK = block("fog_bank", FogBankBlock::new,
            p -> p.instabreak().noCollision().noTerrainParticles().sound(BlockSoundSets.WOOL)
                    .lightLevel(state -> state.getValue(FogBankBlock.BRIGHT) ? 13 : 0));

    public static final Block DOOR_BUTTON = block("door_button", DoorButtonBlock::new,
            p -> p.strength(1.5F).noCollision().sound(BlockSoundSets.METAL).pushReaction(PushReaction.POPPED));

    /** Placed by the Sticky Tape item. */
    /** The edge of TH3 SH4DY GR3Y, and some of what is in it. Nothing gets through. */
    public static final Block STATIC = blockOnly("static", Block::new,
            p -> p.strength(-1.0F, 3600000.0F).noLootTable().sound(BlockSoundSets.GLASS).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block PENTAGRAM = blockOnly("pentagram", PentagramBlock::new,
            p -> p.instabreak().noCollision().noOcclusion().noLootTable().sound(BlockSoundSets.MUD).pushReaction(PushReaction.POPPED));
    public static final Block GREY_CLOCK = block("grey_clock", p -> new GreyClockBlock(Block.box(1.0, 1.0, 13.0, 15.0, 15.0, 16.0), p),
            p -> prop(p).sound(BlockSoundSets.WOOD).lightLevel(state -> state.getValue(GreyClockBlock.NIGHT) ? 6 : 0));
    public static final Block TAPE = blockOnly("tape", TapeBlock::new,
            p -> p.instabreak().noCollision().noOcclusion().noLootTable().sound(BlockSoundSets.WOOL)
                    .pushReaction(PushReaction.POPPED));

    /** No item: it is only ever the light of somebody's torch. */
    public static final Block GLOW = blockOnly("glow", GlowBlock::new,
            p -> p.replaceable().noCollision().noLootTable().air().lightLevel(state -> state.getValue(GlowBlock.LIGHT)));

    /** No item on purpose: it is a portal, not a building block. */
    public static final Block THRESHOLD = blockOnly("threshold", ThresholdBlock::new,
            p -> p.strength(-1.0F, 3600000.0F).noCollision().noLootTable().noTerrainParticles());

    /** Very slow to mine, blast proof, and needs a pickaxe to drop anything. */
    static BlockBehaviour.Properties tough(BlockBehaviour.Properties properties) {
        return properties.strength(30.0F, 1200.0F).requiresCorrectToolForDrops();
    }

    /** Equipment: not a full cube, and quicker to take apart than the building itself. */
    static BlockBehaviour.Properties prop(BlockBehaviour.Properties properties) {
        return properties.strength(4.0F, 30.0F).requiresCorrectToolForDrops().noOcclusion();
    }

    /** Things that grow, or that hands are enough for. */
    static BlockBehaviour.Properties soft(BlockBehaviour.Properties properties) {
        return properties.strength(0.4F);
    }

    private static Block blockOnly(String name, Function<BlockBehaviour.Properties, Block> factory,
            UnaryOperator<BlockBehaviour.Properties> settings) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, BackroomsMod.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key,
                factory.apply(settings.apply(BlockBehaviour.Properties.of().setId(key))));
    }

    /** Behaves like another block. Has no item. */
    static Block copy(String name, Function<BlockBehaviour.Properties, Block> factory, Block like, UnaryOperator<BlockBehaviour.Properties> settings) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, BackroomsMod.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(settings.apply(BlockBehaviour.Properties.ofFullCopy(like).setId(key))));
    }

    static Block block(String name, Function<BlockBehaviour.Properties, Block> factory,
            UnaryOperator<BlockBehaviour.Properties> settings) {
        Block block = blockOnly(name, factory, settings);

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, BackroomsMod.id(name));
        Item.Properties properties = new Item.Properties().setId(itemKey).useBlockDescriptionPrefix();
        if (FIREWOOD.contains(name)) properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
        Item item = new BlockItem(block, properties);
        BLOCK_ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));
        return block;
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {
        Act2Blocks.register();
    }

    private ModBlocks() {}
}
