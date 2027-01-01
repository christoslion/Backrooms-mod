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
 * What each outpost deals in. Down here people pay with what they can use: Almond Water, scrap metal
 * and old batteries. Every trader has the first two offers and a few of the others.
 */
final class Trades {
    private static final int EXTRA = 5;

    static void fill(MerchantOffers offers, Outpost outpost, long seed) {
        List<MerchantOffer> all = new ArrayList<>(switch (outpost) {
            // M.E.G.: whatever keeps people alive, at a fair price.
            case BASE_ALPHA -> List.of(
                    offer(SCRAP_METAL, 4, ALMOND_WATER, 1, 12), offer(DEAD_BATTERY, 2, Items.REDSTONE, 6, 12),
                    offer(ALMOND_WATER, 1, Items.BREAD, 6, 12), offer(SCRAP_METAL, 6, FLASHLIGHT, 1, 4),
                    offer(SCRAP_METAL, 2, STICKY_TAPE, 1, 8), offer(ALMOND_WATER, 1, TORN_SCHEMATIC, 1, 6),
                    offer(SCRAP_METAL, 8, Items.IRON_CHESTPLATE, 1, 2), offer(SCRAP_METAL, 5, Items.SHIELD, 1, 3),
                    offer(Items.PAPER, 8, FIELD_JOURNAL, 1, 3), offer(ALMOND_WATER, 2, LEVEL_COMPASS, 1, 2));
            // B.N.T.G.: everything has its shelf, and its price.
            case TRADERS_VAULT -> List.of(
                    offer(SCRAP_METAL, 5, ALMOND_WATER, 1, 16), offer(ALMOND_WATER, 1, SCRAP_METAL, 3, 16),
                    offer(ALMOND_WATER, 6, LEVEL_KEY_1, 1, 3), offer(ALMOND_WATER, 8, LEVEL_KEY_2, 1, 2),
                    offer(ALMOND_WATER, 12, HUB_KEY, 1, 2), offer(ALMOND_WATER, 10, LEVEL_KEY_0_7, 1, 2),
                    offer(SCRAP_METAL, 10, CRANK_TORCH, 1, 4), offer(ALMOND_WATER, 10, SUPER_ALMOND_WATER, 1, 2),
                    offer(SCRAP_METAL, 12, Items.IRON_SWORD, 1, 2), offer(ALMOND_WATER, 3, Items.GOLDEN_CARROT, 3, 4));
            case EL3A -> List.of(
                    offer(DEAD_BATTERY, 3, ALMOND_WATER, 1, 12), offer(SCRAP_METAL, 4, FIRESALT, 2, 8),
                    offer(DEAD_BATTERY, 4, LIGHTNING_IN_A_BOTTLE, 1, 3), offer(ALMOND_WATER, 8, REALITY_FRESHENER, 1, 2),
                    offer(ALMOND_WATER, 10, LEVEL_KEY_3, 1, 2), offer(SCRAP_METAL, 3, Items.COPPER_INGOT, 6, 8),
                    offer(DEAD_BATTERY, 2, Items.GLOWSTONE_DUST, 4, 8), offer(SCRAP_METAL, 6, Items.IRON_PICKAXE, 1, 3),
                    offer(ALMOND_WATER, 3, LIQUID_SILENCE, 1, 4), offer(SCRAP_METAL, 3, Items.LEATHER_BOOTS, 1, 3));
            // Nobody asks where it comes from.
            case OFFICE_MARKET -> List.of(
                    offer(Items.PAPER, 16, ALMOND_WATER, 1, 12), offer(SCRAP_METAL, 5, ALMOND_WATER, 1, 12),
                    offer(ALMOND_WATER, 2, LUCKY_MILK, 1, 4), offer(ALMOND_WATER, 5, WARPBERRIES, 2, 4),
                    offer(ALMOND_WATER, 9, ARIADNES_STRING, 1, 2), offer(SCRAP_METAL, 4, CASSETTE_HUM, 1, 2),
                    offer(SCRAP_METAL, 4, CASSETTE_RAIN, 1, 2), offer(ALMOND_WATER, 7, ROYAL_RATION, 1, 2),
                    offer(ALMOND_WATER, 10, LEVEL_KEY_4, 1, 2), offer(DEAD_BATTERY, 2, MELTED_MARSHMALLOW, 2, 6));
        });
        offers.addAll(all.subList(0, 2));
        List<MerchantOffer> rest = new ArrayList<>(all.subList(2, all.size()));
        Collections.shuffle(rest, new Random(seed));
        offers.addAll(rest.subList(0, EXTRA));
    }

    private static MerchantOffer offer(ItemLike cost, int count, ItemLike result, int amount, int stock) {
        return new MerchantOffer(new ItemCost(cost, count), Optional.empty(), new ItemStack(result, amount), stock, 1, 0.0F);
    }

    private Trades() {}
}
