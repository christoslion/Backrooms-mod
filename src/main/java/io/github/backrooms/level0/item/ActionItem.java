package io.github.backrooms.level0.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** An item that does one thing on right-click. */
public class ActionItem extends Item {
    public interface Action {
        /** Returns whether anything happened. If not, the item is not used up. */
        boolean run(ServerLevel level, ServerPlayer player);
    }

    public enum Cost { NOTHING, DURABILITY, ONE_ITEM }

    private final Action action;
    private final Cost cost;
    private final int cooldown;
    private final @Nullable Item leftover;

    public ActionItem(Properties properties, Action action, Cost cost, int cooldown, @Nullable Item leftover) {
        super(properties);
        this.action = action;
        this.cost = cost;
        this.cooldown = cooldown;
        this.leftover = leftover;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        // The action may move the player to another level, so settle the cost only if it worked.
        if (!action.run(serverLevel, serverPlayer)) return InteractionResult.FAIL;

        player.getCooldowns().addCooldown(stack, cooldown);
        if (cost == Cost.DURABILITY) {
            stack.hurtAndBreak(1, player, hand);
        } else if (cost == Cost.ONE_ITEM && !player.hasInfiniteMaterials()) {
            stack.shrink(1);
            if (leftover != null) player.getInventory().placeItemBackInInventory(new ItemStack(leftover), Prediction.SERVER_ONLY);
        }
        return InteractionResult.SUCCESS_SERVER;
    }
}
