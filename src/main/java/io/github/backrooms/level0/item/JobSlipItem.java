package io.github.backrooms.level0.item;

import io.github.backrooms.level0.world.Jobs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Torn off a notice board. Says what to do, and is what gets signed once it is done. */
public class JobSlipItem extends Item {
    public JobSlipItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer worker)) return InteractionResult.SUCCESS;
        Jobs.use(server, worker, player.getItemInHand(hand));
        return InteractionResult.SUCCESS_SERVER;
    }
}
