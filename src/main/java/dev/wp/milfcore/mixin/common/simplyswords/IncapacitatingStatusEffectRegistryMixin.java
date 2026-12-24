package dev.wp.milfcore.mixin.common.simplyswords;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import net.sweenus.simplyswords.api.IncapacitatingStatusEffectRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("simplyswords"))
@Mixin(value = IncapacitatingStatusEffectRegistry.class, remap = false)
public abstract class IncapacitatingStatusEffectRegistryMixin {
    @ModifyExpressionValue(method = "isIncapacitated", at = @At(value = "INVOKE", target = "Ljava/util/Set;isEmpty()Z"), remap = false)
    private static boolean milf$noEffectsNotIncapacitated(boolean nothingRegistered, LivingEntity entity) {
        return nothingRegistered || entity.getActiveEffectsMap().isEmpty();
    }
}
