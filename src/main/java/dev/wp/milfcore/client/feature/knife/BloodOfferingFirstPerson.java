package dev.wp.milfcore.client.feature.knife;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.knife.BloodOffering;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class BloodOfferingFirstPerson {

    // replaces red concrete, which had clotting issues
    private static final ResourceLocation DROP = MILostFavorCore.locate("textures/misc/blood_drop.png");

    private BloodOfferingFirstPerson() {
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isUsingItem() || !player.getUseItem().is(MILFItems.RITUAL_KNIFE)) return;
        event.setCanceled(true);
        float ticks = player.getTicksUsingItem() + event.getPartialTick();
        float raise = 1F - Mth.square(1F - Math.min(ticks / 6F, 1F));
        float side = player.getMainArm() == HumanoidArm.RIGHT ? 1F : -1F;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0F, (raise - 1F) * 0.8F, 0F);
        if (event.getHand() == InteractionHand.MAIN_HAND) renderKnife(event, player, ticks, side);
        else {
            renderHand(event, player, side);
            renderVial(event, player, ticks, side);
            renderDrop(event, ticks, side);
        }
        pose.popPose();
    }

    private static void renderHand(RenderHandEvent event, LocalPlayer player, float side) {
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(side * 0.06F, 0.1F, -0.8F);
        pose.mulPose(Axis.ZP.rotationDegrees(side * -70F));
        pose.mulPose(Axis.YP.rotationDegrees(side * 90F));
        pose.translate(side * -0.375F, -0.75F, 0F);
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        if (side > 0F) renderer.renderLeftHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        else renderer.renderRightHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        pose.popPose();
    }

    private static void renderVial(RenderHandEvent event, LocalPlayer player, float ticks, float side) {
        boolean filled = ticks >= BloodOffering.FILLED_AT;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(side * 0.17F, -0.27F, -0.75F);
        if (side > 0F) pose.mulPose(Axis.YP.rotationDegrees(180F));
        pose.scale(0.25F, 0.25F, 0.25F);
        renderItem(event, player, new ItemStack(filled ? MILFItems.CRIMSON_VEIL_ELIXIR.get() : MILFItems.CRIMSON_VEIL_VIAL.get()));
        pose.popPose();
    }

    private static void renderDrop(RenderHandEvent event, float ticks, float side) {
        if (ticks < BloodOffering.PRICK_AT || ticks >= BloodOffering.FILLED_AT) {
            return;
        }
        float time = (ticks - BloodOffering.PRICK_AT) % BloodOffering.DROP_INTERVAL;
        float size = Math.min(time / 12F, 1F) * 0.07F;
        float fall = Mth.square(Math.max(time - 12F, 0F) / 8F) * 0.14F;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(side * 0.1F, -0.01F - fall, -0.66F);
        pose.scale(size, size, size);
        Matrix4f matrix = pose.last().pose();
        VertexConsumer buffer = event.getMultiBufferSource().getBuffer(RenderType.text(DROP));
        buffer.addVertex(matrix, -0.5F, 0F, 0F).setColor(-1).setUv(0F, 0F).setLight(event.getPackedLight());
        buffer.addVertex(matrix, -0.5F, -1F, 0F).setColor(-1).setUv(0F, 1F).setLight(event.getPackedLight());
        buffer.addVertex(matrix, 0.5F, -1F, 0F).setColor(-1).setUv(1F, 1F).setLight(event.getPackedLight());
        buffer.addVertex(matrix, 0.5F, 0F, 0F).setColor(-1).setUv(1F, 0F).setLight(event.getPackedLight());
        pose.popPose();
    }

    private static void renderKnife(RenderHandEvent event, LocalPlayer player, float ticks, float side) {
        float x = 0.31F;
        float y = 0.01F;
        if (ticks < BloodOffering.PRICK_AT) {
            x += 0.12F - Mth.square(Math.max(ticks - 6F, 0F) / 6F) * 0.12F;
        } else {
            float leave = Mth.clamp((ticks - BloodOffering.PRICK_AT - 1F) / 8F, 0F, 1F);
            x += leave * 0.48F;
            y -= leave * leave * 0.7F;
        }
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(side * x, y, -0.7F);
        pose.mulPose(Axis.ZP.rotationDegrees(side > 0F ? 135F : -45F));
        pose.scale(0.42F, 0.42F, 0.42F);
        renderItem(event, player, player.getUseItem());
        pose.popPose();
    }

    private static void renderItem(RenderHandEvent event, LocalPlayer player, ItemStack stack) {
        Minecraft.getInstance().getItemRenderer().renderStatic(player, stack, ItemDisplayContext.NONE, false, event.getPoseStack(),
                event.getMultiBufferSource(), player.level(), event.getPackedLight(), OverlayTexture.NO_OVERLAY, 0);
    }
}
