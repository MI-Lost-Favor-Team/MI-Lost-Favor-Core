package dev.wp.milfcore.mixin.common.wayward_attributes;

import dev.wp.milfcore.common.compat.wayward_attributes.DynamicWeaponSweep;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.wayward_attributes.tweaks.SweepAttackTweaks;

@Restriction(require = @Condition("wayward_attributes"))
@Mixin(value = SweepAttackTweaks.class, remap = false)
public abstract class SweepAttackTweaksMixin {

    @Inject(method = "addSwordProperties", at = @At("HEAD"), cancellable = true)
    private static void milf$keepDynamicAttributes(Item item, DataComponentPatch.Builder builder, float damage, float radius, CallbackInfo ci) {
        if (DynamicWeaponSweep.hasNoStoredAttributes(item.components())) {
            ci.cancel();
        }
    }
}
