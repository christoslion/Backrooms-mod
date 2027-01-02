package io.github.backrooms.level0.registry;

import io.github.backrooms.level0.block.AxisPropBlock;
import io.github.backrooms.level0.block.CashierBoothBlock;
import io.github.backrooms.level0.block.GameTableBlock;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.ShapedBlock;
import io.github.backrooms.level0.block.SnackMachineBlock;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

/** Everything that Level 5 and the levels after it are built from. */
public final class Act2Blocks {
    // Level 5
    public static final Block HOTEL_WALLPAPER = ModBlocks.block("hotel_wallpaper", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block HOTEL_WAINSCOT = ModBlocks.block("hotel_wainscot", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block WALNUT_FLOOR = ModBlocks.block("walnut_floor", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block HOTEL_CARPET = ModBlocks.block("hotel_carpet", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOL));
    public static final Block HOTEL_MARBLE = ModBlocks.block("hotel_marble", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.STONE));
    public static final Block GILDED_CEILING = ModBlocks.block("gilded_ceiling", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.METAL));
    public static final Block SOOTY_BRICK = ModBlocks.block("sooty_brick", Block::new,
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
    public static final Block VELVET_ROPE = ModBlocks.block("velvet_rope", p -> new AxisPropBlock(PropShapes.VELVET_ROPE, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL));
    public static final Block BALCONY_RAILING = ModBlocks.block("balcony_railing", p -> new AxisPropBlock(PropShapes.BALCONY_RAILING, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.WOOD));
    public static final Block BOILER = ModBlocks.block("boiler", p -> new PropBlock(PropShapes.BOILER, p),
            p -> ModBlocks.prop(p).sound(BlockSoundSets.METAL).lightLevel(state -> 9));

    // Level 5.1
    public static final Block CASINO_CARPET = ModBlocks.block("casino_carpet", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOL));
    public static final Block CASINO_WALL = ModBlocks.block("casino_wall", Block::new,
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
    public static final Block COLD_CONCRETE = ModBlocks.block("cold_concrete", Block::new,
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
    public static final Block ROTTEN_PAINT = ModBlocks.block("rotten_paint", Block::new,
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
            p -> ModBlocks.tough(p).sound(BlockSoundSets.WOOD));
    public static final Block LIGHTHOUSE_LAMP = ModBlocks.block("lighthouse_lamp", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 15));
    public static final Block DIM_MURK = ModBlocks.block("dim_murk", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 11));
    public static final Block RED_MURK = ModBlocks.block("red_murk", Block::new,
            p -> ModBlocks.tough(p).sound(BlockSoundSets.GLASS).lightLevel(state -> 10));

    /** Calling this loads the class, which registers everything above. */
    static void register() {}

    private Act2Blocks() {}
}
