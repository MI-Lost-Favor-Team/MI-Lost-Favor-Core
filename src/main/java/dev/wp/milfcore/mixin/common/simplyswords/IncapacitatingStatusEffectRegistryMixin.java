package dev.wp.milfcore.mixin.common.simplyswords;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import net.sweenus.simplyswords.api.IncapacitatingStatusEffectRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("simplyswords"))
@Mixin(value = IncapacitatingStatusEffectRegistry.class, remap = false)
public abstract class IncapacitatingStatusEffectRegistryMixin {
    @Inject(method = "isIncapacitated", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$noEffectsNotIncapacitated(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity != null && entity.getActiveEffectsMap().isEmpty()) {
            cir.setReturnValue(false);
        }
    }
}
