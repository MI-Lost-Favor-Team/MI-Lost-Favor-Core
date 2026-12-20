package dev.wp.milfcore.mixin.common.animusnv;

import com.breakinblocks.animusnv.compat.arsnouveau.BlockEntityArcaneRune;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.wp.milfcore.common.compat.animus.ArcaneRuneSource;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = {@Condition("animusnv"), @Condition("ars_nouveau")})
@Mixin(value = BlockEntityArcaneRune.class, remap = false)
public abstract class BlockEntityArcaneRuneMixin {
    @ModifyExpressionValue(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lcom/breakinblocks/animusnv/compat/arsnouveau/BlockEntityArcaneRune;getSource()I"),
            remap = false)
    private int milf$pullFromJars(int stored) {
        return ArcaneRuneSource.topUp((BlockEntityArcaneRune) (Object) this, stored);
    }
}
