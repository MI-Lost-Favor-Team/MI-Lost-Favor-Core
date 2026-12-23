package dev.wp.milfcore.mixin.common.kubejs;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipesKubeEvent;
import dev.latvian.mods.kubejs.recipe.filter.RecipeFilter;
import dev.wp.milfcore.common.compat.kubejs.RecipeOutputIndex;
import dev.wp.milfcore.common.compat.kubejs.RecipeOutputIndexHolder;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

@Restriction(require = @Condition("kubejs"))
@Mixin(value = RecipesKubeEvent.class, remap = false)
public abstract class RecipesKubeEventMixin implements RecipeOutputIndexHolder {
    @Unique
    private RecipeOutputIndex milf$index;

    @WrapOperation(
            method = "recipeStream",
            remap = false,
            at = @At(value = "INVOKE", target = "Ljava/util/Collection;stream()Ljava/util/stream/Stream;", remap = false)
    )
    private Stream<KubeRecipe> milf$startFromTheIndexedRecipes(Collection<KubeRecipe> all, Operation<Stream<KubeRecipe>> original, @Local(argsOnly = true) RecipeFilter filter) {
        if (!RecipeOutputIndex.enabled) return original.call(all);
        RecipesKubeEvent event = (RecipesKubeEvent) (Object) this;
        if (milf$index == null || !milf$index.isFor(all.size())) milf$index = RecipeOutputIndex.build(all, event.registries.access());
        List<KubeRecipe> candidates = milf$index.candidates(filter);
        return candidates == null ? original.call(all) : candidates.stream();
    }

    @Override
    public void milf$markDirty(KubeRecipe recipe) {
        if (milf$index != null) milf$index.markDirty(recipe);
    }
}
