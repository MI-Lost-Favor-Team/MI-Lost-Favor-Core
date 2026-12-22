package dev.wp.milfcore.client.feature.artifact;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.client.feature.artifact.ArtifactClient.State;
import dev.wp.milfcore.common.items.artifact.UnknownArtifacts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class ArtifactHandRenderer {
    static final float ARTIFACT_SIZE = 0.3F;
    private static final float OFFERED_ITEM_SIZE = 0.15F;
    private static final float RELIC_SIZE = 0.42F;
    private static final float ARM_SCALE = 0.62F;
    private static final int CRACK_STAGES = 5;

    private static final Vector3f MAIN_HAND = new Vector3f(0.36F, -0.4F, -0.8F);
    private static final Vector3f OFF_HAND = new Vector3f(0.4F, -0.42F, -0.8F);
    private static final Vector3f RAISED_HAND = new Vector3f(0.13F, -0.32F, -0.76F);
    private static final Vector3f RAISED_ARTIFACT = new Vector3f(0F, -0.1F, -0.78F);

    private static final Vector3f artifactPos = new Vector3f();
    private static final Vector3f offeredItemPos = new Vector3f();

    private ArtifactHandRenderer() {
    }

    static Vector3f artifactPos() {
        return new Vector3f(artifactPos);
    }

    static Vector3f offeredItemPos() {
        return new Vector3f(offeredItemPos);
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean mainHand = event.getHand() == InteractionHand.MAIN_HAND;
        boolean switchingFromArtifact = mainHand && UnknownArtifacts.is(event.getItemStack());
        if (player == null || !ArtifactClient.isActive(player) && !switchingFromArtifact) {
            return;
        }
        event.setCanceled(true);
        float side = (player.getMainArm() == HumanoidArm.RIGHT) == mainHand ? 1F : -1F;
        if (mainHand) {
            renderMainHand(event, player, side);
        } else {
            renderOffHand(event, player, side);
        }
    }

    private static void renderMainHand(RenderHandEvent event, LocalPlayer player, float side) {
        float partialTick = event.getPartialTick();
        float raised = raisedAmount(partialTick);
        float lowered = ArtifactClient.state() == State.IDLE ? event.getEquipProgress() * 0.6F : loweredAmount(partialTick);

        Vector3f hand = handPos(MAIN_HAND, side, raised).sub(0F, lowered, 0F);
        renderArm(event, player, hand, side);

        float bob = Mth.sin((player.tickCount + partialTick) * 0.09F) * 0.008F;
        artifactPos.set(MAIN_HAND).mul(side, 1F, 1F).add(0F, ARTIFACT_SIZE / 2F + 0.03F + bob, 0F)
                .lerp(RAISED_ARTIFACT, raised)
                .sub(0F, lowered, 0F);
        if (ArtifactClient.state() == State.SHOWING_RELIC) {
            renderRelic(event, player);
        } else {
            renderArtifact(event, player);
        }
        HandParticles.render(event.getPoseStack(), event.getMultiBufferSource(), partialTick);
        RequiredItemsRenderer.render(event.getPoseStack(), event.getMultiBufferSource(), artifactPos, side, partialTick);
    }

    private static void renderOffHand(RenderHandEvent event, LocalPlayer player, float side) {
        float partialTick = event.getPartialTick();
        float raised = raisedAmount(partialTick);
        float progress = ArtifactClient.stateProgress(partialTick);
        float hidden = 1F - ArtifactClient.offhandHeight(partialTick);

        Vector3f hand = handPos(OFF_HAND, side, raised).sub(0F, hidden * 0.45F + loweredAmount(partialTick), 0F);
        Vector3f nearArtifact = artifactPos().add(side * 0.24F, -0.11F, 0.02F);
        ItemStack stack = event.getItemStack();
        float size = OFFERED_ITEM_SIZE * (1F - raised);
        float inserted = 0F;
        if (ArtifactClient.state() == State.FEEDING) {
            hand.lerp(nearArtifact, smoothstep(progress, 0F, 0.4F) - smoothstep(progress, 0.75F, 1F));
            if (progress < 0.7F) {
                stack = ArtifactClient.offeredItem();
                inserted = smoothstep(progress, 0.4F, 0.7F);
                size *= 1F - 0.7F * inserted;
            }
        } else if (ArtifactClient.state() == State.REFUSING && !ArtifactClient.offeredItem().isEmpty()) {
            hand.lerp(nearArtifact, smoothstep(progress, 0F, 0.33F) - smoothstep(progress, 0.33F, 0.55F));
            hand.add(side * 0.09F * Mth.sin(Mth.clampedMap(progress, 0.33F, 1F, 0F, Mth.PI)), 0F, 0F);
        }
        renderArm(event, player, hand, side);

        offeredItemPos.set(hand).add(0F, 0.09F, 0F).lerp(artifactPos, inserted);
        if (size > 0F && !stack.isEmpty()) {
            PoseStack poseStack = event.getPoseStack();
            poseStack.pushPose();
            applyItemTransform(poseStack, offeredItemPos, size);
            renderItem(event, player, stack, event.getPackedLight());
            poseStack.popPose();
        }
    }

    private static void renderArtifact(RenderHandEvent event, LocalPlayer player) {
        float partialTick = event.getPartialTick();
        float time = player.tickCount + partialTick;
        float openProgress = ArtifactClient.openProgress(partialTick);
        float shake = Mth.square(ArtifactClient.shakeAmount(partialTick)) * Mth.sin(time * 2.8F);
        float flash = ArtifactClient.flashAmount(partialTick);
        float size = ARTIFACT_SIZE * (1F + 0.1F * openProgress);
        if (ArtifactClient.state() == State.MINIGAME) {
            flash = Math.max(flash, ArtifactMinigame.pulse(partialTick));
        } else if (ArtifactClient.state() == State.OPENING) {
            size *= 1F - 0.2F * ArtifactClient.stateProgress(partialTick);
        }
        size *= 1F + 0.18F * flash;

        Vector3f pos = artifactPos().add(shake * 0.045F, 0F, 0F);
        if (openProgress > 0F) {
            renderRays(event, pos, time, openProgress, 0.6F * openProgress + 0.3F * flash);
        }

        ItemStack stack = UnknownArtifacts.is(event.getItemStack()) ? event.getItemStack() : player.getMainHandItem();
        if (ArtifactClient.state() == State.OPENING) {
            stack = ArtifactClient.openedArtifact();
        }
        int blockLight = Math.max(LightTexture.block(event.getPackedLight()), (int) (15F * Math.max(openProgress, flash)));

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        applyItemTransform(poseStack, pos, size);
        poseStack.mulPose(Axis.ZP.rotationDegrees(shake * 14F));
        renderItem(event, player, stack, LightTexture.pack(blockLight, LightTexture.sky(event.getPackedLight())));
        if (openProgress > 0F && ArtifactMinigame.progress() > 0F) {
            renderCracks(event);
        }
        poseStack.popPose();
    }

    private static void renderCracks(RenderHandEvent event) {
        int stage = Mth.ceil(ArtifactMinigame.progress() * CRACK_STAGES) - 1;
        ResourceLocation texture = MILostFavorCore.locate("textures/misc/artifact_cracks_" + stage + ".png");
        int color = FastColor.ARGB32.lerp(0.35F, 0xFFFFFFFF, FastColor.ARGB32.opaque(ArtifactClient.style().color));
        Matrix4f pose = event.getPoseStack().last().pose();
        VertexConsumer buffer = event.getMultiBufferSource().getBuffer(RenderType.text(texture));
        buffer.addVertex(pose, -0.5F, 0.5F, 0.04F).setColor(color).setUv(0F, 0F).setLight(LightTexture.FULL_BRIGHT);
        buffer.addVertex(pose, -0.5F, -0.5F, 0.04F).setColor(color).setUv(0F, 1F).setLight(LightTexture.FULL_BRIGHT);
        buffer.addVertex(pose, 0.5F, -0.5F, 0.04F).setColor(color).setUv(1F, 1F).setLight(LightTexture.FULL_BRIGHT);
        buffer.addVertex(pose, 0.5F, 0.5F, 0.04F).setColor(color).setUv(1F, 0F).setLight(LightTexture.FULL_BRIGHT);
    }

    private static void renderRelic(RenderHandEvent event, LocalPlayer player) {
        float partialTick = event.getPartialTick();
        float progress = ArtifactClient.stateProgress(partialTick);
        float grow = Math.min(1F, progress * 4F);
        float size = RELIC_SIZE * (grow + 0.35F * Mth.sin(grow * Mth.PI));
        float spin = Mth.square(Math.max(0F, 1F - progress * 1.6F)) * 540F;
        renderRays(event, artifactPos, player.tickCount + partialTick, 1F + progress, Math.max(0F, 1F - progress * 1.4F));

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        applyItemTransform(poseStack, artifactPos, size);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        renderItem(event, player, player.getMainHandItem(), LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    private static void renderRays(RenderHandEvent event, Vector3f center, float time, float scale, float alpha) {
        RevealStyle style = ArtifactClient.style();
        int color = FastColor.ARGB32.color((int) (alpha * 200F), style.color);
        int transparent = FastColor.ARGB32.color(0, style.color);
        RandomSource random = RandomSource.create(432L);

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(center.x(), center.y(), center.z() - 0.03F);
        poseStack.mulPose(Axis.ZP.rotation(time * 0.01F));
        VertexConsumer buffer = event.getMultiBufferSource().getBuffer(RenderType.dragonRays());
        for (int i = 0; i < style.rays * Math.min(1F, scale); i++) {
            float length = Mth.nextFloat(random, 0.22F, 0.42F) * (0.5F + scale);
            float halfWidth = length * Mth.nextFloat(random, 0.05F, 0.1F);
            Matrix4f pose = new Matrix4f(poseStack.last().pose()).rotateZ(Mth.TWO_PI * i / style.rays + random.nextFloat() * 0.5F);
            buffer.addVertex(pose, 0F, 0F, 0F).setColor(color);
            buffer.addVertex(pose, length, -halfWidth, 0F).setColor(transparent);
            buffer.addVertex(pose, length, halfWidth, 0F).setColor(transparent);
        }
        poseStack.popPose();
    }

    private static void renderArm(RenderHandEvent event, LocalPlayer player, Vector3f hand, float side) {
        if (player.isInvisible() || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) {
            return;
        }
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(hand.x(), hand.y(), hand.z());
        poseStack.mulPose(Axis.YP.rotationDegrees(side * -90F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * 40F));
        poseStack.mulPose(Axis.XP.rotationDegrees(19F));
        poseStack.scale(ARM_SCALE, ARM_SCALE, ARM_SCALE);
        poseStack.translate(side * 4F / 16F, -10F / 16F, 0F);
        if (side > 0F) {
            renderer.renderRightHand(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player);
        } else {
            renderer.renderLeftHand(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player);
        }
        poseStack.popPose();
    }

    private static void applyItemTransform(PoseStack poseStack, Vector3f pos, float size) {
        poseStack.translate(pos.x(), pos.y(), pos.z());
        poseStack.mulPose(Axis.YP.rotation((float) Mth.atan2(-pos.x(), -pos.z())));
        poseStack.scale(size, size, size);
    }

    private static void renderItem(RenderHandEvent event, LocalPlayer player, ItemStack stack, int light) {
        Minecraft.getInstance().getItemRenderer().renderStatic(player, stack, ItemDisplayContext.GUI, false,
                event.getPoseStack(), event.getMultiBufferSource(), player.level(), light, OverlayTexture.NO_OVERLAY, 0);
    }

    private static Vector3f handPos(Vector3f idlePos, float side, float raised) {
        return new Vector3f(idlePos).lerp(RAISED_HAND, raised).mul(side, 1F, 1F);
    }

    private static float raisedAmount(float partialTick) {
        return switch (ArtifactClient.state()) {
            case IDLE, FEEDING, REFUSING -> 0F;
            case RAISING -> smoothstep(ArtifactClient.stateProgress(partialTick), 0F, 1F);
            case MINIGAME, OPENING, SHOWING_RELIC -> 1F;
        };
    }

    private static float loweredAmount(float partialTick) {
        if (ArtifactClient.state() != State.SHOWING_RELIC) {
            return 0F;
        }
        return 0.9F * Mth.square(Mth.clampedMap(ArtifactClient.stateProgress(partialTick), 0.8F, 1F, 0F, 1F));
    }

    private static float smoothstep(float value, float from, float to) {
        return (float) Mth.smoothstep(Mth.clampedMap(value, from, to, 0F, 1F));
    }
}
