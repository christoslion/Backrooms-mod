package io.github.backrooms.level0.casino;

import java.util.Random;

/** The rules of blackjack. No Minecraft imports. Cards are 0 to 51: thirteen of each suit, aces first. */
public final class CardGame {
    public static final int MAX_CARDS = 8, NONE = -1;

    public enum Phase { BETTING, PLAYING, WON, LOST, PUSH, BLACKJACK }

    private final Random random;
    public final int[] player = new int[MAX_CARDS], dealer = new int[MAX_CARDS];
    private int playerCards, dealerCards;
    private Phase phase = Phase.BETTING;
    private int bet;

    public CardGame(Random random) {
        this.random = random;
        clear();
    }

    private void clear() {
        java.util.Arrays.fill(player, NONE);
        java.util.Arrays.fill(dealer, NONE);
        playerCards = dealerCards = 0;
    }

    public Phase phase() {
        return phase;
    }

    public int bet() {
        return bet;
    }

    public boolean isOver() {
        return phase != Phase.PLAYING;
    }

    private int draw() {
        // A shoe so large that it never runs low.
        return random.nextInt(52);
    }

    public void deal(int stake) {
        if (!isOver()) return;
        clear();
        bet = stake;
        player[playerCards++] = draw();
        dealer[dealerCards++] = draw();
        player[playerCards++] = draw();
        dealer[dealerCards++] = draw();
        phase = Phase.PLAYING;
        if (value(player) == 21) phase = value(dealer) == 21 ? Phase.PUSH : Phase.BLACKJACK;
    }

    public void hit() {
        if (isOver()) return;
        player[playerCards++] = draw();
        int value = value(player);
        if (value > 21) phase = Phase.LOST;
        else if (value == 21 || playerCards == MAX_CARDS) stand();
    }

    /** Only with the first two cards. The caller has to collect the second stake. */
    public boolean canDouble() {
        return !isOver() && playerCards == 2;
    }

    public void doubleDown() {
        if (!canDouble()) return;
        bet *= 2;
        player[playerCards++] = draw();
        if (value(player) > 21) phase = Phase.LOST;
        else stand();
    }

    public void stand() {
        if (isOver()) return;
        while (value(dealer) < 17 && dealerCards < MAX_CARDS) dealer[dealerCards++] = draw();
        int mine = value(player), theirs = value(dealer);
        phase = theirs > 21 || mine > theirs ? Phase.WON : mine < theirs ? Phase.LOST : Phase.PUSH;
    }

    /** What the player gets back, including the stake. */
    public int payout() {
        return switch (phase) {
            case WON -> bet * 2;
            case BLACKJACK -> bet * 2 + (bet + 1) / 2;
            case PUSH -> bet;
            default -> 0;
        };
    }

    /** The best value that is not over 21, if there is one. */
    public static int value(int[] hand) {
        int sum = 0, aces = 0;
        for (int card : hand) {
            if (card < 0) continue;
            int rank = card % 13 + 1;
            sum += rank == 1 ? 11 : Math.min(rank, 10);
            if (rank == 1) aces++;
        }
        while (sum > 21 && aces-- > 0) sum -= 10;
        return sum;
    }
}
