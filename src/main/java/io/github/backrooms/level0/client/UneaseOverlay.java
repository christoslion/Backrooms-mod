package io.github.backrooms.level0.client;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.player.PlayerData;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** The only sign of sanity on the screen: the edges close in, slowly, and start to pulse near the end. */
final class UneaseOverlay implements HudElement {
    private static final Identifier VIGNETTE = BackroomsMod.id("textures/gui/unease.png");
    private static final int SIZE = 128;
    /** Above this nothing shows at all. */
    private static final float CALM = 75.0F;

    private float shown;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        float target = Math.clamp(1.0F - PlayerData.sanity(minecraft.player) / CALM, 0.0F, 1.0F);
        shown += (target - shown) * 0.02F;
        if (shown < 0.01F) return;
        float pulse = shown > 0.7F ? Mth.sin(minecraft.player.tickCount * 0.12F) * 0.08F : 0.0F;
        int alpha = (int) (Math.clamp(shown * 0.9F + pulse, 0.0F, 1.0F) * 255.0F);
        graphics.blit(GuiPipeline.TEXTURED, VIGNETTE, 0, 0, 0.0F, 0.0F, graphics.guiWidth(), graphics.guiHeight(),
                SIZE, SIZE, SIZE, SIZE, alpha << 24 | 0xFFFFFF);
    }
}
