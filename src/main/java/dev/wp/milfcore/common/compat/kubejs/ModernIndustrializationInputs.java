package dev.wp.milfcore.common.compat.kubejs;

import aztech.modern_industrialization.compat.kubejs.recipe.FluidInputComponent;
import aztech.modern_industrialization.compat.kubejs.recipe.ItemInputComponent;
import aztech.modern_industrialization.machines.recipe.MachineRecipe;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;

import java.util.Set;

public final class ModernIndustrializationInputs implements RecipeInputExtractor {
    @Override
    public Boolean extract(RecipeComponent<?> component, Object value, Set<Object> out) {
        if (component instanceof ItemInputComponent) {
            if (!(value instanceof MachineRecipe.ItemInput input)) return false;
            RecipeKeys.addItems(input.ingredient(), out);
            return true;
        }
        if (component instanceof FluidInputComponent) {
            if (!(value instanceof MachineRecipe.FluidInput input)) return false;
            RecipeKeys.addFluids(input.fluid(), out);
            return true;
        }
        return null;
    }
}
