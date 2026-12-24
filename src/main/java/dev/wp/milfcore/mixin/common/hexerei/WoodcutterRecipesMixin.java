package dev.wp.milfcore.mixin.common.hexerei;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.wp.milfcore.common.compat.hexerei.WoodcutterRecipeFilter;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.joefoxe.hexerei.data.recipes.WoodcutterRecipes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

@Restriction(require = @Condition("hexerei"))
@Mixin(value = WoodcutterRecipes.class, remap = false)
public abstract class WoodcutterRecipesMixin {
    @ModifyExpressionValue(
            method = "createRecipes",
            remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipes()Ljava/util/Collection;")
    )
    private static Collection<RecipeHolder<?>> milf$onlyRecipesThePassCanUse(
            Collection<RecipeHolder<?>> recipes,
            MinecraftServer server,
            @Share("relevant") LocalRef<Collection<RecipeHolder<?>>> relevant
    ) {
        if (relevant.get() == null) relevant.set(WoodcutterRecipeFilter.relevant(recipes, server.registryAccess()));
        return relevant.get();
    }
}
