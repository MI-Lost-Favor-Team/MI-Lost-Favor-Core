package dev.wp.milfcore.client.feature.artifact;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.feature.artifact.UnknownArtifacts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class ArtifactHandRenderer {
    private static final float ARTIFACT_SIZE = 0.32F;
    private static final Vector3f PALM = new Vector3f(0.3F, -0.36F, -0.8F);
    private static final Vector3f PALM_UP = new Vector3f(0.18F, 0.89F, 0.42F);
    private static final Vector3f OFF_PALM = new Vector3f(-0.3F, -0.38F, -0.8F);
    private static final float HELD_ITEM_SIZE = 0.14F;
    private static final float REFUSE_SWING = 0.025F;
    private static final float REVEAL_TREMBLE = 0.016F;
    private static final float REVEAL_GROWTH = 0.2F;
    private static final float REACH_END = 0.4F;
    private static final float INSERT_END = 0.7F;
    private static final float RETURN_START = 0.75F;

    private static final Vector3f artifactCenter = new Vector3f();
    private static final Vector4f hintAnchor = new Vector4f();
    private static boolean hintVisible;

    private ArtifactHandRenderer() {
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !UnknownArtifacts.is(player.getMainHandItem())) {
            return;
        }
        event.setCanceled(true);
        float side = player.getMainArm() == HumanoidArm.RIGHT ? 1F : -1F;
        if (event.getHand() == InteractionHand.MAIN_HAND) {
            renderArtifactHand(event, player, side);
        } else {
            renderFeedingHand(event, player, side);
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        ItemStack item = ArtifactClient.hintItem();
        boolean visible = hintVisible;
        hintVisible = false;
        if (!visible || item.isEmpty() || Minecraft.getInstance().options.hideGui) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        Font font = Minecraft.getInstance().font;
        Component title = Component.translatable("milfcore.artifact.wants").withStyle(ChatFormatting.GRAY);
        RequiredItemTooltip row = new RequiredItemTooltip(item);
        int width = Math.max(font.width(title), row.getWidth(font));
        int height = 12 + row.getHeight();
        int x = Math.round((hintAnchor.x() + 1F) / 2F * graphics.guiWidth()) - width / 2;
        int y = Math.round((1F - hintAnchor.y()) / 2F * graphics.guiHeight()) - height;
        graphics.renderTooltip(font, List.of(title), Optional.of(row), x - 12, y + 12);
    }

    @SubscribeEvent
    public static void onRegisterTooltips(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(RequiredItemTooltip.class, tooltip -> tooltip);
    }

    private static void renderArtifactHand(RenderHandEvent event, LocalPlayer player, float side) {
        Vector3f palmPoint = new Vector3f(PALM).mul(side, 1F, 1F);
        artifactCenter.set(PALM_UP).mul(side, 1F, 1F).mul(ARTIFACT_SIZE / 2F).add(palmPoint);

        PoseStack poseStack = event.getPoseStack();
        renderArm(player, poseStack, event.getMultiBufferSource(), event.getPackedLight(), palmPoint, side);

        float partialTick = event.getPartialTick();
        float refuse = ArtifactClient.refuse(partialTick);
        float tremble = REVEAL_TREMBLE * ArtifactClient.reveal(partialTick);
        RandomSource random = player.getRandom();
        Vector3f at = new Vector3f(artifactCenter).add(
                Mth.sin((player.tickCount + partialTick) * 3F) * REFUSE_SWING * refuse + (random.nextFloat() - 0.5F) * tremble,
                (random.nextFloat() - 0.5F) * tremble,
                0F);
        renderHeldItem(event, player, event.getItemStack(), at, ARTIFACT_SIZE * (1F + REVEAL_GROWTH * ArtifactClient.reveal(partialTick)));

        hintAnchor.set(artifactCenter.x(), artifactCenter.y() + ARTIFACT_SIZE * 0.7F, artifactCenter.z(), 1F)
                .mul(poseStack.last().pose())
                .mul(RenderSystem.getModelViewMatrix())
                .mul(RenderSystem.getProjectionMatrix());
        hintAnchor.div(hintAnchor.w());
        hintVisible = true;
    }

    private static void renderArm(LocalPlayer player, PoseStack poseStack, MultiBufferSource buffers, int light, Vector3f palmPoint, float side) {
        if (player.isInvisible() || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(palmPoint.x(), palmPoint.y(), palmPoint.z());
        poseStack.mulPose(Axis.YP.rotationDegrees(side * -66F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * 63F));
        poseStack.translate(side * 4F / 16F, -11F / 16F, 0F);
        if (side > 0) {
            renderer.renderRightHand(poseStack, buffers, light, player);
        } else {
            renderer.renderLeftHand(poseStack, buffers, light, player);
        }
        poseStack.popPose();
    }

    private static void renderFeedingHand(RenderHandEvent event, LocalPlayer player, float mainSide) {
        float side = -mainSide;
        float t = ArtifactClient.feedProgress(event.getPartialTick());
        float reach = (float) Mth.smoothstep(Mth.clampedMap(t, 0F, REACH_END, 0F, 1F))
                * (1F - (float) Mth.smoothstep(Mth.clampedMap(t, RETURN_START, 1F, 0F, 1F)));
        float insert = (float) Mth.smoothstep(Mth.clampedMap(t, REACH_END, INSERT_END, 0F, 1F));

        Vector3f lift = new Vector3f(PALM_UP).mul(side, 1F, 1F).mul(HELD_ITEM_SIZE / 2F);
        Vector3f rest = new Vector3f(OFF_PALM).mul(-side, 1F, 1F);
        Vector3f beside = new Vector3f(artifactCenter).sub(lift).add(side * ARTIFACT_SIZE * 0.6F, 0F, 0F);
        Vector3f palmPoint = rest.lerp(beside, reach);

        renderArm(player, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), palmPoint, side);

        Vector3f onPalm = new Vector3f(palmPoint).add(lift);
        ItemStack fed = ArtifactClient.fedItem();
        if (!fed.isEmpty() && t < INSERT_END) {
            renderHeldItem(event, player, fed, onPalm.lerp(artifactCenter, insert), HELD_ITEM_SIZE * (1F - 0.8F * insert));
        } else if (!event.getItemStack().isEmpty()) {
            renderHeldItem(event, player, event.getItemStack(), onPalm, HELD_ITEM_SIZE);
        }
    }

    private static void renderHeldItem(RenderHandEvent event, LocalPlayer player, ItemStack stack, Vector3f at, float size) {
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(at.x(), at.y(), at.z());
        poseStack.mulPose(Axis.YP.rotationDegrees(20F));
        poseStack.scale(size, size, size);
        Minecraft.getInstance().getItemRenderer().renderStatic(player, stack, ItemDisplayContext.FIXED, false,
                poseStack, event.getMultiBufferSource(), player.level(), event.getPackedLight(), OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
