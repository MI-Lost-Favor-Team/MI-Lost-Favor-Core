package dev.wp.milfcore.mixin.client.malum;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.wp.milfcore.client.compat.malum.CodexViewport;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.swedz.dreadful_curses.book.CurseProgressionScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Restriction(require = {@Condition("malum"), @Condition("lodestone"), @Condition("dreadful_curses")})
@Mixin(value = CurseProgressionScreen.class, remap = false)
public abstract class CurseProgressionScreenMixin {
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
}
