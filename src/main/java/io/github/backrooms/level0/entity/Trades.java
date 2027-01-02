package io.github.backrooms.level0.entity;

import static io.github.backrooms.level0.registry.ModItems.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import io.github.backrooms.level0.registry.Act2Blocks;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.world.Outpost;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;

/**
 * What each outpost deals in. Prices are in stamped bottle caps, and everybody also buys a few things.
 * Every trader has the first two offers and a few of the others.
 */
final class Trades {
    private static final int EXTRA = 6;

    static void fill(MerchantOffers offers, Outpost outpost, long seed) {
        List<MerchantOffer> all = new ArrayList<>(switch (outpost) {
            // M.E.G.: whatever keeps people alive, at a fair price. This is also where caps are stamped.
            case BASE_ALPHA -> List.of(
                    sell(2, ALMOND_WATER, 1, 16), sell(1, BANDAGE, 2, 12),
                    buy(SCRAP_METAL, 4, 1), sell(1, Items.BREAD, 5, 12), sell(2, RATION_PACK, 1, 10), sell(1, CANNED_BEANS, 1, 12), sell(3, SPLINT, 1, 6), sell(3, PAINKILLERS, 1, 6),
                    sell(5, FLASHLIGHT, 1, 4), sell(2, BATTERY, 1, 8), sell(2, STICKY_TAPE, 1, 8), sell(2, FLARE, 2, 8), sell(8, LEVEL_KEY_1, 1, 3), sell(4, Items.LEATHER_CHESTPLATE, 1, 2), sell(4, Items.SHIELD, 1, 3));
            // Everything that somebody has pulled out of something, and more ammunition than is healthy.
            case TRADERS_VAULT -> List.of(
                    buy(CAR_PARTS, 1, 2), sell(7, PISTOL_ROUNDS, 16, 8),
                    buy(DEAD_BATTERY, 2, 3), buy(SCRAP_METAL, 3, 1), buy(Items.GOLD_INGOT, 1, 3), sell(8, SHOTGUN_SHELLS, 8, 8), sell(5, CAR_PARTS, 2, 6), sell(7, DEAD_BATTERY, 4, 6), sell(3, SCRAP_METAL, 6, 8),
                    sell(28, PISTOL, 1, 1), sell(44, SHOTGUN, 1, 1), sell(12, LIGHTNING_IN_A_BOTTLE, 1, 2), sell(14, LEVEL_KEY_0_7, 1, 2), sell(20, HUB_KEY, 1, 2), sell(6, Items.IRON_INGOT, 6, 6));
            // For those who would rather repair something, or board it up.
            case EL3A -> List.of(
                    sell(7, CROWBAR, 1, 3), buy(SCRAP_METAL, 4, 1),
                    sell(3, Act2Blocks.BARBED_WIRE, 4, 10), sell(5, Act2Blocks.STEEL_BARRICADE, 2, 8), sell(9, Act2Blocks.REINFORCED_DOOR, 1, 3), sell(2, ModBlocks.PIPE, 8, 10), sell(3, ModBlocks.VALVE_PIPE, 2, 8), sell(2, ModBlocks.SANDBAGS, 4, 8),
                    sell(6, CRANK_TORCH, 1, 4), sell(3, BATTERY, 2, 8), sell(9, FIRE_AXE, 1, 2), sell(7, Items.IRON_PICKAXE, 1, 3), sell(2, Items.COPPER_INGOT, 6, 8), sell(12, LEVEL_KEY_2, 1, 2), sell(10, RADIO_RECEIVER, 1, 3), sell(3, FIRESALT, 2, 8));
            // A bit of everything, and nobody asks where it comes from. That is what the price is for.
            case OFFICE_MARKET -> List.of(
                    buy(Items.PAPER, 12, 1), sell(3, Items.WRITABLE_BOOK, 1, 6),
                    sell(3, TORN_SCHEMATIC, 1, 6), sell(4, Items.MAP, 1, 4), sell(4, LUCKY_MILK, 1, 4), sell(8, WARPBERRIES, 2, 4), sell(12, ROYAL_RATION, 1, 2), sell(2, MELTED_MARSHMALLOW, 2, 6), sell(3, ALMOND_WATER, 1, 12), sell(1, Items.COOKIE, 6, 8),
                    sell(8, Act2Blocks.FRAMED_PHOTO, 1, 3), sell(14, Act2Blocks.BOOMBOX, 1, 2), sell(10, Act2Blocks.WARM_DESK_LAMP, 1, 3), sell(6, CASSETTE_RAIN, 1, 2), sell(36, PISTOL, 1, 1), sell(56, SHOTGUN, 1, 1), sell(12, MEDKIT, 1, 3), sell(18, LEVEL_KEY_4, 1, 2));
        });
        offers.addAll(all.subList(0, 2));
        List<MerchantOffer> rest = new ArrayList<>(all.subList(2, all.size()));
        Collections.shuffle(rest, new Random(seed));
        offers.addAll(rest.subList(0, EXTRA));
    }

