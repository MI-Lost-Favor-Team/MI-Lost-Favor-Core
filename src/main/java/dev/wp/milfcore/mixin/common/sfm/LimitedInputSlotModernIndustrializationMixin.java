package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.LimitedInputSlot;
import dev.wp.milfcore.common.compat.sfm.FluidRefusals;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = {@Condition("sfm"), @Condition("modern_industrialization")})
@Mixin(value = LimitedInputSlot.class, remap = false)
public abstract class LimitedInputSlotModernIndustrializationMixin {
    @Shadow
    public Object handler;

    @Inject(method = "extract(J)Ljava/lang/Object;", at = @At("HEAD"), remap = false)
    private void milf$forgetRefusalsOfDrainedHandler(long amount, CallbackInfoReturnable<Object> cir) {
        FluidRefusals.forget(handler);
    }
}
