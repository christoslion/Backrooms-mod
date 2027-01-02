package io.github.backrooms.level0.casino;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/** The house wins in the long run, but not by much, and the rules are the real ones. */
class CasinoTest {
    private static final int ROUNDS = 400_000;

    @Test
    void slotsPayBackMostOfIt() {
        Random random = new Random(7);
        long back = 0, cursed = 0;
        for (int i = 0; i < ROUNDS; i++) {
            int[] reels = Reels.spin(random);
            back += Reels.multiplier(reels);
            if (Reels.eyes(reels) >= 2) cursed++;
        }
        double share = (double) back / ROUNDS, rate = (double) cursed / ROUNDS;
        assertTrue(share > 0.80 && share < 0.97, "slots pay back " + share);
        assertTrue(rate > 0.008 && rate < 0.025, "cursed pulls: " + rate);
    }

    @Test
    void everyRouletteBetCostsTheSame() {
        for (int bet : new int[] {0, 17, 36, Wheel.RED, Wheel.BLACK, Wheel.ODD, Wheel.EVEN}) {
            int back = 0;
            for (int number = 0; number < Wheel.NUMBERS; number++) back += Wheel.multiplier(bet, number);
            assertTrue(back == 36, "bet " + bet + " pays " + back + " in 37");
        }
    }

    @Test
    void handsAreCountedCorrectly() {
        // Ace and king, then ace, ace, nine, then ten, six, ace.
        assertTrue(CardGame.value(new int[] {0, 12, -1}) == 21, "blackjack");
        assertTrue(CardGame.value(new int[] {0, 13, 8}) == 21, "two aces");
        assertTrue(CardGame.value(new int[] {9, 5, 0}) == 17, "an ace as one");
    }

    @Test
    void blackjackIsAFairFight() {
        CardGame game = new CardGame(new Random(3));
        long staked = 0, back = 0;
        for (int i = 0; i < ROUNDS; i++) {
            game.deal(10);
            while (!game.isOver()) {
                if (CardGame.value(game.player) < 16) game.hit();
                else game.stand();
            }
            assertTrue(CardGame.value(game.dealer) <= 26, "the dealer drew too often");
            staked += 10;
            back += game.payout();
        }
        double share = (double) back / staked;
        assertTrue(share > 0.90 && share < 1.0, "blackjack pays back " + share);
    }
}
