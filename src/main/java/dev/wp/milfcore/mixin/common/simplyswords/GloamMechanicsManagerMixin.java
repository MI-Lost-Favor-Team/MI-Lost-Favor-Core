package dev.wp.milfcore.mixin.common.simplyswords;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import net.sweenus.simplyswords.world.GloamMechanicsManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("simplyswords"))
@Mixin(value = GloamMechanicsManager.class, remap = false)
public abstract class GloamMechanicsManagerMixin {
    @Inject(method = "isGrasped", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$noEffectsNotGrasped(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity != null && entity.getActiveEffectsMap().isEmpty()) {
            cir.setReturnValue(false);
        }
    }
}
