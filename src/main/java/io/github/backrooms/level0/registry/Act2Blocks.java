package io.github.backrooms.level0.registry;

import io.github.backrooms.level0.block.AlmondStillBlock;
import io.github.backrooms.level0.block.AxisPropBlock;
import io.github.backrooms.level0.block.BalloonBlock;
import io.github.backrooms.level0.block.BarbedWireBlock;
import io.github.backrooms.level0.block.CashierBoothBlock;
import io.github.backrooms.level0.block.ComfortBlock;
import io.github.backrooms.level0.block.EggSacBlock;
import io.github.backrooms.level0.block.GameTableBlock;
import io.github.backrooms.level0.block.GrowRackBlock;
import io.github.backrooms.level0.block.HomeMarkerBlock;
import io.github.backrooms.level0.block.PartyCakeBlock;
import io.github.backrooms.level0.block.PinkComputerBlock;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.RailingBlock;
import io.github.backrooms.level0.block.ReinforcedDoorBlock;
import io.github.backrooms.level0.block.RepairBenchBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.ShapedBlock;
import io.github.backrooms.level0.block.SinkBlock;
import io.github.backrooms.level0.block.SlideBlock;
import io.github.backrooms.level0.block.SnackMachineBlock;
import io.github.backrooms.level0.block.TrimmedBlock;
import io.github.backrooms.level0.block.WormSoilBlock;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

