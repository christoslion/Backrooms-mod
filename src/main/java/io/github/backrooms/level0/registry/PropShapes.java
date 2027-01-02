package io.github.backrooms.level0.registry;

import static net.minecraft.world.level.block.Block.box;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Collision and selection boxes that follow the block models. The front faces north, or the block runs along x. */
final class PropShapes {
    static final VoxelShape OFFICE_DESK = shape(
            box(0, 13, 0, 16, 15, 16),
            box(1, 0, 1, 2, 13, 15),
            box(10, 0, 1, 15, 13, 15));
    static final VoxelShape OFFICE_CHAIR = shape(
            box(3, 7, 3, 13, 9, 13),
            box(3, 9, 12, 13, 16, 14),
            box(3, 0, 3, 13, 2, 13),
            box(7, 2, 7, 9, 7, 9));
    static final VoxelShape OVERTURNED_CHAIR = shape(
            box(3, 3, 7, 13, 13, 9),
            box(3, 0, 9, 13, 3, 16),
            box(3, 3, 1, 13, 13, 2),
            box(7, 7, 2, 9, 9, 7));
    static final VoxelShape FILING_CABINET = shape(box(2, 0, 2, 14, 16, 16));
    static final VoxelShape CRT_MONITOR = shape(
            box(4, 0, 7, 12, 4, 14),
            box(2, 3, 6, 14, 14, 15),
            box(2, 0, 1, 14, 1, 5));
    static final VoxelShape WATER_COOLER = shape(box(4, 0, 3, 12, 10, 13), box(5, 10, 5, 11, 16, 12));
    static final VoxelShape VENDING_MACHINE_LOWER = shape(box(1, 0, 2, 15, 16, 16));
    static final VoxelShape VENDING_MACHINE_UPPER = shape(box(1, 0, 2, 15, 15, 16));
    static final VoxelShape BREAKER_PANEL = shape(box(1, 1, 13, 14, 16, 16), box(1, 1, 8, 2, 15, 13));
    static final VoxelShape FUSE_BOX = shape(box(4, 4, 11, 12, 13, 16), box(7, 0, 14, 9, 16, 16));
    static final VoxelShape LOCKED_SERVICE_PANEL = shape(box(1, 0, 12, 15, 16, 16));
    static final VoxelShape EXIT_SIGN = shape(box(1, 5, 7, 15, 16, 9));
    static final VoxelShape SUPPLY_CRATE = shape(box(0, 0, 0, 16, 13, 16));
    static final VoxelShape OPENED_CRATE = shape(
            box(0, 0, 0, 16, 1, 16),
            box(0, 1, 0, 16, 11, 2),
            box(0, 1, 14, 16, 11, 16),
            box(0, 1, 2, 2, 11, 14),
            box(14, 1, 2, 16, 11, 14));
    static final VoxelShape FLATBED_TROLLEY = shape(box(1, 0, 0, 15, 6, 16), box(1, 6, 15, 15, 16, 16));
    static final VoxelShape OIL_DRUM = shape(box(1, 0, 3, 15, 16, 13), box(3, 0, 1, 13, 16, 15));
    static final VoxelShape TOOLBOX = shape(box(2, 0, 4, 14, 9, 12));
    static final VoxelShape UTILITY_MACHINE = shape(box(0, 0, 1, 16, 16, 16));
    static final VoxelShape GENERATOR = shape(
            box(0, 0, 0, 16, 2, 16),
            box(1, 2, 1, 15, 13, 15),
            box(13, 12, 6, 15, 16, 10));
    static final VoxelShape ANGEL_STATUE = shape(
            box(2, 0, 2, 14, 6, 14),
            box(5, 6, 4, 11, 16, 11),
            box(0, 10, 10, 16, 16, 12));
    static final VoxelShape STEEL_LOCKER = shape(box(1, 0, 3, 15, 16, 16));
    static final VoxelShape FLOODLIGHT = shape(box(7, 0, 7, 9, 5, 9), box(2, 5, 3, 14, 15, 13));
    static final VoxelShape SHOPPING_CART = shape(box(2, 0, 1, 14, 14, 13), box(2, 14, 13, 14, 16, 16));
    static final VoxelShape CAMP_COT = shape(box(0, 0, 0, 16, 9, 16));
    static final VoxelShape ARCHIVE_SHELF = shape(box(0, 0, 6, 16, 16, 16));
    static final VoxelShape SERVER_RACK = shape(box(0, 0, 1, 16, 16, 16));
    static final VoxelShape TRANSFORMER = shape(box(0, 0, 0, 16, 14, 16), box(2, 14, 6, 14, 16, 10));
    static final VoxelShape CONTROL_DESK = shape(box(0, 0, 3, 16, 11, 16), box(0, 11, 10, 16, 16, 16));
    static final VoxelShape PHOTOCOPIER = shape(box(0, 0, 2, 16, 15, 16));
    static final VoxelShape WALL_OUTLET = shape(box(5, 3, 15, 11, 11, 16));
    static final VoxelShape LIGHT_SWITCH = shape(box(5.5, 3, 14.6, 10.5, 11, 16));
    static final VoxelShape SCRAP_BARRICADE = shape(box(0, 0, 3, 16, 16, 10));
    static final VoxelShape BUNK_BED = shape(box(0, 0, 0, 16, 8, 16), box(0, 15, 0, 16, 16, 16));
    static final VoxelShape MEDICINE_SHELF = shape(box(0, 0, 7, 16, 16, 16));
    static final VoxelShape NOTICE_BOARD = shape(box(0, 0, 7, 16, 16, 10));
    static final VoxelShape CAP_PRESS = shape(box(2, 0, 2, 14, 3, 14), box(5, 3, 3, 11, 15, 13));
    static final VoxelShape WALL_SCONCE = shape(box(6, 4, 9, 10, 13, 16));
    static final VoxelShape HOTEL_BED = shape(box(0, 0, 0, 16, 10, 16));
    static final VoxelShape NIGHTSTAND_LAMP = shape(box(2, 0, 4, 14, 9, 16), box(4, 9, 6, 12, 16, 14));
    static final VoxelShape WARDROBE = shape(box(0, 0, 3, 16, 16, 16));
    static final VoxelShape VELVET_ARMCHAIR = shape(
            box(0, 0, 1, 16, 8, 15),
            box(1, 8, 11, 15, 16, 15),
            box(0, 8, 1, 3, 12, 13),
            box(13, 8, 1, 16, 12, 13));
    static final VoxelShape HOTEL_DOOR = shape(box(1, 0, 13, 15, 16, 16));
    static final VoxelShape GRANDFATHER_CLOCK = shape(box(3, 0, 6, 13, 16, 16));
    static final VoxelShape HOTEL_PAINTING = shape(box(0, 2, 15, 16, 16, 16));
    static final VoxelShape BOILER = shape(box(0, 0, 0, 16, 16, 16));
    static final VoxelShape LUGGAGE_CART = shape(box(1, 0, 1, 15, 15, 15));
    static final VoxelShape SLOT_MACHINE = shape(box(1, 0, 1, 15, 16, 16));
    static final VoxelShape ROULETTE_TABLE = shape(box(0, 0, 0, 16, 16, 16));
    static final VoxelShape BLACKJACK_TABLE = shape(box(0, 0, 0, 16, 15, 16));
    static final VoxelShape CASHIER_BOOTH = shape(box(0, 0, 0, 16, 16, 16));
    static final VoxelShape DUSTY_BOOKCASE = shape(box(0, 0, 1, 16, 16, 16));
    static final VoxelShape READING_DESK = shape(box(0, 0, 1, 16, 13, 15));
    static final VoxelShape GRAVESTONE = shape(box(0, 0, 8, 16, 16, 15));
    static final VoxelShape SNACK_MACHINE = shape(box(0, 0, 2, 16, 16, 16));
    static final VoxelShape FRIDGE = shape(box(0, 0, 2, 16, 16, 16));
    static final VoxelShape PANTRY_SHELF = shape(box(0, 0, 2, 16, 16, 16));
    static final VoxelShape DINER_SEAT = shape(box(1, 0, 3, 15, 10, 15), box(1, 10, 12, 15, 16, 16));
    static final VoxelShape MAILBOX = shape(box(4, 0, 3, 12, 16, 14));
    static final VoxelShape SOFA = shape(box(0, 0, 1, 16, 9, 15), box(0, 9, 11, 16, 16, 15));
    static final VoxelShape KITCHEN_COUNTER = shape(box(0, 0, 1, 16, 16, 16));
    static final VoxelShape PARK_BENCH = shape(box(0, 0, 3, 16, 8.5, 13), box(0, 8, 12, 16, 16, 13));
    static final VoxelShape ALMOND_STILL = shape(box(1, 0, 1, 15, 16, 15));
    static final VoxelShape GROW_RACK = shape(box(0, 0, 2, 16, 16, 14));
    static final VoxelShape GROW_RACK_1 = shape(box(0, 0, 2, 16, 16, 14));
    static final VoxelShape GROW_RACK_2 = shape(box(0, 0, 2, 16, 16, 14));
    static final VoxelShape GROW_RACK_3 = shape(box(0, 0, 2, 16, 16, 14));
    static final VoxelShape REPAIR_BENCH = shape(box(0, 0, 0, 16, 16, 16));
    static final VoxelShape HOME_MARKER = shape(box(2, 0, 9, 14, 16, 13));
    static final VoxelShape RED_SLIDE = shape(
            box(0, 0, 0, 16, 4, 16),
            box(0, 4, 4, 16, 8, 16),
            box(0, 8, 8, 16, 12, 16),
            box(0, 12, 12, 16, 16, 16),
            box(0, 0, 0, 1, 24, 16),
            box(15, 0, 0, 16, 24, 16));
    static final VoxelShape YELLOW_SLIDE = shape(
            box(0, 0, 0, 16, 4, 16),
            box(0, 4, 4, 16, 8, 16),
            box(0, 8, 8, 16, 12, 16),
            box(0, 12, 12, 16, 16, 16),
            box(0, 0, 0, 1, 24, 16),
            box(15, 0, 0, 16, 24, 16));
    static final VoxelShape BLUE_SLIDE = shape(
            box(0, 0, 0, 16, 4, 16),
            box(0, 4, 4, 16, 8, 16),
            box(0, 8, 8, 16, 12, 16),
            box(0, 12, 12, 16, 16, 16),
            box(0, 0, 0, 1, 24, 16),
            box(15, 0, 0, 16, 24, 16));
    static final VoxelShape PLUSH_CAT = shape(box(3, 0, 2, 13, 14, 10));
    static final VoxelShape PLUSH_BUNNY = shape(box(3, 0, 2, 13, 15, 10));
    static final VoxelShape PLUSH_BEAR = shape(box(3, 0, 2, 13, 13, 10));
    static final VoxelShape PINK_SINK = shape(box(1, 0, 3, 15, 14, 16));
    static final VoxelShape PINK_COMPUTER = shape(box(2, 0, 1, 14, 13, 15));
    static final VoxelShape PATCHES_PLUSH = shape(
            box(1, 0, 1, 15, 4, 15),
            box(2, 4, 2, 14, 7, 14),
            box(4, 7, 4, 12, 14, 12));
    static final VoxelShape HANGING_LIGHT = shape(box(0, 11, 5, 16, 13, 11), box(3, 13, 7, 13, 16, 9));
    static final VoxelShape RECESSED_LIGHT = shape(box(0, 14, 3, 16, 16, 13));
    static final VoxelShape SAGGING_CABLE = shape(box(0, 11, 7, 16, 15, 10));
    static final VoxelShape CUBICLE_PARTITION = shape(box(0, 0, 6.5, 16, 16, 9.5));
    static final VoxelShape BLACKED_OUT_WINDOW = shape(box(0, 0, 6, 16, 16, 10));
    static final VoxelShape WATCHING_WINDOW = shape(box(0, 0, 6, 16, 16, 10));
    static final VoxelShape DARK_FIXTURE = shape(box(0, 0, 3, 16, 2, 13));
    static final VoxelShape CONCRETE_BARRIER = shape(
            box(0, 0, 3, 16, 3, 13),
            box(0, 3, 5, 16, 7, 11),
            box(0, 7, 6, 16, 16, 10));
    static final VoxelShape SPEED_BUMP = shape(box(0, 0, 4, 16, 1, 12), box(0, 1, 6, 16, 2, 10));
    static final VoxelShape CLEARANCE_BAR = shape(box(0, 7, 7, 16, 10, 9));
    static final VoxelShape CLEAR_WINDOW = shape(box(0, 0, 6, 16, 16, 10));
    static final VoxelShape WINDOW_FRAME = shape(box(0, 0, 6, 16, 1, 10), box(0, 15, 6, 16, 16, 10));
    static final VoxelShape VELVET_ROPE = shape(box(0, 0, 6, 16, 16, 10));
    static final VoxelShape BALCONY_RAILING = shape(box(0, 0, 6, 16, 16, 10));
    static final VoxelShape HANGING_VEIL = shape(box(0, 0, 7, 16, 16, 9));
    static final VoxelShape PICKET_FENCE = shape(box(0, 0, 7, 16, 16, 10));
    static final VoxelShape STEEL_BARRICADE = shape(box(0, 0, 5, 16, 24, 12));
    static final VoxelShape BUNTING = shape(box(0, 10, 7, 16, 16, 9));
    static final VoxelShape GURNEY = shape(box(0, 0, 2, 16, 13, 14));
    static final VoxelShape LIVE_WIRE = shape(box(6, 2, 7, 10, 16, 10));
    static final VoxelShape REBAR = shape(box(2, 0, 3, 13, 16, 12));
    static final VoxelShape PUDDLE = shape(box(0, 0, 0, 16, 0.25, 16));
    static final VoxelShape BLACK_SLUDGE = shape(box(0, 0, 0, 16, 1, 16));
    static final VoxelShape BOLLARD = shape(box(5, 0, 5, 11, 14, 11));
    static final VoxelShape LONG_TABLE = shape(box(0, 13, 0, 16, 15, 16), box(5, 0, 5, 11, 13, 11));
    static final VoxelShape TRADE_COUNTER = shape(box(0, 0, 0, 16, 15, 16));
    static final VoxelShape DAMP_CARPET_STEP = shape(box(0, 0, 0, 16, 8, 16));
    static final VoxelShape CATWALK_GRATE = shape(box(0, 13, 0, 16, 16, 16));
    static final VoxelShape SANDBAGS = shape(box(0, 0, 1, 16, 16, 15));
    static final VoxelShape FIRE_BARREL = shape(box(2, 0, 2, 14, 14, 14));
    static final VoxelShape PLANTER = shape(box(0, 0, 0, 16, 8, 16));
    static final VoxelShape STALL_AWNING = shape(box(0, 5, 0, 16, 9, 16));
    static final VoxelShape BLUE_STALL_AWNING = shape(box(0, 5, 0, 16, 9, 16));
    static final VoxelShape SECURITY_GATE = shape(box(0, 0, 0, 16, 16, 16));
    static final VoxelShape FLARE = shape(box(4, 0, 7, 12, 2, 9));
    static final VoxelShape HOTEL_CHANDELIER = shape(box(1, 4, 1, 15, 16, 15));
    static final VoxelShape MAHJONG_TABLE = shape(box(0, 0, 0, 16, 15, 16));
    static final VoxelShape BAR_STOOL = shape(box(4, 0, 4, 12, 15, 12));
    static final VoxelShape CAFETERIA_TABLE = shape(box(0, 13, 0, 16, 15, 16), box(6, 0, 6, 10, 13, 10));
    static final VoxelShape GOLDEN_WHEAT = shape(box(0, 0, 0, 16, 16, 16));
    static final VoxelShape BARLEY = shape(box(0, 0, 0, 16, 16, 16));
    static final VoxelShape CANOLA = shape(box(0, 0, 0, 16, 16, 16));
    static final VoxelShape GLOW_FUNGUS = shape(box(2, 0, 2, 14, 8, 14));
    static final VoxelShape ROAD_MARKER = shape(box(6, 0, 6, 10, 13, 10));
    static final VoxelShape EGG_SAC = shape(box(2, 0, 2, 14, 12, 14));
    static final VoxelShape BRONZE_RIM = shape(box(0, 0, 0, 16, 8, 16));
    static final VoxelShape STREET_LAMP = shape(box(3, 0, 3, 13, 14, 13));
    static final VoxelShape DEAD_STREET_LAMP = shape(box(3, 0, 3, 13, 14, 13));
    static final VoxelShape SANITY_LAMP = shape(box(3, 0, 3, 13, 16, 13));
    static final VoxelShape RED_BALLOON = shape(box(4, 4, 4, 12, 16, 12));
    static final VoxelShape YELLOW_BALLOON = shape(box(4, 4, 4, 12, 16, 12));
    static final VoxelShape BLUE_BALLOON = shape(box(4, 4, 4, 12, 16, 12));
    static final VoxelShape PARTY_CAKE = shape(box(1, 0, 1, 15, 12, 15));
    static final VoxelShape BARBED_WIRE = shape(box(0, 0, 0, 16, 15, 16));
    static final VoxelShape BOOMBOX = shape(box(1, 0, 5, 15, 12.5, 11));
    static final VoxelShape WARM_DESK_LAMP = shape(box(4, 0, 4, 12, 15, 12));
    static final VoxelShape FRAMED_PHOTO = shape(box(3, 2, 14.5, 13, 14, 16));

    private static VoxelShape shape(VoxelShape first, VoxelShape... rest) {
        return Shapes.or(first, rest).optimize();
    }

    private PropShapes() {}
}
