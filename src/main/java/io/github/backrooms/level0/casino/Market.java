package io.github.backrooms.level0.casino;

import static io.github.backrooms.level0.registry.ModItems.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

/** What a {@link io.github.backrooms.level0.entity.Dealer} sells for Stamped Bottle Caps. Each has six things out of a longer list, and always the same ones. */
public final class Market implements Merchant {
    private final Entity clerk;
    private @Nullable Player guest;
    private MerchantOffers offers = new MerchantOffers();

    public Market(Player guest, Entity clerk, int place, int who) {
        this.guest = guest;
        this.clerk = clerk;
        List<Runnable> goods = new ArrayList<>(switch (place) {
            case 1 -> List.<Runnable>of(() -> sell(2, Items.BREAD, 4), () -> sell(3, CANNED_BEANS, 4), () -> sell(4, Items.HAY_BLOCK, 4), () -> sell(6, Items.WHEAT_SEEDS, 16), () -> sell(6, Items.BONE_MEAL, 16),
                    () -> sell(8, Items.HONEY_BOTTLE, 3), () -> sell(12, Items.GOLDEN_CARROT, 4), () -> buy(Items.WHEAT, 24, 2), () -> buy(Items.PUMPKIN, 6, 2));
            case 2 -> List.<Runnable>of(() -> sell(3, ALMOND_WATER, 2), () -> sell(5, Items.COOKED_BEEF, 6), () -> sell(6, BATTERY, 3), () -> sell(10, Items.PAPER, 12), () -> sell(14, AIR_CANISTER, 1),
                    () -> sell(20, MEDKIT, 1), () -> sell(24, LEVEL_KEY_11, 1), () -> sell(30, Items.SPYGLASS, 1), () -> buy(SCRAP_METAL, 6, 2), () -> buy(Items.GOLD_INGOT, 2, 3));
            default -> List.<Runnable>of(() -> sell(8, PISTOL_ROUNDS, 10), () -> sell(8, SHOTGUN_SHELLS, 5), () -> sell(26, PISTOL, 1), () -> sell(38, SHOTGUN, 1), () -> sell(10, PAINKILLERS, 2), () -> sell(12, LUCKY_MILK, 2),
                    () -> sell(16, REALITY_FRESHENER, 1), () -> sell(18, LIGHTNING_IN_A_BOTTLE, 2), () -> sell(28, SIGIL_OF_ARGOS, 1), () -> sell(30, HUB_KEY, 1), () -> sell(45, Items.DIAMOND, 2), () -> sell(6, HIGH_ROLLER_CHIP, 1), () -> buy(DEAD_BATTERY, 4, 3), () -> buy(Items.DIAMOND, 1, 12));
        });
        // The same person always has the same things.
        Collections.shuffle(goods, new Random(who));
        for (Runnable good : goods.subList(0, Math.min(6, goods.size()))) good.run();
    }

    private void sell(int caps, ItemLike goods, int count) {
        offers.add(new MerchantOffer(new ItemCost(STAMPED_BOTTLE_CAP, caps), Optional.empty(), new ItemStack(goods, count), 4, 0, 0.0F));
    }

    private void buy(ItemLike goods, int count, int caps) {
        offers.add(new MerchantOffer(new ItemCost(goods, count), Optional.empty(), new ItemStack(STAMPED_BOTTLE_CAP, caps), 4, 0, 0.0F));
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        guest = player;
    }

    @Override
    public @Nullable Player getTradingPlayer() {
        return guest;
    }

    @Override
    public MerchantOffers getOffers() {
        return offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        if (guest instanceof ServerPlayer customer) ModTriggers.fire(customer, "no_questions_asked");
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {}

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {}

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return ModSounds.CASINO_CHIPS;
    }

    @Override
    public boolean isClientSide() {
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return guest == player && clerk.isAlive() && player.distanceTo(clerk) < 8.0F;
    }
}
