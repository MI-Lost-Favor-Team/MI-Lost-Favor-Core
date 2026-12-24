package dev.wp.milfcore.client.feature.artifact;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.artifact.UnknownArtifacts;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.List;
import java.util.stream.IntStream;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class UnknownArtifactRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ModelResourceLocation CLOSED = model("closed");
    static final List<ModelResourceLocation> OPEN = IntStream.rangeClosed(0, 5).mapToObj(i -> model("open_" + i)).toList();

    private static ItemStack hovered = ItemStack.EMPTY;
    private static ItemStack lastHovered = ItemStack.EMPTY;

    private UnknownArtifactRenderer(Minecraft minecraft) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
    }

    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(MILostFavorCore.locate("item/unknown_artifact_" + name));
    }

    @SubscribeEvent
    public static void onRegisterModels(ModelEvent.RegisterAdditional event) {
        event.register(CLOSED);
        OPEN.forEach(event::register);
    }

    @SubscribeEvent
    public static void onRegisterColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, layer) -> layer == 1 ? FastColor.ARGB32.opaque(RevealStyle.of(UnknownArtifacts.tier(stack)).windowColor) : -1, MILFItems.UNKNOWN_ARTIFACT);
    }

    @SubscribeEvent
    public static void onRegisterExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private UnknownArtifactRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new UnknownArtifactRenderer(Minecraft.getInstance());
                return renderer;
            }
        }, MILFItems.UNKNOWN_ARTIFACT);
    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        lastHovered = hovered;
        hovered = ItemStack.EMPTY;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGatherTooltip(RenderTooltipEvent.GatherComponents event) {
        hovered = event.getItemStack();
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        render(stack, isOpen(stack, context) ? OPEN.getFirst() : CLOSED, poseStack, buffers, light, overlay);
        poseStack.popPose();
    }

    private static boolean isOpen(ItemStack stack, ItemDisplayContext context) {
        return switch (context) {
            case GUI -> isHovered(stack);
            case GROUND, FIXED, HEAD, NONE -> false;
            default -> true;
        };
    }

    private static boolean isHovered(ItemStack stack) {
        if (stack == hovered || stack == lastHovered) return true;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof AbstractContainerScreen<?> screen) return stack == screen.getMenu().getCarried();
        return minecraft.player != null && stack == minecraft.player.getMainHandItem();
    }

    static void render(ItemStack stack, ModelResourceLocation shell, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemRenderer itemRenderer = minecraft.getItemRenderer();
        ItemStack relic = UnknownArtifacts.relicStack(stack);
        if (relic.isEmpty()) shell = CLOSED;
        itemRenderer.render(stack, ItemDisplayContext.NONE, false, poseStack, buffers, light, overlay, minecraft.getModelManager().getModel(shell));
        if (shell == CLOSED) return;

        BakedModel relicModel = itemRenderer.getModel(relic, minecraft.level, null, 0);
        poseStack.pushPose();
        if (relicModel.isGui3d()) {
            poseStack.translate(0F, 0F, 0.09F);
            poseStack.scale(0.56F, 0.56F, 0.1F);
        } else poseStack.scale(0.56F, 0.56F, 1.2F);
        itemRenderer.render(relic, ItemDisplayContext.GUI, false, poseStack, buffers, LightTexture.FULL_BRIGHT, overlay, relicModel);
        poseStack.popPose();
    }
}
