package io.github.backrooms.level0.casino;

import java.util.Random;

/** What the slot machines do. No Minecraft imports. */
public final class Reels {
    public enum Symbol {
        BOTTLE(28), MOTH(24), KEY(19), BELL(14), CROWN(8), EYE(7);

        final int weight;

        Symbol(int weight) {
            this.weight = weight;
        }
    }

    private static final Symbol[] SYMBOLS = Symbol.values();

    public static int[] spin(Random random) {
        int[] reels = new int[3];
        for (int i = 0; i < 3; i++) {
            int roll = random.nextInt(100);
            for (Symbol symbol : SYMBOLS) {
                roll -= symbol.weight;
                if (roll < 0) {
                    reels[i] = symbol.ordinal();
                    break;
                }
            }
        }
        return reels;
    }

    /** How many times the stake comes back. */
    public static int multiplier(int[] reels) {
        Symbol a = SYMBOLS[reels[0]], b = SYMBOLS[reels[1]], c = SYMBOLS[reels[2]];
        if (a == b && b == c) {
            return switch (a) {
                case BOTTLE -> 7;
                case MOTH -> 9;
                case KEY -> 15;
                case BELL -> 30;
                case CROWN -> 100;
                case EYE -> 66;
            };
        }
        int bottles = 0;
        for (int reel : reels) if (reel == Symbol.BOTTLE.ordinal()) bottles++;
        return bottles == 2 ? 2 : 0;
    }

    /** Two eyes or more: the machine has noticed who is playing. */
    public static int eyes(int[] reels) {
        int eyes = 0;
        for (int reel : reels) if (reel == Symbol.EYE.ordinal()) eyes++;
        return eyes;
    }

    private Reels() {}
}
