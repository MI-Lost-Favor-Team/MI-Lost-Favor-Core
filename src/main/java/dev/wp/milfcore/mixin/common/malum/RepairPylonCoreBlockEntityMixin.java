package dev.wp.milfcore.mixin.common.malum;

import com.sammy.malum.common.block.curiosities.repair_pylon.RepairPylonCoreBlockEntity;
import com.sammy.malum.common.block.storage.IMalumSpecialItemAccessPoint;
import com.sammy.malum.common.recipe.spirit_repair.SpiritRepairRecipe;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("malum"))
@Mixin(value = RepairPylonCoreBlockEntity.class, remap = false)
public abstract class RepairPylonCoreBlockEntityMixin {
    @Shadow
    public abstract SpiritRepairRecipe updateRecipe();

    @Inject(method = "isRepairTargetValid", at = @At("RETURN"))
    private void milf$keepRecipeOnRejectedTarget(IMalumSpecialItemAccessPoint provider, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            updateRecipe();
        }
    }
}
