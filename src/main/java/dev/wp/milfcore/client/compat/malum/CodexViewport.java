package dev.wp.milfcore.client.compat.malum;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.client.screen.codex.helper.CodexRenderHelper;
import dev.wp.milfcore.client.ClientConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

public final class CodexViewport {
    public static final int STOCK_FRAME_WIDTH = 378;
    public static final int STOCK_FRAME_HEIGHT = 250;
    public static final int STOCK_INSIDE_WIDTH = 344;
    public static final int STOCK_INSIDE_HEIGHT = 218;
    private static final int MARGIN = 12;

    private static final int FRAME_PADDING_X = STOCK_FRAME_WIDTH - STOCK_INSIDE_WIDTH;
    private static final int FRAME_PADDING_Y = STOCK_FRAME_HEIGHT - STOCK_INSIDE_HEIGHT;

    private static final int TOP_ROW = 41;
    private static final int BOTTOM_ROW = 34;
    private static final int SIDE_WIDTH = 18;
    private static final int SIDE_STRETCH = 120;
    private static final int SIDE_FIXED = 55;
    private static final int TOP_CAP = 154;
    private static final int TOP_FILL = 70;
    private static final int BOTTOM_CAP = 128;
    private static final int BOTTOM_FILL = 13;
    private static final int BOTTOM_ORNAMENT = 96;

    private static final VFXBuilders.ScreenVFXBuilder BUILDER = VFXBuilders.createScreen();

    private CodexViewport() {
    }

    public static int frameWidth(int screenWidth) {
        if (!ClientConfig.MALUM_CODEX_FILL_SCREEN.get()) {
            return STOCK_FRAME_WIDTH;
        }
        return Math.max(STOCK_FRAME_WIDTH, screenWidth - 2 * MARGIN);
    }

    public static int frameHeight(int screenHeight) {
        if (!ClientConfig.MALUM_CODEX_FILL_SCREEN.get()) {
            return STOCK_FRAME_HEIGHT;
        }
        return Math.max(STOCK_FRAME_HEIGHT, screenHeight - 2 * MARGIN);
    }

    public static int insideWidth(int screenWidth) {
        return frameWidth(screenWidth) - FRAME_PADDING_X;
    }

    public static int insideHeight(int screenHeight) {
        return frameHeight(screenHeight) - FRAME_PADDING_Y;
    }

    public static int insideWidth(Screen screen) {
        return insideWidth(screen.width);
    }

    public static int insideHeight(Screen screen) {
        return insideHeight(screen.height);
    }

    public static void renderFrame(Screen screen, ResourceLocation texture, PoseStack pose, float x, float y, int z, int width, int height, Runnable original) {
        int frameWidth = frameWidth(screen.width);
        int frameHeight = frameHeight(screen.height);
        if (frameWidth == width && frameHeight == height) {
            original.run();
            return;
        }
        renderFrame(texture, pose, (int) x, (int) y, z, frameWidth, frameHeight);
    }

    public static float[] backgroundWindow(Screen screen, float u, float v, float width, float height, float textureWidth, float textureHeight) {
        float viewWidth = insideWidth(screen);
        float viewHeight = insideHeight(screen);
        if (viewWidth == width && viewHeight == height) {
            return null;
        }
        float scale = Math.max(1f, Math.max(viewWidth / textureWidth, viewHeight / textureHeight));
        float spanWidth = viewWidth / scale;
        float spanHeight = viewHeight / scale;
        float left = Mth.clamp(u + (width - spanWidth) / 2f, 0f, textureWidth - spanWidth);
        float top = Mth.clamp(v + height - textureHeight - spanHeight, 0f, textureHeight - spanHeight);
        return new float[]{left, top, spanWidth, spanHeight};
    }

    public static void renderFrame(ResourceLocation texture, PoseStack pose, int x, int y, int z, int width, int height) {
        int extraX = width - STOCK_FRAME_WIDTH;
        int extraY = height - STOCK_FRAME_HEIGHT;
        int right = x + width;

        slice(texture, pose, z, x, y, TOP_CAP, TOP_ROW, 0, 0, TOP_CAP, TOP_ROW);
        slice(texture, pose, z, x + TOP_CAP, y, TOP_FILL + extraX, TOP_ROW, TOP_CAP, 0, TOP_FILL, TOP_ROW);
        slice(texture, pose, z, right - TOP_CAP, y, TOP_CAP, TOP_ROW, STOCK_FRAME_WIDTH - TOP_CAP, 0, TOP_CAP, TOP_ROW);

        int fixedTop = y + TOP_ROW + SIDE_STRETCH + extraY;
        int rightSide = STOCK_FRAME_WIDTH - SIDE_WIDTH;
        slice(texture, pose, z, x, y + TOP_ROW, SIDE_WIDTH, SIDE_STRETCH + extraY, 0, TOP_ROW, SIDE_WIDTH, SIDE_STRETCH);
        slice(texture, pose, z, x, fixedTop, SIDE_WIDTH, SIDE_FIXED, 0, TOP_ROW + SIDE_STRETCH, SIDE_WIDTH, SIDE_FIXED);
        slice(texture, pose, z, right - SIDE_WIDTH, y + TOP_ROW, SIDE_WIDTH, SIDE_STRETCH + extraY, rightSide, TOP_ROW, SIDE_WIDTH, SIDE_STRETCH);
        slice(texture, pose, z, right - SIDE_WIDTH, fixedTop, SIDE_WIDTH, SIDE_FIXED, rightSide, TOP_ROW + SIDE_STRETCH, SIDE_WIDTH, SIDE_FIXED);

        int bottom = y + height - BOTTOM_ROW;
        int bottomV = STOCK_FRAME_HEIGHT - BOTTOM_ROW;
        int fillLeft = BOTTOM_FILL + extraX / 2;
        int fillRight = BOTTOM_FILL + extraX - extraX / 2;
        int ornamentU = BOTTOM_CAP + BOTTOM_FILL;
        int fillRightU = ornamentU + BOTTOM_ORNAMENT;
        int cursor = x;
        slice(texture, pose, z, cursor, bottom, BOTTOM_CAP, BOTTOM_ROW, 0, bottomV, BOTTOM_CAP, BOTTOM_ROW);
        cursor += BOTTOM_CAP;
        slice(texture, pose, z, cursor, bottom, fillLeft, BOTTOM_ROW, BOTTOM_CAP, bottomV, BOTTOM_FILL, BOTTOM_ROW);
        cursor += fillLeft;
        slice(texture, pose, z, cursor, bottom, BOTTOM_ORNAMENT, BOTTOM_ROW, ornamentU, bottomV, BOTTOM_ORNAMENT, BOTTOM_ROW);
        cursor += BOTTOM_ORNAMENT;
        slice(texture, pose, z, cursor, bottom, fillRight, BOTTOM_ROW, fillRightU, bottomV, BOTTOM_FILL, BOTTOM_ROW);
        cursor += fillRight;
        slice(texture, pose, z, cursor, bottom, BOTTOM_CAP, BOTTOM_ROW, STOCK_FRAME_WIDTH - BOTTOM_CAP, bottomV, BOTTOM_CAP, BOTTOM_ROW);
    }

    private static void slice(ResourceLocation texture, PoseStack pose, int z, int x, int y, int width, int height, int u, int v, int sourceWidth, int sourceHeight) {
        CodexRenderHelper.renderTexture(texture, pose, BUILDER, x, y, z, u, v, width, height, sourceWidth, sourceHeight, STOCK_FRAME_WIDTH, STOCK_FRAME_HEIGHT);
    }
}
