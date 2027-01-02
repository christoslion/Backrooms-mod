package io.github.backrooms.level0.casino;

import java.util.Set;

/** A roulette wheel with a single zero. No Minecraft imports. Bets are 0 to 36 for a number, or one of the four below. */
public final class Wheel {
    public static final int RED = 40, BLACK = 41, ODD = 42, EVEN = 43, NUMBERS = 37;
    private static final Set<Integer> REDS = Set.of(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36);

    public static boolean isRed(int number) {
        return REDS.contains(number);
    }

    public static boolean isBet(int bet) {
        return bet >= 0 && bet < NUMBERS || bet >= RED && bet <= EVEN;
    }

    /** How many times the stake comes back. Zero belongs to the house. */
    public static int multiplier(int bet, int number) {
        boolean wins = switch (bet) {
            case RED -> isRed(number);
            case BLACK -> number != 0 && !isRed(number);
            case ODD -> number % 2 == 1;
            case EVEN -> number != 0 && number % 2 == 0;
            default -> bet == number;
        };
        return !wins ? 0 : bet < NUMBERS ? 36 : 2;
    }

    private Wheel() {}
}
