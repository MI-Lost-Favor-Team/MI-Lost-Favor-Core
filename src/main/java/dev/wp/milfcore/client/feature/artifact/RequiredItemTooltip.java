package dev.wp.milfcore.client.feature.artifact;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

record RequiredItemTooltip(ItemStack item) implements TooltipComponent, ClientTooltipComponent {
    private static final int ICON_WIDTH = 20;

    @Override
    public int getHeight() {
        return 18;
    }

    @Override
    public int getWidth(Font font) {
        return ICON_WIDTH + font.width(item.getHoverName());
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffers) {
        font.drawInBatch(item.getHoverName(), x + ICON_WIDTH, y + 5, -1, true, matrix, buffers,
                Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        graphics.renderItem(item, x, y);
        graphics.renderItemDecorations(font, item, x, y);
    }
}
