package io.github.backrooms.level0.casino;

import java.util.Random;

import io.github.backrooms.level0.block.GameTableBlock;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.ModMenus;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/**
 * A game against the house. The server decides everything and the screen only shows numbers: what the
 * player can press comes back as a button id.
 */
public abstract class GameMenu extends AbstractContainerMenu {
    /** Shared by all games: chips in the player's pockets, ticks until something is decided, and what was won last. */
    public static final int CHIPS = 0, BUSY = 1, WON = 2, FIRST = 3;
    private static final int MOST = 30000;

    public final SimpleContainerData data;
    private final ContainerLevelAccess access;
    private final Player player;
    final Random random = new Random();

    GameMenu(MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access, int size) {
        super(type, id);
        this.access = access;
        this.player = inventory.player;
        this.data = new SimpleContainerData(FIRST + size);
        data.set(WON, -1);
        addDataSlots(data);
        if (player instanceof ServerPlayer) data.set(CHIPS, Math.min(MOST, Chips.count(player)));
    }

    public final int get(int index) {
        return data.get(index);
    }

    /** Pays the stake, or says that there is not enough. */
    final boolean stake(int amount) {
        if (!Chips.take(player, amount)) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.casino.broke"));
            return false;
        }
        data.set(WON, -1);
        return true;
    }

    final void pay(int amount) {
        data.set(WON, amount);
        if (amount <= 0) {
            sound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.7F, 0.6F);
            return;
        }
        Chips.give(player, amount);
        sound(ModSounds.CASINO_WIN, 1.0F, 1.0F);
        if (player instanceof ServerPlayer winner) {
            ModTriggers.fire(winner, "won_at_casino");
            if (amount >= 200) ModTriggers.fire(winner, "broke_the_bank");
        }
    }

    final void sound(SoundEvent sound, float volume, float pitch) {
        access.execute((level, pos) -> level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch));
    }

    /** The eye has seen the player. That costs more than chips. */
    final void curse(int eyes) {
        if (!(player instanceof ServerPlayer victim)) return;
        Sanity.change(victim, eyes == 3 ? -45.0F : -14.0F);
        Journal.hazard(victim, "curse");
        if (eyes == 3) {
            victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 12));
            victim.sendOverlayMessage(Component.translatable("message.backrooms_level0.casino.cursed"));
            ModTriggers.fire(victim, "cursed_pull");
        }
        sound(ModSounds.PLAYER_WHISPER, 0.9F, 0.7F);
    }

    /** Called when {@link #BUSY} has run out. */
    abstract void decide();

    abstract boolean press(int button);

    @Override
    public final boolean clickMenuButton(Player player, int button) {
        return !(player instanceof ServerPlayer) || data.get(BUSY) == 0 && press(button);
    }

    /** Once per tick on the server, while the screen is open. */
    @Override
    public void broadcastChanges() {
        if (player instanceof ServerPlayer) {
            if (data.get(BUSY) > 0) {
                data.set(BUSY, data.get(BUSY) - 1);
                if (data.get(BUSY) == 0) decide();
                else if (data.get(BUSY) % 4 == 0) sound(ModSounds.CASINO_TICK, 0.5F, 1.4F - data.get(BUSY) * 0.008F);
            }
            data.set(CHIPS, Math.min(MOST, Chips.count(player)));
        }
        super.broadcastChanges();
    }

    /** Whoever walks away in the middle of a round has lost the stake. */
    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).getBlock() instanceof GameTableBlock && player.isWithinBlockInteractionRange(pos, 4.0), true);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    // ------------------------------------------------------------------ the three games

    public static final class Slots extends GameMenu {
        public static final int REELS = FIRST, LAST_STAKE = FIRST + 3, LOW = 1, HIGH = 10;

        public Slots(int id, Inventory inventory) {
            this(id, inventory, ContainerLevelAccess.NULL);
        }

        public Slots(int id, Inventory inventory, ContainerLevelAccess access) {
            super(ModMenus.SLOTS, id, inventory, access, 4);
        }

        @Override
        boolean press(int button) {
            int stake = button == 0 ? LOW : button == 1 ? HIGH : 0;
            if (stake == 0 || !stake(stake)) return false;
            int[] reels = Reels.spin(random);
            for (int i = 0; i < 3; i++) data.set(REELS + i, reels[i]);
            data.set(LAST_STAKE, stake);
            data.set(BUSY, 50);
            sound(ModSounds.CASINO_LEVER, 0.9F, 1.0F);
            return true;
        }

        @Override
        void decide() {
            int[] reels = {data.get(REELS), data.get(REELS + 1), data.get(REELS + 2)};
            pay(Reels.multiplier(reels) * data.get(LAST_STAKE));
            int eyes = Reels.eyes(reels);
            if (eyes >= 2) curse(eyes);
        }
    }

    public static final class Blackjack extends GameMenu {
        public static final int PHASE = FIRST, BET = FIRST + 1, MINE = FIRST + 2, THEIRS = MINE + CardGame.MAX_CARDS;
        public static final int[] STAKES = {2, 10, 50};
        public static final int HIT = 3, STAND = 4, DOUBLE = 5;

        private final CardGame game = new CardGame(random);

        public Blackjack(int id, Inventory inventory) {
            this(id, inventory, ContainerLevelAccess.NULL);
        }

        public Blackjack(int id, Inventory inventory, ContainerLevelAccess access) {
            super(ModMenus.BLACKJACK, id, inventory, access, 2 + CardGame.MAX_CARDS * 2);
            show();
        }

        /** The dealer's second card stays hidden until the round is over, even from the network. */
        private void show() {
            data.set(PHASE, game.phase().ordinal());
            data.set(BET, game.bet());
            for (int i = 0; i < CardGame.MAX_CARDS; i++) {
                data.set(MINE + i, game.player[i]);
                data.set(THEIRS + i, !game.isOver() && i == 1 ? 99 : game.dealer[i]);
            }
        }

        @Override
        boolean press(int button) {
            if (button < STAKES.length && button >= 0) {
                if (!game.isOver() || !stake(STAKES[button])) return false;
                game.deal(STAKES[button]);
            } else if (game.isOver()) {
                return false;
            } else if (button == HIT) {
                game.hit();
            } else if (button == STAND) {
                game.stand();
            } else if (button == DOUBLE) {
                if (!game.canDouble() || !stake(game.bet())) return false;
                game.doubleDown();
            } else {
                return false;
            }
            sound(SoundEvents.BOOK_PAGE_TURN.value(), 0.8F, 1.4F);
            show();
            if (game.isOver()) pay(game.payout());
            return true;
        }

        @Override
        void decide() {}
    }

    public static final class Roulette extends GameMenu {
        public static final int BET = FIRST, STAKE = FIRST + 1, NUMBER = FIRST + 2;
        public static final int[] STAKES = {2, 10, 50};
        /** Button ids: bets as in {@link Wheel}, then the stakes, then the ball. */
        public static final int FIRST_STAKE = 50, SPIN = 60;

        public Roulette(int id, Inventory inventory) {
            this(id, inventory, ContainerLevelAccess.NULL);
        }

        public Roulette(int id, Inventory inventory, ContainerLevelAccess access) {
            super(ModMenus.ROULETTE, id, inventory, access, 3);
            data.set(BET, Wheel.RED);
            data.set(NUMBER, -1);
        }

        @Override
        boolean press(int button) {
            if (Wheel.isBet(button)) {
                data.set(BET, button);
            } else if (button >= FIRST_STAKE && button < FIRST_STAKE + STAKES.length) {
                data.set(STAKE, button - FIRST_STAKE);
            } else if (button == SPIN && stake(STAKES[data.get(STAKE)])) {
                data.set(NUMBER, random.nextInt(Wheel.NUMBERS));
                data.set(BUSY, 80);
                sound(ModSounds.CASINO_WHEEL, 1.0F, 1.0F);
            } else {
                return false;
            }
            return true;
        }

        @Override
        void decide() {
            pay(Wheel.multiplier(data.get(BET), data.get(NUMBER)) * STAKES[data.get(STAKE)]);
        }
    }
}
