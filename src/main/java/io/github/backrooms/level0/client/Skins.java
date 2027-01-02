package io.github.backrooms.level0.client;

import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

/** Surfaces for the mod's own screens: paper, leather, felt and wood, laid out in tiles, and brass for the corners. */
final class Skins {
    static final Identifier PAPER = skin("paper"), LEATHER = skin("leather"), FELT = skin("felt"), WOOD = skin("wood"), TAPE = skin("tape"), CORNERS = skin("corners"), TIERS = skin("tiers");
    private static final int TILE = 64, CORNER = 12;

    private static Identifier skin(String name) {
        return BackroomsMod.id("textures/gui/skins/" + name + ".png");
    }

    static void tile(GuiGraphicsExtractor graphics, Identifier skin, int left, int top, int right, int bottom) {
        for (int y = top; y < bottom; y += TILE) {
            for (int x = left; x < right; x += TILE) {
                int width = Math.min(TILE, right - x), height = Math.min(TILE, bottom - y);
                graphics.blit(GuiPipeline.TEXTURED, skin, x, y, 0.0F, 0.0F, width, height, width, height, TILE, TILE);
            }
        }
    }

    /** One picture out of a sheet. */
    static void part(GuiGraphicsExtractor graphics, Identifier sheet, int x, int y, int u, int v, int width, int height, int sheetWidth, int sheetHeight) {
        graphics.blit(GuiPipeline.TEXTURED, sheet, x, y, u, v, width, height, width, height, sheetWidth, sheetHeight);
    }

    /** Brass on all four corners of a frame. */
    static void corners(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom) {
        part(graphics, CORNERS, left, top, 0, 0, CORNER, CORNER, CORNER * 2, CORNER * 2);
        part(graphics, CORNERS, right - CORNER, top, CORNER, 0, CORNER, CORNER, CORNER * 2, CORNER * 2);
        part(graphics, CORNERS, left, bottom - CORNER, 0, CORNER, CORNER, CORNER, CORNER * 2, CORNER * 2);
        part(graphics, CORNERS, right - CORNER, bottom - CORNER, CORNER, CORNER, CORNER, CORNER, CORNER * 2, CORNER * 2);
    }

    /** An edge that is lit from the top left. */
    static void bevel(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom) {
        graphics.fill(left, top, right, top + 1, 0x50FFFFFF);
        graphics.fill(left, top + 1, left + 1, bottom, 0x38FFFFFF);
        graphics.fill(left + 1, bottom - 1, right, bottom, 0x58000000);
        graphics.fill(right - 1, top + 1, right, bottom - 1, 0x40000000);
    }

    private Skins() {}
}
