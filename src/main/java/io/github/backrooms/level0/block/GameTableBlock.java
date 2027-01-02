package io.github.backrooms.level0.block;

import io.github.backrooms.level0.casino.GameMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Sit down and play. Works wherever somebody puts it: the house is always there. */
public class GameTableBlock extends PropBlock {
    public enum Game { SLOTS, BLACKJACK, ROULETTE }

    private final Game game;

    public GameTableBlock(VoxelShape north, Game game, Properties properties) {
        super(north, properties);
        this.game = game;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ContainerLevelAccess access = ContainerLevelAccess.create(level, pos);
        player.openMenu(new SimpleMenuProvider((id, inventory, opener) -> switch (game) {
            case SLOTS -> new GameMenu.Slots(id, inventory, access);
            case BLACKJACK -> new GameMenu.Blackjack(id, inventory, access);
            case ROULETTE -> new GameMenu.Roulette(id, inventory, access);
        }, Component.translatable("container.backrooms_level0." + game.name().toLowerCase(java.util.Locale.ROOT))));
        return InteractionResult.SUCCESS;
    }
}
