package dev.wp.milfcore.mixin.client.malum;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.sammy.malum.client.screen.codex.helper.CodexRenderHelper;
import com.sammy.malum.client.screen.codex.screens.progression.AbstractProgressionCodexScreen;
import dev.wp.milfcore.client.compat.malum.CodexViewport;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = {@Condition("malum"), @Condition("lodestone")})
@Mixin(value = CodexRenderHelper.class, remap = false)
public abstract class CodexRenderHelperMixin {
    @ModifyExpressionValue(
            method = "renderTransitionFade",
            at = @At(value = "CONSTANT", args = "intValue=" + CodexViewport.STOCK_INSIDE_WIDTH)
    )
    private static int milf$fadeWidth(int stock, @Local(argsOnly = true) AbstractProgressionCodexScreen screen) {
        return CodexViewport.insideWidth(screen.width);
    }

    @ModifyExpressionValue(
            method = "renderTransitionFade",
            at = @At(value = "CONSTANT", args = "intValue=" + CodexViewport.STOCK_INSIDE_HEIGHT)
    )
    private static int milf$fadeHeight(int stock, @Local(argsOnly = true) AbstractProgressionCodexScreen screen) {
        return CodexViewport.insideHeight(screen.height);
    }
}
