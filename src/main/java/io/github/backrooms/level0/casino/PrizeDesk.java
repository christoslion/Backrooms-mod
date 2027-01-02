package io.github.backrooms.level0.casino;

import static io.github.backrooms.level0.registry.ModItems.*;

import java.util.Optional;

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

/** What the staff hands out for chips. The same for everybody, and never sold out: the house can afford it. */
public final class PrizeDesk implements Merchant {
    private final Entity clerk;
    private @Nullable Player guest;
    private MerchantOffers offers = new MerchantOffers();

    public PrizeDesk(Player guest, Entity clerk) {
        this.guest = guest;
        this.clerk = clerk;
        prize(HOTEL_CHIP, Chips.GOLD, HIGH_ROLLER_CHIP, 1);
        prize(HIGH_ROLLER_CHIP, 1, HOTEL_CHIP, Chips.GOLD);
        prize(HOTEL_CHIP, 3, ALMOND_WATER, 1);
        prize(HOTEL_CHIP, 12, PAINKILLERS, 2);
        prize(HIGH_ROLLER_CHIP, 2, ROYAL_RATION, 2);
        prize(HIGH_ROLLER_CHIP, 3, SHOTGUN_SHELLS, 8);
        prize(HIGH_ROLLER_CHIP, 3, PISTOL_ROUNDS, 16);
        prize(HIGH_ROLLER_CHIP, 4, MEDKIT, 1);
        prize(HIGH_ROLLER_CHIP, 5, LEVEL_KEY_5, 1);
        prize(HIGH_ROLLER_CHIP, 8, LUCKY_MILK, 3);
        prize(HIGH_ROLLER_CHIP, 12, Items.DIAMOND, 2);
        prize(HIGH_ROLLER_CHIP, 25, Items.TOTEM_OF_UNDYING, 1);
        prize(HIGH_ROLLER_CHIP, 60, Items.NETHERITE_INGOT, 1);
    }

    private void prize(ItemLike chip, int price, ItemLike prize, int count) {
        offers.add(new MerchantOffer(new ItemCost(chip, price), Optional.empty(), new ItemStack(prize, count), Integer.MAX_VALUE, 0, 0.0F));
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
        if (guest instanceof ServerPlayer winner && !offer.getResult().is(HOTEL_CHIP) && !offer.getResult().is(HIGH_ROLLER_CHIP)) ModTriggers.fire(winner, "took_a_prize");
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
