package dev.wp.milfcore.mixin.common.kubejs;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.wp.milfcore.common.compat.kubejs.RecipeOutputIndexHolder;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("kubejs"))
@Mixin(value = KubeRecipe.class, remap = false)
public abstract class KubeRecipeMixin {
    @Inject(method = "save", at = @At("HEAD"), remap = false)
    private void milf$outputsMayHaveChanged(CallbackInfo ci) {
        KubeRecipe recipe = (KubeRecipe) (Object) this;
        if (recipe.type != null && recipe.type.event instanceof RecipeOutputIndexHolder holder) holder.milf$markDirty(recipe);
    }
}
