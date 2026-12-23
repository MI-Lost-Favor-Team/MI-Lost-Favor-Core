package dev.wp.milfcore.mixin.client.mowziesmobs;

import com.bobmowzie.mowziesmobs.client.model.tools.MMModelAnimator;
import dev.wp.milfcore.client.compat.mowziesmobs.AnimatorLeak;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("mowziesmobs"))
@Mixin(value = MMModelAnimator.class, remap = false)
public abstract class MMModelAnimatorMixin {
    @Inject(method = "create", at = @At("RETURN"), remap = false)
    private static void milf$track(CallbackInfoReturnable<MMModelAnimator> cir) {
        AnimatorLeak.register(cir.getReturnValue());
    }
}
