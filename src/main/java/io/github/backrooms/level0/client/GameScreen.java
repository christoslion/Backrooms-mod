package io.github.backrooms.level0.client;

import java.util.ArrayList;
import java.util.List;

import io.github.backrooms.level0.casino.GameMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** What the three games of the casino have in common: a table, buttons, and a line that says how things are going. */
abstract class GameScreen<T extends GameMenu> extends AbstractContainerScreen<T> {
    static final int WOOD = 0xFF4A2418, WOOD_LIGHT = 0xFF7A4428, FELT = 0xFF17573A, GOLD = 0xFFD8B048, CREAM = 0xFFF2ECDC, INK = 0xFF1C1814, RED = 0xFFB01C28, DIM = 0xFF8A8478;

    /** Something to press. The id is what the menu on the server gets. */
    private record Button(int x, int y, int w, int h, int id, Component label, int colour, boolean on) {}

    private final List<Button> buttons = new ArrayList<>();
    /** Counts up while the screen is open. Everything that moves goes by this. */
    int ticks;

    GameScreen(T menu, Inventory inventory, Component title, int width, int height) {
        super(menu, inventory, title, width, height);
    }

    static Component text(String key, Object... values) {
        return Component.translatable("casino.backrooms_level0." + key, values);
    }

    final boolean isBusy() {
        return menu.get(GameMenu.BUSY) > 0;
    }

    @Override
    protected void containerTick() {
        ticks++;
    }

    /** Draws the game, relative to the top left corner of the table, and adds its buttons. */
    abstract void table(GuiGraphicsExtractor graphics, int x, int y);

    @Override
    public void extractContents(GuiGraphicsExtractor graphics) {
        int x = leftPos, y = topPos;
        graphics.fill(x - 6, y - 6, x + imageWidth + 6, y + imageHeight + 6, INK);
        graphics.fill(x - 5, y - 5, x + imageWidth + 5, y + imageHeight + 5, WOOD_LIGHT);
        graphics.fill(x - 3, y - 3, x + imageWidth + 3, y + imageHeight + 3, WOOD);
        Skins.tile(graphics, Skins.WOOD, x - 3, y - 3, x + imageWidth + 3, y + imageHeight + 3);
        Skins.bevel(graphics, x - 5, y - 5, x + imageWidth + 5, y + imageHeight + 5);
        graphics.fill(x - 1, y + 15, x + imageWidth + 1, y + imageHeight - 17, INK);
        graphics.fill(x, y + 16, x + imageWidth, y + imageHeight - 18, FELT);
        Skins.tile(graphics, Skins.FELT, x, y + 16, x + imageWidth, y + imageHeight - 18);
        // The rail throws its shadow on the cloth.
        graphics.fill(x, y + 16, x + imageWidth, y + 18, 0x50000000);
        graphics.fill(x, y + 18, x + 2, y + imageHeight - 18, 0x38000000);
        Skins.corners(graphics, x - 6, y - 6, x + imageWidth + 6, y + imageHeight + 6);
        graphics.text(font, title, x + 4, y + 4, GOLD, true);
        Component chips = text("chips", menu.get(GameMenu.CHIPS));
        graphics.text(font, chips, x + imageWidth - font.width(chips) - 4, y + 4, CREAM, true);
        buttons.clear();
        table(graphics, x, y);
        for (Button button : buttons) draw(graphics, button);
        Component line = line();
        graphics.text(font, line, x + (imageWidth - font.width(line)) / 2, y + imageHeight - 13, menu.get(GameMenu.WON) > 0 && !isBusy() ? GOLD : CREAM, true);
    }

    Component line() {
        int won = menu.get(GameMenu.WON);
        return isBusy() ? text("wait") : won < 0 ? text("place") : won == 0 ? text("lost") : text("won", won);
    }

    final void button(int x, int y, int w, int h, int id, Component label, int colour, boolean on) {
        buttons.add(new Button(x, y, w, h, id, label, colour, on));
    }

    private void draw(GuiGraphicsExtractor graphics, Button button) {
        boolean hovered = button.on && contains(button, graphics.mouseX(), graphics.mouseY());
        graphics.fill(button.x, button.y, button.x + button.w, button.y + button.h, hovered ? CREAM : INK);
        graphics.fill(button.x + 1, button.y + 1, button.x + button.w - 1, button.y + button.h - 1, button.on ? button.colour : 0xFF3A3632);
        Skins.bevel(graphics, button.x + 1, button.y + 1, button.x + button.w - 1, button.y + button.h - 1);
        graphics.text(font, button.label, button.x + (button.w - font.width(button.label) + 1) / 2, button.y + (button.h - 7) / 2, button.on ? CREAM : DIM, false);
    }

    private static boolean contains(Button button, double x, double y) {
        return x >= button.x && y >= button.y && x < button.x + button.w && y < button.y + button.h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Button button : buttons) {
            if (!button.on || !contains(button, event.x(), event.y()) || minecraft.gameMode == null) continue;
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button.id);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    /** The table says everything there is to say. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {}
}
