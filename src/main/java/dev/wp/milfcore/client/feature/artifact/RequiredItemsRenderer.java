package dev.wp.milfcore.client.feature.artifact;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wp.milfcore.common.items.artifact.ArtifactStep;
import dev.wp.milfcore.common.items.artifact.UnknownArtifacts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

final class RequiredItemsRenderer {
    private static final int ANIMATION_TICKS = 8;
    private static final float RADIUS = 0.27F;
    private static final float ANGLE_STEP = 42F * Mth.DEG_TO_RAD;
    private static final float CURRENT_SIZE = 0.14F;
    private static final float NEXT_SIZE = 0.085F;
    private static final float NAME_SCALE = 0.0042F;

    private static List<ItemStack> items = List.of();
    private static int lastProgress;
    private static int lastRemaining;
    private static int appearTicks;
    private static int moveTicks;

    private RequiredItemsRenderer() {
    }

    static void clear() {
        items = List.of();
        appearTicks = moveTicks = 0;
    }

    static void tick(LocalPlayer player) {
        ItemStack artifact = player.getMainHandItem();
        ArtifactStep step = UnknownArtifacts.step(artifact);
        if (step == null || step.done()) {
            clear();
            return;
        }
        int progress = UnknownArtifacts.progress(artifact);
        moveTicks = Math.max(0, moveTicks - 1);
        if (!items.isEmpty() && progress > lastProgress && lastRemaining == 1) {
            moveTicks = ANIMATION_TICKS;
        }
        appearTicks = Math.min(ANIMATION_TICKS, appearTicks + 1);
        lastProgress = progress;
        lastRemaining = step.remaining();

        items = new ArrayList<>();
        step.ingredient().ifPresent(ingredient -> addItem(ingredient, step.remaining(), player.tickCount));
        step.upcoming().forEach(ingredient -> addItem(ingredient, ingredient.count(), player.tickCount));
    }

    private static void addItem(SizedIngredient ingredient, int count, int time) {
        ItemStack[] options = ingredient.getItems();
        if (options.length > 0) {
            items.add(options[time / 20 % options.length].copyWithCount(count));
        }
    }

    static void render(PoseStack poseStack, MultiBufferSource buffers, Vector3f artifactPos, float side, float partialTick) {
        if (items.isEmpty()) {
            return;
        }
        float appear = Math.min(1F, (appearTicks + partialTick) / ANIMATION_TICKS);
        float move = Math.max(0F, moveTicks - partialTick) / ANIMATION_TICKS;

        poseStack.pushPose();
        poseStack.translate(artifactPos.x(), artifactPos.y(), artifactPos.z());
        for (int i = 0; i < items.size(); i++) {
            float position = i + move;
            float current = Math.max(0F, 1F - position);
            float angle = position * ANGLE_STEP;
            float size = Mth.lerp(current, NEXT_SIZE, CURRENT_SIZE) * appear;
            if (i == 0) {
                size *= 1F + 0.35F * ArtifactClient.shakeAmount(partialTick);
            }

            poseStack.pushPose();
            poseStack.translate(side * Mth.sin(angle) * RADIUS * appear, Mth.cos(angle) * RADIUS * appear, 0F);
            renderItem(poseStack, buffers, items.get(i), size, Mth.lerp(current, 0.65F, 0.9F) * appear);
            poseStack.popPose();
        }
        poseStack.translate(0F, RADIUS + CURRENT_SIZE, 0F);
        renderText(poseStack, buffers, items.getFirst().getHoverName(), NAME_SCALE, 0.5F, appear * (1F - move));
        poseStack.popPose();
    }

    private static void renderItem(PoseStack poseStack, MultiBufferSource buffers, ItemStack stack, float size, float alpha) {
        Minecraft minecraft = Minecraft.getInstance();
        poseStack.pushPose();
        poseStack.scale(size, size, size);
        minecraft.getItemRenderer().renderStatic(stack, ItemDisplayContext.GUI, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                poseStack, type -> new AlphaVertexConsumer(buffers.getBuffer(translucent(type)), alpha), minecraft.level, 0);
        poseStack.popPose();

        if (stack.getCount() > 1) {
            poseStack.pushPose();
            poseStack.translate(size * 0.55F, -size * 0.15F, size * 0.3F);
            renderText(poseStack, buffers, Component.literal(String.valueOf(stack.getCount())), size / 24F, 1F, alpha);
            poseStack.popPose();
        }
    }

    private static void renderText(PoseStack poseStack, MultiBufferSource buffers, Component text, float scale, float align, float alpha) {
        int color = FastColor.ARGB32.colorFromFloat(alpha, 1F, 1F, 1F);
        if (FastColor.ARGB32.alpha(color) < 8) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        poseStack.pushPose();
        poseStack.scale(scale, -scale, scale);
        font.drawInBatch(text, -font.width(text) * align, 0F, color, true,
                poseStack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    private static RenderType translucent(RenderType type) {
        return type == Sheets.solidBlockSheet() || type == Sheets.cutoutBlockSheet() ? Sheets.translucentCullBlockSheet() : type;
    }

    private static final class AlphaVertexConsumer extends VertexConsumerWrapper {
        private final float alpha;

        private AlphaVertexConsumer(VertexConsumer parent, float alpha) {
            super(parent);
            this.alpha = alpha;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return super.setColor(r, g, b, (int) (a * alpha));
        }
    }
}
