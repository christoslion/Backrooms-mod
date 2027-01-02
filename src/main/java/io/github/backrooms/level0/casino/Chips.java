package io.github.backrooms.level0.casino;

import io.github.backrooms.level0.registry.ModItems;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Counting, taking and paying out Hotel Chips. The golden ones are worth twenty of the red ones. */
public final class Chips {
    public static final int GOLD = 20;

    private static int value(ItemStack stack) {
        return stack.is(ModItems.HOTEL_CHIP) ? 1 : stack.is(ModItems.HIGH_ROLLER_CHIP) ? GOLD : 0;
    }

    public static int count(Player player) {
        Inventory inventory = player.getInventory();
        int sum = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) sum += value(inventory.getItem(i)) * inventory.getItem(i).getCount();
        return sum;
    }

    /** Takes exactly this much, giving change if necessary. Does nothing if it is not there. */
    public static boolean take(Player player, int amount) {
        if (count(player) < amount) return false;
        int left = amount - remove(player, ModItems.HOTEL_CHIP, amount);
        if (left > 0) {
            int gold = (left + GOLD - 1) / GOLD;
            remove(player, ModItems.HIGH_ROLLER_CHIP, gold);
            give(player, gold * GOLD - left);
        }
        return true;
    }

    private static int remove(Player player, Item item, int count) {
        Inventory inventory = player.getInventory();
        int removed = 0;
        for (int i = 0; i < inventory.getContainerSize() && removed < count; i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.is(item)) continue;
            int part = Math.min(stack.getCount(), count - removed);
            stack.shrink(part);
            removed += part;
        }
        return removed;
    }

    public static void give(Player player, int amount) {
        hand(player, ModItems.HIGH_ROLLER_CHIP, amount / GOLD);
        hand(player, ModItems.HOTEL_CHIP, amount % GOLD);
    }

    private static void hand(Player player, Item item, int count) {
        for (int left = count; left > 0; left -= 64) player.getInventory().placeItemBackInInventory(new ItemStack(item, Math.min(64, left)), Prediction.SERVER_ONLY);
    }

    private Chips() {}
}
