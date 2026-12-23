package dev.wp.milfcore.mixin.common.hexerei;

import dev.wp.milfcore.common.compat.hexerei.WoodcutterRecipeFilter;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Restriction(require = @Condition("hexerei"))
@Mixin(targets = "net.joefoxe.hexerei.data.recipes.WoodcutterRecipes", remap = false)
public abstract class WoodcutterRecipesMixin {
    @Inject(method = "createRecipes", at = @At("HEAD"), remap = false)
    private static void milf$startPass(MinecraftServer server, CallbackInfo ci) {
        WoodcutterRecipeFilter.reset();
    }

    @Inject(method = "createRecipes", at = @At("RETURN"), remap = false)
    private static void milf$endPass(MinecraftServer server, CallbackInfo ci) {
        WoodcutterRecipeFilter.reset();
    }

    @Redirect(
            method = "createRecipes",
            remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipes()Ljava/util/Collection;")
    )
    private static Collection<RecipeHolder<?>> milf$onlyRecipesThePassCanUse(RecipeManager manager) {
        return WoodcutterRecipeFilter.relevant(manager, ServerLifecycleHooks.getCurrentServer().registryAccess());
    }
}
