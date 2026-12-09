package dev.wp.milfcore.mixin.client.sophisticatedcore;

import dev.emi.emi.api.recipe.EmiRecipe;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.emi.CraftingSpecEmiRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = {@Condition("sophisticatedcore"), @Condition("emi")})
@Mixin(value = CraftingSpecEmiRecipe.class, remap = false)
public abstract class CraftingSpecEmiRecipeMixin {
    @Inject(method = "supportsRecipeTree", at = @At("HEAD"), cancellable = true)
    private void milf$noTreeWithoutOutputs(CallbackInfoReturnable<Boolean> cir) {
        if (((EmiRecipe) (Object) this).getOutputs().isEmpty()) {
            cir.setReturnValue(false);
        }
    }
}