    /** What is under the counter. Every trader of an outpost has the same. */
    static List<MerchantOffer> forRegulars(Outpost outpost) {
        return switch (outpost) {
            case BASE_ALPHA -> List.of(sell(9, MEDKIT, 1, 2), sell(4, TRAUMA_WRAP, 1, 4), sell(14, SUPER_ALMOND_WATER, 1, 2), sell(10, Items.IRON_CHESTPLATE, 1, 2));
            case TRADERS_VAULT -> List.of(sell(16, Items.DIAMOND, 1, 2), sell(9, CAR_PARTS, 4, 4), sell(16, REALITY_FRESHENER, 1, 2), sell(13, PISTOL_ROUNDS, 40, 3));
            case EL3A -> List.of(sell(16, Act2Blocks.SANITY_LAMP, 1, 2), sell(10, Act2Blocks.REPAIR_BENCH, 1, 2), sell(5, LIQUID_SILENCE, 1, 4), sell(16, LEVEL_KEY_3, 1, 2));
            case OFFICE_MARKET -> List.of(sell(20, ARIADNES_STRING, 1, 2), sell(24, SUPER_ALMOND_WATER, 2, 2), sell(20, LEVEL_KEY_5, 1, 2), sell(12, SHOTGUN_SHELLS, 8, 3));
        };
    }

    /** In the Snackrooms. Nobody down there wants to get rich. */
    static void snacks(MerchantOffers offers, long seed) {
        offers.addAll(List.of(sell(1, Items.COOKED_BEEF, 2, 8), sell(1, Items.BAKED_POTATO, 4, 12), sell(2, ALMOND_WATER, 2, 12), sell(1, Items.PUMPKIN_PIE, 2, 8), sell(3, LUCKY_MILK, 1, 3),
                sell(1, GREASY_MARSHMALLOW, 4, 8), buy(Items.WHEAT, 16, 1), buy(Items.CARROT, 12, 1)));
        if (seed % 2 == 0) offers.add(sell(6, Items.GOLDEN_CARROT, 4, 3));
    }

    /** At Bigrock Lake: what people need who live in the cold, and something to take to Kitty. */
    static void rosewood(MerchantOffers offers, long seed) {
        offers.addAll(List.of(sell(1, Items.COOKED_SALMON, 3, 8), sell(4, Items.LEATHER_CHESTPLATE, 1, 2), sell(2, Act2Blocks.ROSEWOOD_PLANKS, 16, 8), sell(2, Items.CAMPFIRE, 1, 4), sell(3, BANDAGE, 2, 6),
                sell(1, Items.FEATHER, 4, 6), buy(Items.COAL, 12, 1), buy(ALMOND_WATER, 3, 2)));
        offers.add(seed % 2 == 0 ? sell(6, Act2Blocks.PLUSH_BEAR, 1, 2) : sell(6, Act2Blocks.PLUSH_CAT, 1, 2));
    }

    /** What a trader pays for something, in stamped caps. */
    private static MerchantOffer buy(ItemLike wanted, int count, int caps) {
        return new MerchantOffer(new ItemCost(wanted, count), Optional.empty(), new ItemStack(STAMPED_BOTTLE_CAP, caps), 16, 1, 0.0F);
    }

    private static MerchantOffer sell(int caps, ItemLike goods, int amount, int stock) {
        return new MerchantOffer(new ItemCost(STAMPED_BOTTLE_CAP, caps), Optional.empty(), new ItemStack(goods, amount), stock, 1, 0.0F);
    }

    private Trades() {}
}
