package dev.wp.milfcore.common.compat.kubejs;

import dev.latvian.mods.kubejs.ingredient.NamespaceIngredient;
import dev.latvian.mods.kubejs.ingredient.RegExIngredient;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.EitherRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.FluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.ListRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.MapRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentValue;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.component.TimeComponent;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.kubejs.recipe.schema.UnknownKubeRecipe;
import dev.latvian.mods.kubejs.util.TinyMap;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class RecipeKeys {
    private static final Map<Class<?>, Boolean> NEVER_MATCHES = new ConcurrentHashMap<>();
    private static final List<RecipeInputExtractor> EXTRACTORS = new ArrayList<>();

    static {
        if (ModList.get().isLoaded("modern_industrialization")) EXTRACTORS.add(new ModernIndustrializationInputs());
    }

    private RecipeKeys() {
    }

    public static Set<Object> newSet() {
        return Collections.newSetFromMap(new IdentityHashMap<>());
    }

    public static boolean inputs(KubeRecipe recipe, Set<Object> out) {
        try {
            if (recipe instanceof UnknownKubeRecipe) {
                Recipe<?> original = recipe.getOriginalRecipe();
                if (original == null) return true;
                List<Ingredient> ingredients = original.getIngredients();
                if (ingredients == null) return true;
                for (Ingredient ingredient : ingredients) if (ingredient != null) addItems(ingredient, out);
                return true;
            }
            for (RecipeComponentValue<?> value : recipe.inputValues()) if (!value(value.key.component, value.value, out)) return false;
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static boolean outputs(KubeRecipe recipe, RegistryAccess access, Set<Object> out) {
        try {
            if (recipe instanceof UnknownKubeRecipe) {
                Recipe<?> original = recipe.getOriginalRecipe();
                if (original == null) return true;
                ItemStack result = original.getResultItem(access);
                if (result != null && !result.isEmpty()) out.add(result.getItem());
                return true;
            }
            for (RecipeComponentValue<?> value : recipe.outputValues()) if (!value(value.key.component, value.value, out)) return false;
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static Set<Object> wanted(ReplacementMatchInfo info, Map<Object, Set<Object>> cache) {
        Object match = info.match();
        Set<Object> wanted = newSet();
        if (match instanceof FluidStack stack) {
            if (!stack.isEmpty()) wanted.add(stack.getFluid());
            return wanted;
        }
        if (match instanceof FluidIngredient fluids) {
            addFluids(fluids, wanted);
            return wanted;
        }
        if (info.exact() || !(match instanceof Ingredient ingredient) || !itemBased(ingredient)) return null;
        ICustomIngredient custom = ingredient.getCustomIngredient();
        if (custom instanceof RegExIngredient || custom instanceof NamespaceIngredient) {
            Set<Object> known = cache.get(custom);
            if (known != null) return known;
            addItems(ingredient, wanted);
            cache.put(custom, wanted);
            return wanted;
        }
        addItems(ingredient, wanted);
        return wanted;
    }

    public static void addItems(Ingredient ingredient, Set<Object> out) {
        for (ItemStack stack : ingredient.getItems()) if (!stack.isEmpty()) out.add(stack.getItem());
    }

    public static void addFluids(FluidIngredient ingredient, Set<Object> out) {
        for (FluidStack stack : ingredient.getStacks()) if (!stack.isEmpty()) out.add(stack.getFluid());
    }

    private static boolean itemBased(Ingredient ingredient) {
        if (!ingredient.isCustom()) return true;
        ICustomIngredient custom = ingredient.getCustomIngredient();
        if (custom instanceof CompoundIngredient compound) {
            for (Ingredient child : compound.children()) if (!itemBased(child)) return false;
            return true;
        }
        return custom instanceof RegExIngredient || custom instanceof NamespaceIngredient;
    }

    private static boolean value(RecipeComponent<?> component, Object value, Set<Object> out) {
        if (value == null) return true;
        if (component instanceof IngredientComponent) {
            if (!(value instanceof Ingredient ingredient)) return false;
            addItems(ingredient, out);
            return true;
        }
        if (component instanceof ItemStackComponent) {
            if (!(value instanceof ItemStack stack)) return false;
            if (!stack.isEmpty()) out.add(stack.getItem());
            return true;
        }
        if (component instanceof SizedIngredientComponent) {
            if (!(value instanceof SizedIngredient sized)) return false;
            addItems(sized.ingredient(), out);
            return true;
        }
        if (component instanceof FluidIngredientComponent) {
            if (!(value instanceof FluidIngredient fluids)) return false;
            addFluids(fluids, out);
            return true;
        }
        if (component instanceof SizedFluidIngredientComponent) {
            if (!(value instanceof SizedFluidIngredient sized)) return false;
            addFluids(sized.ingredient(), out);
            return true;
        }
        if (component instanceof FluidStackComponent) {
            if (!(value instanceof FluidStack stack)) return false;
            if (!stack.isEmpty()) out.add(stack.getFluid());
            return true;
        }
        if (component instanceof ListRecipeComponent<?> list) {
            if (!(value instanceof List<?> values)) return false;
            for (Object element : values) if (!value(list.component(), element, out)) return false;
            return true;
        }
        if (component instanceof MapRecipeComponent<?, ?> map) {
            if (!(value instanceof TinyMap<?, ?> entries)) return false;
            for (TinyMap.Entry<?, ?> entry : entries.entries()) if (!value(map.component(), entry.value(), out)) return false;
            return true;
        }
        if (component instanceof EitherRecipeComponent<?, ?> either) {
            if (!(value instanceof Either<?, ?> pick)) return false;
            if (pick.left().isPresent()) return value(either.left(), pick.left().get(), out);
            return pick.right().isPresent() && value(either.right(), pick.right().get(), out);
        }
        for (RecipeInputExtractor extractor : EXTRACTORS) {
            Boolean handled = extractor.extract(component, value, out);
            if (handled != null) return handled;
        }
        return plain(component) || neverMatches(component);
    }

    private static boolean plain(RecipeComponent<?> component) {
        return component instanceof NumberComponent || component instanceof StringComponent || component instanceof BooleanComponent || component instanceof TimeComponent;
    }

    private static boolean neverMatches(RecipeComponent<?> component) {
        return NEVER_MATCHES.computeIfAbsent(component.getClass(), type -> {
            try {
                return type.getMethod("matches", RecipeMatchContext.class, Object.class, ReplacementMatchInfo.class).getDeclaringClass() == RecipeComponent.class;
            } catch (ReflectiveOperationException e) {
                return false;
            }
        });
    }
}
