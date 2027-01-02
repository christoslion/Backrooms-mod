package io.github.backrooms.level0.client;

import io.github.backrooms.level0.casino.GameMenu;
import io.github.backrooms.level0.casino.Wheel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The wheel is a strip of numbers that rolls past a pointer. Below it is the cloth with everything one can bet on. */
final class RouletteScreen extends GameScreen<GameMenu.Roulette> {
    /** The order in which the numbers follow each other on a real wheel with one zero. */
    private static final int[] ORDER = {0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10, 5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26};
    private static final int BLACK = 0xFF201C1C, GREEN = 0xFF1C8A4A, SLOT = 22;

    RouletteScreen(GameMenu.Roulette menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 248, 176);
    }

    private static int colour(int number) {
        return number == 0 ? GREEN : Wheel.isRed(number) ? RED : BLACK;
    }

    @Override
    void table(GuiGraphicsExtractor graphics, int x, int y) {
        int busy = menu.get(GameMenu.BUSY), result = Math.max(0, menu.get(GameMenu.Roulette.NUMBER));
        int index = 0;
        while (ORDER[index] != result) index++;
        // Slows down towards the number that has already been decided.
        int distance = busy * busy / 6, width = ORDER.length * SLOT;
        int offset = Math.floorMod(index * SLOT + SLOT / 2 - distance, width), middle = x + 124;
        graphics.fill(x + 6, y + 20, x + 242, y + 44, GOLD);
        graphics.enableScissor(x + 8, y + 22, x + 240, y + 42);
        for (int i = -6; i <= 6; i++) {
            int slot = Math.floorMod(offset / SLOT + i, ORDER.length), left = middle + i * SLOT - offset % SLOT, number = ORDER[slot];
            graphics.fill(left, y + 22, left + SLOT - 1, y + 42, colour(number));
            String label = Integer.toString(number);
            graphics.text(font, label, left + (SLOT - font.width(label)) / 2, y + 28, CREAM, false);
        }
        graphics.disableScissor();
        graphics.fill(middle - 1, y + 18, middle + 1, y + 46, CREAM);

        boolean free = busy == 0;
        int bet = menu.get(GameMenu.Roulette.BET);
        // Three rows of twelve, and the zero in front of them.
        number(graphics, x + 6, y + 52, 15, 47, 0, bet, free);
        for (int n = 1; n < Wheel.NUMBERS; n++) number(graphics, x + 22 + (n - 1) / 3 * 18, y + 52 + (2 - (n - 1) % 3) * 16, 17, 15, n, bet, free);
        String[] names = {"red", "black", "odd", "even"};
        for (int i = 0; i < 4; i++) {
            int id = Wheel.RED + i, left = x + 22 + i * 54;
            if (bet == id) graphics.fill(left - 1, y + 102, left + 53, y + 119, GOLD);
            button(left, y + 103, 52, 15, id, text(names[i]), i == 0 ? RED : i == 1 ? BLACK : 0xFF2A6A4A, free);
        }
        int chips = menu.get(GameMenu.CHIPS);
        for (int i = 0; i < GameMenu.Roulette.STAKES.length; i++) {
            boolean chosen = menu.get(GameMenu.Roulette.STAKE) == i;
            if (chosen) graphics.fill(x + 21 + i * 40, y + 125, x + 58 + i * 40, y + 144, GOLD);
            button(x + 22 + i * 40, y + 126, 35, 17, GameMenu.Roulette.FIRST_STAKE + i, Component.literal(Integer.toString(GameMenu.Roulette.STAKES[i])), 0xFF2C5A98, free);
        }
        button(x + 150, y + 126, 88, 17, GameMenu.Roulette.SPIN, text("roll"), 0xFF8A6A20, free && chips >= GameMenu.Roulette.STAKES[Math.clamp(menu.get(GameMenu.Roulette.STAKE), 0, 2)]);
    }

    private void number(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int number, int bet, boolean free) {
        if (bet == number) graphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, GOLD);
        button(x, y, w, h, number, Component.literal(Integer.toString(number)), colour(number), free);
    }
}
