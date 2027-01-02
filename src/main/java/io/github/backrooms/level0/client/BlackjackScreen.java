package io.github.backrooms.level0.client;

import io.github.backrooms.level0.casino.CardGame;
import io.github.backrooms.level0.casino.GameMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The dealer's cards above, the player's below. */
final class BlackjackScreen extends GameScreen<GameMenu.Blackjack> {
    private static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
    /** Spades, hearts, clubs and diamonds, as rows of bits. */
    private static final int[][] SUITS = {{0x08, 0x1C, 0x3E, 0x7F, 0x6B, 0x08, 0x1C}, {0x36, 0x7F, 0x7F, 0x3E, 0x1C, 0x08, 0x00}, {0x1C, 0x1C, 0x6B, 0x7F, 0x6B, 0x08, 0x1C}, {0x08, 0x1C, 0x3E, 0x7F, 0x3E, 0x1C, 0x08}};

    BlackjackScreen(GameMenu.Blackjack menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 220, 168);
    }

    private CardGame.Phase phase() {
        return CardGame.Phase.values()[Math.clamp(menu.get(GameMenu.Blackjack.PHASE), 0, CardGame.Phase.values().length - 1)];
    }

    private int[] hand(int from) {
        int[] cards = new int[CardGame.MAX_CARDS];
        for (int i = 0; i < cards.length; i++) cards[i] = menu.get(from + i);
        return cards;
    }

    @Override
    void table(GuiGraphicsExtractor graphics, int x, int y) {
        int[] mine = hand(GameMenu.Blackjack.MINE), theirs = hand(GameMenu.Blackjack.THEIRS);
        boolean playing = phase() == CardGame.Phase.PLAYING;
        row(graphics, x, y + 20, theirs, text("dealer"), playing);
        row(graphics, x, y + 70, mine, text("you"), false);
        int chips = menu.get(GameMenu.CHIPS), bet = menu.get(GameMenu.Blackjack.BET);
        if (playing) {
            button(x + 8, y + 126, 62, 18, GameMenu.Blackjack.HIT, text("hit"), 0xFF2C5A98, true);
            button(x + 79, y + 126, 62, 18, GameMenu.Blackjack.STAND, text("stand"), RED, true);
            button(x + 150, y + 126, 62, 18, GameMenu.Blackjack.DOUBLE, text("double"), 0xFF8A6A20, mine[2] < 0 && chips >= bet);
        } else {
            for (int i = 0; i < GameMenu.Blackjack.STAKES.length; i++) {
                int stake = GameMenu.Blackjack.STAKES[i];
                button(x + 8 + i * 71, y + 126, 62, 18, i, text("deal", stake), i == 0 ? 0xFF2C5A98 : i == 1 ? RED : 0xFF8A6A20, chips >= stake);
            }
        }
    }

    private void row(GuiGraphicsExtractor graphics, int x, int y, int[] cards, Component name, boolean hidden) {
        graphics.text(font, name, x + 6, y, CREAM, true);
        int count = 0;
        for (int card : cards) if (card >= 0) count++;
        int step = count > 6 ? 22 : 26;
        for (int i = 0; i < count; i++) card(graphics, x + 6 + i * step, y + 11, cards[i]);
        if (count > 0 && !hidden) graphics.text(font, Integer.toString(CardGame.value(cards)), x + 200, y, GOLD, true);
    }

    private void card(GuiGraphicsExtractor graphics, int x, int y, int card) {
        graphics.fill(x, y, x + 24, y + 34, INK);
        if (card >= 52) {
            graphics.fill(x + 1, y + 1, x + 23, y + 33, RED);
            graphics.fill(x + 4, y + 4, x + 20, y + 30, GOLD);
            graphics.fill(x + 5, y + 5, x + 19, y + 29, RED);
            return;
        }
        graphics.fill(x + 1, y + 1, x + 23, y + 33, CREAM);
        int suit = card / 13, colour = suit % 2 == 1 ? RED : INK;
        graphics.text(font, RANKS[card % 13], x + 3, y + 3, colour, false);
        for (int row = 0; row < 7; row++) {
            for (int bit = 0; bit < 7; bit++) {
                if ((SUITS[suit][row] >> bit & 1) == 1) graphics.fill(x + 8 + bit, y + 17 + row, x + 9 + bit, y + 18 + row, colour);
            }
        }
    }

    @Override
    Component line() {
        return switch (phase()) {
            case BETTING -> text("place");
            case PLAYING -> text("bet", menu.get(GameMenu.Blackjack.BET));
            case PUSH -> text("push");
            case BLACKJACK -> text("blackjack", menu.get(GameMenu.WON));
            default -> super.line();
        };
    }
}
