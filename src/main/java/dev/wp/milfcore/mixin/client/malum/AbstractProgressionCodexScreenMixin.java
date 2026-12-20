package dev.wp.milfcore.mixin.client.malum;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.client.screen.codex.screens.progression.AbstractProgressionCodexScreen;
import dev.wp.milfcore.client.compat.malum.CodexViewport;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

@Restriction(require = {@Condition("malum"), @Condition("lodestone")})
@Mixin(value = AbstractProgressionCodexScreen.class, remap = false)
public abstract class AbstractProgressionCodexScreenMixin {
    @ModifyConstant(method = "getGuiLeft", constant = @Constant(intValue = CodexViewport.STOCK_FRAME_WIDTH))
    private int milf$frameWidth(int stock) {
        return CodexViewport.frameWidth(((Screen) (Object) this).width);
    }

    @ModifyConstant(method = "getGuiTop", constant = @Constant(intValue = CodexViewport.STOCK_FRAME_HEIGHT))
    private int milf$frameHeight(int stock) {
        return CodexViewport.frameHeight(((Screen) (Object) this).height);
    }

    @ModifyConstant(method = "isInView", constant = @Constant(intValue = CodexViewport.STOCK_INSIDE_WIDTH))
    private int milf$viewWidth(int stock) {
        return CodexViewport.insideWidth((Screen) (Object) this);
    }

    @ModifyConstant(method = "isInView", constant = @Constant(intValue = CodexViewport.STOCK_INSIDE_HEIGHT))
    private int milf$viewHeight(int stock) {
        return CodexViewport.insideHeight((Screen) (Object) this);
    }

    @ModifyConstant(method = "constrictEntryRendering", constant = @Constant(intValue = CodexViewport.STOCK_INSIDE_WIDTH))
    private int milf$scissorWidth(int stock) {
        return CodexViewport.insideWidth((Screen) (Object) this);
    }

    @ModifyConstant(method = "constrictEntryRendering", constant = @Constant(intValue = CodexViewport.STOCK_INSIDE_HEIGHT))
    private int milf$scissorHeight(int stock) {
        return CodexViewport.insideHeight((Screen) (Object) this);
    }

    @ModifyConstant(method = "render", constant = @Constant(floatValue = CodexViewport.STOCK_INSIDE_WIDTH / 2f))
    private float milf$originX(float stock) {
        return CodexViewport.insideWidth((Screen) (Object) this) / 2f;
    }

    @ModifyConstant(method = "render", constant = @Constant(floatValue = CodexViewport.STOCK_INSIDE_HEIGHT / 2f))
    private float milf$originY(float stock) {
        return CodexViewport.insideHeight((Screen) (Object) this) / 2f;
    }

    @WrapOperation(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/sammy/malum/client/screen/codex/helper/CodexRenderHelper;renderTexture(Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/PoseStack;FFIFFII)V"
            )
    )
    private void milf$renderFrame(ResourceLocation texture, PoseStack pose, float x, float y, int z, float u, float v, int width, int height, Operation<Void> original) {
        CodexViewport.renderFrame((Screen) (Object) this, texture, pose, x, y, z, width, height, () -> original.call(texture, pose, x, y, z, u, v, width, height));
    }

    @ModifyConstant(method = "renderFade", constant = @Constant(floatValue = CodexViewport.STOCK_INSIDE_WIDTH))
    private float milf$fadeWidth(float stock) {
        return CodexViewport.insideWidth((Screen) (Object) this);
    }

    @ModifyConstant(method = "renderFade", constant = @Constant(floatValue = CodexViewport.STOCK_INSIDE_HEIGHT))
    private float milf$fadeHeight(float stock) {
        return CodexViewport.insideHeight((Screen) (Object) this);
    }

    @WrapOperation(
            method = "renderBackground(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/ResourceLocation;FF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lteam/lodestar/lodestone/systems/rendering/VFXBuilders$ScreenVFXBuilder;setPositionWithWidth(FFFF)Lteam/lodestar/lodestone/systems/rendering/VFXBuilders$ScreenVFXBuilder;"
            )
    )
    private VFXBuilders.ScreenVFXBuilder milf$backgroundSize(VFXBuilders.ScreenVFXBuilder builder, float x, float y, float width, float height, Operation<VFXBuilders.ScreenVFXBuilder> original) {
        Screen screen = (Screen) (Object) this;
        return original.call(builder, x, y, (float) CodexViewport.insideWidth(screen), (float) CodexViewport.insideHeight(screen));
    }

    @WrapOperation(
            method = "renderBackground(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/ResourceLocation;FF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lteam/lodestar/lodestone/systems/rendering/VFXBuilders$ScreenVFXBuilder;setUVWithWidth(FFFFFF)Lteam/lodestar/lodestone/systems/rendering/VFXBuilders$ScreenVFXBuilder;"
            )
    )
    private VFXBuilders.ScreenVFXBuilder milf$backgroundUv(VFXBuilders.ScreenVFXBuilder builder, float u, float v, float width, float height, float textureWidth, float textureHeight, Operation<VFXBuilders.ScreenVFXBuilder> original) {
        float[] window = CodexViewport.backgroundWindow((Screen) (Object) this, u, v, width, height, textureWidth, textureHeight);
        if (window == null) {
            return original.call(builder, u, v, width, height, textureWidth, textureHeight);
        }
        return original.call(builder, window[0], window[1], window[2], window[3], textureWidth, textureHeight);
    }
}
