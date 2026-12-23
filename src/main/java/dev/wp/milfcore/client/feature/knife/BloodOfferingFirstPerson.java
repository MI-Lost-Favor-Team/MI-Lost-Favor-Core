package dev.wp.milfcore.client.feature.knife;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.knife.BloodOffering;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class BloodOfferingFirstPerson {

    private static final float RAISE_TICKS = 6F;
    private static final float CUT_AT = 8F;
    private static final float VIAL_HEIGHT = -0.24F;
    private static final float WOUND_HEIGHT = 0.02F;
    private static final float DROP_SIZE = 0.016F;
    private static final int DROPS = 3;
    private static final ItemStack BLOOD = new ItemStack(Items.RED_CONCRETE);

    private BloodOfferingFirstPerson() {
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isUsingItem() || !player.getUseItem().is(MILFItems.RITUAL_KNIFE)) {
            return;
        }
        event.setCanceled(true);
        float ticks = player.getTicksUsingItem() + event.getPartialTick();
        float raise = 1F - Mth.square(1F - Math.min(ticks / RAISE_TICKS, 1F));
        float side = player.getMainArm() == HumanoidArm.RIGHT ? 1F : -1F;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0F, (raise - 1F) * 0.8F, 0F);
        if (event.getHand() == InteractionHand.MAIN_HAND) {
            renderKnife(event, player, ticks, side);
        } else {
            renderCutHand(event, player, side);
            renderVial(event, player, ticks, side);
            if (ticks >= CUT_AT) {
                renderBlood(event, player, ticks - CUT_AT, side * 0.045F);
            }
        }
        pose.popPose();
    }

    private static void renderCutHand(RenderHandEvent event, LocalPlayer player, float side) {
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(side * 0.06F, 0.1F, -0.8F);
        pose.mulPose(Axis.ZP.rotationDegrees(side * -42F));
        pose.mulPose(Axis.YP.rotationDegrees(side * 90F));
        pose.translate(side * -0.375F, -0.75F, 0F);
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        if (side > 0F) {
            renderer.renderLeftHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        } else {
            renderer.renderRightHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        }
        pose.popPose();
    }

    private static void renderVial(RenderHandEvent event, LocalPlayer player, float ticks, float side) {
        boolean filled = ticks >= BloodOffering.DURATION * 0.7F;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(side * 0.095F, VIAL_HEIGHT, -0.75F);
        if (side > 0F) {
            pose.mulPose(Axis.YP.rotationDegrees(180F));
        }
        pose.scale(0.25F, 0.25F, 0.25F);
        renderItem(event, player, new ItemStack(filled ? MILFItems.CRIMSON_VEIL_ELIXIR.get() : MILFItems.CRIMSON_VEIL_VIAL.get()));
        pose.popPose();
    }

    private static void renderBlood(RenderHandEvent event, LocalPlayer player, float ticks, float x) {
        float depth = -0.66F;
        float wound = Math.min(ticks / RAISE_TICKS, 1F);
        renderBloodBox(event, player, x, WOUND_HEIGHT, depth, 0.015F, 0.1F * wound);
        for (int drop = 0; drop < DROPS; drop++) {
            float fall = ticks / 9F - (float) drop / DROPS;
            if (fall > 0F) {
                float progress = Mth.square(Mth.frac(fall));
                renderBloodBox(event, player, x, Mth.lerp(progress, WOUND_HEIGHT - 0.05F, VIAL_HEIGHT + 0.08F), depth, DROP_SIZE, DROP_SIZE * 1.5F);
            }
        }
    }

    private static void renderBloodBox(RenderHandEvent event, LocalPlayer player, float x, float y, float z, float width, float height) {
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(width, height, 0.01F);
        renderItem(event, player, BLOOD);
        pose.popPose();
    }

    private static void renderKnife(RenderHandEvent event, LocalPlayer player, float ticks, float side) {
        float sweep = Mth.sin(ticks * 0.45F) * 0.12F;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(side * (0.15F + sweep), 0.03F - sweep * 0.4F, -0.62F);
        pose.mulPose(Axis.ZP.rotationDegrees(side > 0F ? 115F : -25F));
        pose.scale(0.42F, 0.42F, 0.42F);
        renderItem(event, player, player.getUseItem());
        pose.popPose();
    }

    private static void renderItem(RenderHandEvent event, LocalPlayer player, ItemStack stack) {
        Minecraft.getInstance().getItemRenderer().renderStatic(player, stack, ItemDisplayContext.NONE, false, event.getPoseStack(),
                event.getMultiBufferSource(), player.level(), event.getPackedLight(), OverlayTexture.NO_OVERLAY, 0);
    }
}
