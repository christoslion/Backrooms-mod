package io.github.backrooms.level0.client;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.casino.GameMenu;
import io.github.backrooms.level0.casino.Reels;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Three reels that stop one after the other. */
final class SlotsScreen extends GameScreen<GameMenu.Slots> {
    /** All symbols in a column, 24 pixels each. */
    private static final Identifier SYMBOLS = BackroomsMod.id("textures/gui/casino/symbols.png");
    private static final int CELL = 24, COUNT = Reels.Symbol.values().length;

    SlotsScreen(GameMenu.Slots menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 142);
    }

    @Override
    void table(GuiGraphicsExtractor graphics, int x, int y) {
        int busy = menu.get(GameMenu.BUSY);
        graphics.fill(x + 30, y + 22, x + 146, y + 82, GOLD);
        graphics.fill(x + 32, y + 24, x + 144, y + 80, INK);
        for (int i = 0; i < 3; i++) {
            int left = x + 38 + i * 36, top = y + 28;
            graphics.fill(left, top, left + 28, top + 48, CREAM);
            // The left one stops first.
            boolean turning = busy > 32 - i * 14;
            int offset = turning ? ticks * (9 + i) % (COUNT * CELL) : (menu.get(GameMenu.Slots.REELS + i) * CELL + CELL * COUNT - CELL / 2) % (COUNT * CELL);
            graphics.enableScissor(left, top, left + 28, top + 48);
            for (int k = -1; k < 3; k++) {
                int symbol = Math.floorMod(offset / CELL + k, COUNT);
                graphics.blit(GuiPipeline.TEXTURED, SYMBOLS, left + 2, top + k * CELL - offset % CELL, 0.0F, symbol * CELL, CELL, CELL, CELL, CELL, CELL, CELL * COUNT);
            }
            graphics.disableScissor();
            graphics.fill(left, top, left + 28, top + 3, 0x50000000);
            graphics.fill(left, top + 45, left + 28, top + 48, 0x50000000);
        }
        // The line that counts.
        graphics.fill(x + 30, y + 51, x + 146, y + 52, 0x90B01C28);
        int chips = menu.get(GameMenu.CHIPS);
        button(x + 20, y + 92, 64, 20, 0, text("spin", GameMenu.Slots.LOW), 0xFF2C5A98, busy == 0 && chips >= GameMenu.Slots.LOW);
        button(x + 92, y + 92, 64, 20, 1, text("spin", GameMenu.Slots.HIGH), RED, busy == 0 && chips >= GameMenu.Slots.HIGH);
    }
}
