package io.github.backrooms.level0.entity;

import static io.github.backrooms.level0.registry.ModItems.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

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
            // M.E.G.: whatever keeps people alive, at a fair price.
            case BASE_ALPHA -> List.of(
                    buy(SCRAP_METAL, 4, 1), sell(2, ALMOND_WATER, 1, 16), buy(DEAD_BATTERY, 1, 1),
                    sell(1, BANDAGE, 2, 10), sell(3, SPLINT, 1, 6), sell(3, PAINKILLERS, 1, 6), sell(9, MEDKIT, 1, 2), sell(4, TRAUMA_WRAP, 1, 4),
                    sell(1, Items.BREAD, 5, 12), sell(2, RATION_PACK, 1, 10), sell(5, FLASHLIGHT, 1, 4), sell(2, BATTERY, 1, 8), sell(2, STICKY_TAPE, 1, 8),
                    sell(3, TORN_SCHEMATIC, 1, 6), sell(8, Items.IRON_CHESTPLATE, 1, 2), sell(4, Items.SHIELD, 1, 3), sell(2, FLARE, 2, 8), sell(3, PISTOL_ROUNDS, 6, 4));
            // B.N.T.G.: everything has its shelf, and its price.
            case TRADERS_VAULT -> List.of(
                    buy(SCRAP_METAL, 3, 1), buy(ALMOND_WATER, 1, 1), buy(Items.GOLD_INGOT, 1, 3),
                    sell(28, PISTOL, 1, 1), sell(4, PISTOL_ROUNDS, 8, 6), sell(44, SHOTGUN, 1, 1), sell(5, SHOTGUN_SHELLS, 4, 5),
                    sell(8, LEVEL_KEY_1, 1, 3), sell(12, LEVEL_KEY_2, 1, 2), sell(20, HUB_KEY, 1, 2), sell(14, LEVEL_KEY_0_7, 1, 2),
                    sell(7, CROWBAR, 1, 3), sell(9, FIRE_AXE, 1, 2), sell(6, CRANK_TORCH, 1, 4), sell(14, SUPER_ALMOND_WATER, 1, 2), sell(4, Items.GOLDEN_CARROT, 3, 4));
            case EL3A -> List.of(
                    buy(DEAD_BATTERY, 2, 3), buy(SCRAP_METAL, 4, 1), sell(3, BATTERY, 2, 8),
                    sell(3, FIRESALT, 2, 8), sell(12, LIGHTNING_IN_A_BOTTLE, 1, 3), sell(16, REALITY_FRESHENER, 1, 2), sell(16, LEVEL_KEY_3, 1, 2),
                    sell(2, Items.COPPER_INGOT, 6, 8), sell(2, Items.GLOWSTONE_DUST, 4, 8), sell(7, Items.IRON_PICKAXE, 1, 3), sell(5, LIQUID_SILENCE, 1, 4),
                    sell(3, Items.LEATHER_BOOTS, 1, 3), sell(7, CROWBAR, 1, 3), sell(5, SHOTGUN_SHELLS, 4, 4), sell(1, BANDAGE, 2, 8), sell(2, RATION_PACK, 1, 10));
            // Nobody asks where it comes from.
            case OFFICE_MARKET -> List.of(
                    buy(Items.PAPER, 12, 1), buy(SCRAP_METAL, 4, 1), buy(CASSETTE_STEPS, 1, 6),
                    sell(3, LUCKY_MILK, 1, 4), sell(6, WARPBERRIES, 2, 4), sell(18, ARIADNES_STRING, 1, 2), sell(6, CASSETTE_HUM, 1, 2), sell(6, CASSETTE_RAIN, 1, 2),
                    sell(10, ROYAL_RATION, 1, 2), sell(18, LEVEL_KEY_4, 1, 2), sell(2, MELTED_MARSHMALLOW, 2, 6), sell(2, ALMOND_WATER, 1, 12), sell(1, CANNED_BEANS, 1, 12),
                    sell(32, PISTOL, 1, 1), sell(4, PISTOL_ROUNDS, 7, 5), sell(8, MEDKIT, 1, 2), sell(3, PAINKILLERS, 1, 5), sell(2, FLARE, 2, 6), sell(1, Items.COOKIE, 6, 8));
        });
        offers.addAll(all.subList(0, 2));
        List<MerchantOffer> rest = new ArrayList<>(all.subList(2, all.size()));
        Collections.shuffle(rest, new Random(seed));
        offers.addAll(rest.subList(0, EXTRA));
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