/** Everything that Level 5 and the levels after it are built from. */
public final class Act2Blocks {
    // Level 5
    public static final Block HOTEL_WALLPAPER = ModBlocks.block("hotel_wallpaper", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block HOTEL_WAINSCOT = ModBlocks.block("hotel_wainscot", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block WALNUT_FLOOR = ModBlocks.block("walnut_floor", Block::new,
            p -> p.strength(30.0F, 1200.0F).sound(BlockSoundSets.WOOD));
    public static final Block HOTEL_CARPET = ModBlocks.block("hotel_carpet", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOL));
    public static final Block HOTEL_MARBLE = ModBlocks.block("hotel_marble", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block GILDED_CEILING = ModBlocks.block("gilded_ceiling", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.METAL));
    public static final Block SOOTY_BRICK = ModBlocks.block("sooty_brick", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block WALL_SCONCE = ModBlocks.block("wall_sconce", p -> new PropBlock(PropShapes.WALL_SCONCE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).noCollision().lightLevel(state -> 12));
    public static final Block HOTEL_CHANDELIER = ModBlocks.block("hotel_chandelier", p -> new ShapedBlock(PropShapes.HOTEL_CHANDELIER, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 15));
    public static final Block HOTEL_BED = ModBlocks.block("hotel_bed", p -> new PropBlock(PropShapes.HOTEL_BED, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block NIGHTSTAND_LAMP = ModBlocks.block("nightstand_lamp", p -> new PropBlock(PropShapes.NIGHTSTAND_LAMP, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD).lightLevel(state -> 11));
    public static final Block WARDROBE = ModBlocks.block("wardrobe", p -> new SearchableBlock(PropShapes.WARDROBE, "wardrobe", SoundEvents.CHEST_OPEN, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block VELVET_ARMCHAIR = ModBlocks.block("velvet_armchair", p -> new PropBlock(PropShapes.VELVET_ARMCHAIR, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOL));
    public static final Block HOTEL_DOOR = ModBlocks.block("hotel_door", p -> new PropBlock(PropShapes.HOTEL_DOOR, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block GRANDFATHER_CLOCK = ModBlocks.block("grandfather_clock", p -> new PropBlock(PropShapes.GRANDFATHER_CLOCK, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block HOTEL_PAINTING = ModBlocks.block("hotel_painting", p -> new PropBlock(PropShapes.HOTEL_PAINTING, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD).noCollision());
    public static final Block LUGGAGE_CART = ModBlocks.block("luggage_cart", p -> new PropBlock(PropShapes.LUGGAGE_CART, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block MAHJONG_TABLE = ModBlocks.block("mahjong_table", p -> new ShapedBlock(PropShapes.MAHJONG_TABLE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block VELVET_ROPE = ModBlocks.block("velvet_rope", p -> new RailingBlock(PropShapes.VELVET_ROPE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block BALCONY_RAILING = ModBlocks.block("balcony_railing", p -> new RailingBlock(PropShapes.BALCONY_RAILING, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block BOILER = ModBlocks.block("boiler", p -> new PropBlock(PropShapes.BOILER, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 9));

    // Level 5.1
    public static final Block CASINO_CARPET = ModBlocks.block("casino_carpet", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOL));
    public static final Block CASINO_WALL = ModBlocks.block("casino_wall", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block BAR_STOOL = ModBlocks.block("bar_stool", p -> new ShapedBlock(PropShapes.BAR_STOOL, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block SLOT_MACHINE = ModBlocks.block("slot_machine", p -> new GameTableBlock(PropShapes.SLOT_MACHINE, GameTableBlock.Game.SLOTS, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 8));
    public static final Block BLACKJACK_TABLE = ModBlocks.block("blackjack_table", p -> new GameTableBlock(PropShapes.BLACKJACK_TABLE, GameTableBlock.Game.BLACKJACK, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block ROULETTE_TABLE = ModBlocks.block("roulette_table", p -> new GameTableBlock(PropShapes.ROULETTE_TABLE, GameTableBlock.Game.ROULETTE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block CASHIER_BOOTH = ModBlocks.block("cashier_booth", p -> new CashierBoothBlock(PropShapes.CASHIER_BOOTH, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));

    // Level 5.2
    public static final Block FACADE_PLASTER = ModBlocks.block("facade_plaster", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));

    // Level 5.3
    public static final Block LIBRARY_MARBLE = ModBlocks.block("library_marble", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block DUSTY_BOOKCASE = ModBlocks.block("dusty_bookcase", p -> new SearchableBlock(PropShapes.DUSTY_BOOKCASE, "dusty_bookcase", SoundEvents.BOOK_PAGE_TURN.value(), p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block READING_DESK = ModBlocks.block("reading_desk", p -> new PropBlock(PropShapes.READING_DESK, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD).lightLevel(state -> 10));

    // Level 5.5
    public static final Block GRAVESTONE = ModBlocks.block("gravestone", p -> new PropBlock(PropShapes.GRAVESTONE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.STONE));

    // Level 6
    public static final Block COLD_CONCRETE = ModBlocks.block("cold_concrete", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));

    // Level 6.1
    public static final Block SNACK_TILE = ModBlocks.block("snack_tile", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block CHECKER_TILE = ModBlocks.block("checker_tile", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block DARK_SKYLIGHT = ModBlocks.block("dark_skylight", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 15));
    public static final Block SNACK_MACHINE = ModBlocks.block("snack_machine", p -> new SnackMachineBlock(PropShapes.SNACK_MACHINE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).randomTicks().lightLevel(state -> state.getValue(SnackMachineBlock.STOCK) > 0 ? 10 : 2));
    public static final Block FRIDGE = ModBlocks.block("fridge", p -> new SearchableBlock(PropShapes.FRIDGE, "fridge", SoundEvents.IRON_DOOR_OPEN, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block PANTRY_SHELF = ModBlocks.block("pantry_shelf", p -> new SearchableBlock(PropShapes.PANTRY_SHELF, "pantry_shelf", SoundEvents.BARREL_OPEN, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block CAFETERIA_TABLE = ModBlocks.block("cafeteria_table", p -> new ShapedBlock(PropShapes.CAFETERIA_TABLE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block DINER_SEAT = ModBlocks.block("diner_seat", p -> new PropBlock(PropShapes.DINER_SEAT, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOL));

    // Level 6.2
    public static final Block PINK_NEON = ModBlocks.block("pink_neon", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 9));
    public static final Block CYAN_NEON = ModBlocks.block("cyan_neon", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 9));
    public static final Block VIOLET_NEON = ModBlocks.block("violet_neon", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 9));
    public static final Block ORANGE_NEON = ModBlocks.block("orange_neon", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 9));

    // Level 6.3
    public static final Block VANTABLACK = ModBlocks.block("vantablack", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block ROTTEN_PAINT = ModBlocks.block("rotten_paint", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GRAVEL));
    public static final Block PALE_MOON = ModBlocks.block("pale_moon", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE).lightLevel(state -> 13));

    // Level 6.31
    public static final Block VANTAWHITE = ModBlocks.block("vantawhite", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block HANGING_VEIL = ModBlocks.block("hanging_veil", p -> new AxisPropBlock(PropShapes.HANGING_VEIL, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOL).noCollision());

    // Level 7 and everything below it
    public static final Block TAR = ModBlocks.block("tar", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.SLIME_BLOCK).speedFactor(0.55F).jumpFactor(0.7F));
    public static final Block RUSTED_HULL = ModBlocks.block("rusted_hull", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.METAL));
    public static final Block WET_PLANKS = ModBlocks.block("wet_planks", Block::new,
            p -> p.strength(30.0F, 1200.0F).sound(BlockSoundSets.WOOD));
    public static final Block LIGHTHOUSE_LAMP = ModBlocks.block("lighthouse_lamp", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 15));
    public static final Block DIM_MURK = ModBlocks.block("dim_murk", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 11));
    public static final Block RED_MURK = ModBlocks.block("red_murk", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 10));

    // Level 8
    public static final Block CAVE_LIMESTONE = ModBlocks.block("cave_limestone", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block GLOW_FUNGUS = ModBlocks.block("glow_fungus", p -> new ShapedBlock(PropShapes.GLOW_FUNGUS, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.FUNGUS).noCollision().lightLevel(state -> 9));
    public static final Block ROAD_MARKER = ModBlocks.block("road_marker", p -> new ShapedBlock(PropShapes.ROAD_MARKER, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 11));
    public static final Block EGG_SAC = ModBlocks.block("egg_sac", p -> new EggSacBlock(PropShapes.EGG_SAC, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.SLIME_BLOCK).noCollision());

    // Level 8.1
    public static final Block DEAD_BEDROCK = ModBlocks.block("dead_bedrock", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.DEEPSLATE));
    public static final Block WEEPING_STONE = ModBlocks.block("weeping_stone", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.DEEPSLATE));

    // The Sanctum
    public static final Block SANCTUM_BRICK = ModBlocks.block("sanctum_brick", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.DEEPSLATE_BRICKS));
    public static final Block SANCTUM_TILE = ModBlocks.block("sanctum_tile", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.DEEPSLATE_TILES));
    public static final Block ARGOS_EYE = ModBlocks.block("argos_eye", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE).lightLevel(state -> 12));
    public static final Block HALLOWED_SAND = ModBlocks.block("hallowed_sand", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.SAND));
    public static final Block BRONZE_RIM = ModBlocks.block("bronze_rim", p -> new ShapedBlock(PropShapes.BRONZE_RIM, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.COPPER));

    // Level 9
    public static final Block WHITE_SIDING = ModBlocks.block("white_siding", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block BLUE_SIDING = ModBlocks.block("blue_siding", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block YELLOW_SIDING = ModBlocks.block("yellow_siding", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block GREEN_SIDING = ModBlocks.block("green_siding", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block RED_SHINGLES = ModBlocks.block("red_shingles", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block GREY_SHINGLES = ModBlocks.block("grey_shingles", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block SIDEWALK = ModBlocks.block("sidewalk", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block STREET_LAMP = ModBlocks.block("street_lamp", p -> new ShapedBlock(PropShapes.STREET_LAMP, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 15));
    public static final Block DEAD_STREET_LAMP = ModBlocks.block("dead_street_lamp", p -> new ShapedBlock(PropShapes.DEAD_STREET_LAMP, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block MAILBOX = ModBlocks.block("mailbox", p -> new SearchableBlock(PropShapes.MAILBOX, "mailbox", SoundEvents.IRON_TRAPDOOR_OPEN, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block PICKET_FENCE = ModBlocks.block("picket_fence", p -> new RailingBlock(PropShapes.PICKET_FENCE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block SOFA = ModBlocks.block("sofa", p -> new PropBlock(PropShapes.SOFA, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOL));
    public static final Block KITCHEN_COUNTER = ModBlocks.block("kitchen_counter", p -> new SearchableBlock(PropShapes.KITCHEN_COUNTER, "kitchen_counter", SoundEvents.BARREL_OPEN, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));

    // Level 10
    public static final Block GOLDEN_WHEAT = ModBlocks.block("golden_wheat", p -> new ShapedBlock(PropShapes.GOLDEN_WHEAT, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.CROP).noCollision());
    public static final Block BARLEY = ModBlocks.block("barley", p -> new ShapedBlock(PropShapes.BARLEY, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.CROP).noCollision());
    public static final Block CANOLA = ModBlocks.block("canola", p -> new ShapedBlock(PropShapes.CANOLA, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.CROP).noCollision());
    public static final Block HEDGE = ModBlocks.block("hedge", Block::new,
            p -> ModBlocks.soft(p).sound(BlockSoundSets.GRASS));
    public static final Block BARN_PLANKS = ModBlocks.block("barn_planks", Block::new,
            p -> p.strength(30.0F, 1200.0F).sound(BlockSoundSets.WOOD));
    public static final Block WORM_SOIL = ModBlocks.block("worm_soil", p -> new WormSoilBlock(p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.GRAVEL));

    // Level 11
    public static final Block CANAL_BRICK = ModBlocks.block("canal_brick", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block SUBWAY_TILE = ModBlocks.block("subway_tile", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block MIRROR_GLASS = ModBlocks.block("mirror_glass", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS));
    public static final Block BARRED_WINDOW = ModBlocks.block("barred_window", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.METAL));
    public static final Block PARK_BENCH = ModBlocks.block("park_bench", p -> new PropBlock(PropShapes.PARK_BENCH, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block ORANGE_PANEL = ModBlocks.block("orange_panel", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block WHITE_PANEL = ModBlocks.block("white_panel", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));

    // For a fort of your own
    public static final Block REINFORCED_DOOR = ModBlocks.block("reinforced_door", ReinforcedDoorBlock::new,
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).strength(20.0F, 1200.0F));
    public static final Block STEEL_BARRICADE = ModBlocks.block("steel_barricade", p -> new AxisPropBlock(PropShapes.STEEL_BARRICADE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).strength(12.0F, 600.0F));
    public static final Block SANITY_LAMP = ModBlocks.block("sanity_lamp", p -> new ShapedBlock(PropShapes.SANITY_LAMP, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 15));
    public static final Block ALMOND_STILL = ModBlocks.block("almond_still", p -> new AlmondStillBlock(PropShapes.ALMOND_STILL, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.COPPER).randomTicks());
    public static final Block GROW_RACK = ModBlocks.block("grow_rack", p -> new GrowRackBlock(PropShapes.GROW_RACK, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).randomTicks().lightLevel(state -> 8));
    public static final Block REPAIR_BENCH = ModBlocks.block("repair_bench", p -> new RepairBenchBlock(PropShapes.REPAIR_BENCH, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block HOME_MARKER = ModBlocks.block("home_marker", p -> new HomeMarkerBlock(PropShapes.HOME_MARKER, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));

    // Sublimity
    public static final Block POOL_TILE = ModBlocks.block("pool_tile", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block BLUE_POOL_TILE = ModBlocks.block("blue_pool_tile", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block POOL_MOSAIC = ModBlocks.block("pool_mosaic", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block POOL_LIGHT = ModBlocks.block("pool_light", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 15));
    public static final Block RED_SLIDE = ModBlocks.block("red_slide", p -> new SlideBlock(PropShapes.RED_SLIDE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block YELLOW_SLIDE = ModBlocks.block("yellow_slide", p -> new SlideBlock(PropShapes.YELLOW_SLIDE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block BLUE_SLIDE = ModBlocks.block("blue_slide", p -> new SlideBlock(PropShapes.BLUE_SLIDE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));

    // Level Fun
    public static final Block PARTY_WALLPAPER = ModBlocks.block("party_wallpaper", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOL));
    public static final Block CONFETTI_CARPET = ModBlocks.block("confetti_carpet", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOL));
    public static final Block BOUNCY_RED = ModBlocks.block("bouncy_red", Block::new,
            p -> ModBlocks.soft(p).sound(BlockSoundSets.SLIME_BLOCK).bounceRestitution(1.05F).fallDistanceReduction(1.0F));
    public static final Block BOUNCY_YELLOW = ModBlocks.block("bouncy_yellow", Block::new,
            p -> ModBlocks.soft(p).sound(BlockSoundSets.SLIME_BLOCK).bounceRestitution(1.05F).fallDistanceReduction(1.0F));
    public static final Block BOUNCY_BLUE = ModBlocks.block("bouncy_blue", Block::new,
            p -> ModBlocks.soft(p).sound(BlockSoundSets.SLIME_BLOCK).bounceRestitution(1.05F).fallDistanceReduction(1.0F));
    public static final Block RED_BALLOON = ModBlocks.block("red_balloon", p -> new BalloonBlock(PropShapes.RED_BALLOON, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.WOOL).noCollision());
    public static final Block YELLOW_BALLOON = ModBlocks.block("yellow_balloon", p -> new BalloonBlock(PropShapes.YELLOW_BALLOON, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.WOOL).noCollision());
    public static final Block BLUE_BALLOON = ModBlocks.block("blue_balloon", p -> new BalloonBlock(PropShapes.BLUE_BALLOON, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.WOOL).noCollision());
    public static final Block PARTY_CAKE = ModBlocks.block("party_cake", p -> new PartyCakeBlock(PropShapes.PARTY_CAKE, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.WOOL));
    public static final Block BUNTING = ModBlocks.block("bunting", p -> new AxisPropBlock(PropShapes.BUNTING, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.WOOL).noCollision());

    // The Crimson Forest
    public static final Block CRIMSON_TURF = ModBlocks.block("crimson_turf", Block::new,
            p -> ModBlocks.soft(p).sound(BlockSoundSets.GRASS));
    public static final Block CRIMSON_SOIL = ModBlocks.block("crimson_soil", Block::new,
            p -> ModBlocks.soft(p).sound(BlockSoundSets.GRAVEL));
    public static final Block CRIMSON_FOLIAGE = ModBlocks.block("crimson_foliage", Block::new,
            p -> ModBlocks.soft(p).sound(BlockSoundSets.GRASS));
    public static final Block ROSEWOOD_LOG = ModBlocks.block("rosewood_log", RotatedPillarBlock::new,
            p -> p.strength(2.0F).sound(BlockSoundSets.WOOD));
    public static final Block ROSEWOOD_PLANKS = ModBlocks.block("rosewood_planks", Block::new,
            p -> p.strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD));

    // Kitty's House
    public static final Block KITTY_WALLPAPER = ModBlocks.block("kitty_wallpaper", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOL));
    public static final Block PINK_RUG = ModBlocks.block("pink_rug", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOL));
    public static final Block PLUSH_CAT = ModBlocks.block("plush_cat", p -> new PropBlock(PropShapes.PLUSH_CAT, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.WOOL));
    public static final Block PLUSH_BUNNY = ModBlocks.block("plush_bunny", p -> new PropBlock(PropShapes.PLUSH_BUNNY, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.WOOL));
    public static final Block PLUSH_BEAR = ModBlocks.block("plush_bear", p -> new PropBlock(PropShapes.PLUSH_BEAR, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.WOOL));
    public static final Block PATCHES_PLUSH = ModBlocks.block("patches_plush", p -> new PropBlock(PropShapes.PATCHES_PLUSH, p),
            p -> ModBlocks.soft(p).sound(BlockSoundSets.WOOL));
    public static final Block PINK_SINK = ModBlocks.block("pink_sink", p -> new SinkBlock(PropShapes.PINK_SINK, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block PINK_COMPUTER = ModBlocks.block("pink_computer", p -> new PinkComputerBlock(PropShapes.PINK_COMPUTER, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));

    // Level !
    public static final Block HOSPITAL_WALL = ModBlocks.block("hospital_wall", TrimmedBlock::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block HOSPITAL_FLOOR = ModBlocks.block("hospital_floor", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block EMERGENCY_LIGHT = ModBlocks.block("emergency_light", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 10));
    public static final Block GURNEY = ModBlocks.block("gurney", p -> new AxisPropBlock(PropShapes.GURNEY, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block BARBED_WIRE = ModBlocks.block("barbed_wire", p -> new BarbedWireBlock(PropShapes.BARBED_WIRE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).noCollision());
    public static final Block BOOMBOX = ModBlocks.block("boombox", p -> new ComfortBlock(PropShapes.BOOMBOX, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block WARM_DESK_LAMP = ModBlocks.block("warm_desk_lamp", p -> new ComfortBlock(PropShapes.WARM_DESK_LAMP, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> state.getValue(ComfortBlock.ON) ? 13 : 0));
    public static final Block FRAMED_PHOTO = ModBlocks.block("framed_photo", p -> new PropBlock(PropShapes.FRAMED_PHOTO, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD).noCollision());

    /** Calling this loads the class, which registers everything above. */
    static void register() {}

    private Act2Blocks() {}
}
