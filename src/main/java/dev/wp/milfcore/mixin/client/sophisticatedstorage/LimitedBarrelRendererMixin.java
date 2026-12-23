package dev.wp.milfcore.mixin.client.sophisticatedstorage;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wp.milfcore.client.compat.sophisticatedstorage.BarrelCountText;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.MultiBufferSource;
import net.p3pp3rf1y.sophisticatedstorage.client.render.LimitedBarrelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Restriction(require = {@Condition("sophisticatedstorage"), @Condition("sophisticatedcore")})
@Mixin(value = LimitedBarrelRenderer.class, remap = false)
public abstract class LimitedBarrelRendererMixin {
    @Redirect(
            method = "renderItemCounts",
            remap = false,
            at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedcore/util/CountAbbreviator;abbreviate(II)Ljava/lang/String;", remap = false)
    )
    private String milf$cachedAbbreviation(int count, int maxLength) {
        return BarrelCountText.abbreviate(count, maxLength);
    }

    @Redirect(
            method = "renderItemCounts",
            remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I")
    )
    private int milf$cachedVisualOrder(Font font, Component text, float x, float y, int color, boolean shadow, Matrix4f matrix, MultiBufferSource buffer, Font.DisplayMode mode, int background, int light) {
        return font.drawInBatch(BarrelCountText.ordered(text), x, y, color, shadow, matrix, buffer, mode, background, light);
    }
}
