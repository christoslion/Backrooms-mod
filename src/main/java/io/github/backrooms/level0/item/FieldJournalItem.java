package io.github.backrooms.level0.item;

import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Opens the Field Journal. What is in it belongs to the player, so losing the book loses nothing. */
public class FieldJournalItem extends Item {
    /** Set by the client, because a server does not have screens. */
    public static Runnable openScreen = () -> {};

    public FieldJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) openScreen.run();
        player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F);
        if (player instanceof ServerPlayer reader) {
            ModTriggers.fire(reader, "opened_journal");
        }
        return InteractionResult.SUCCESS;
    }
}
