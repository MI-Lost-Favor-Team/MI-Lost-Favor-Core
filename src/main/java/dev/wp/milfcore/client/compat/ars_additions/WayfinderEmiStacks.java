package dev.wp.milfcore.client.compat.ars_additions;

import com.github.jarva.arsadditions.common.item.data.WayfinderData;
import com.github.jarva.arsadditions.common.recipe.LocateStructureRecipe;
import com.github.jarva.arsadditions.setup.registry.AddonDataComponentRegistry;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.github.jarva.arsadditions.setup.registry.AddonRecipeRegistry;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Comparator;

public final class WayfinderEmiStacks {
    public static void register(EmiRegistry registry) {
        Item wayfinder = AddonItemRegistry.WAYFINDER.get();
        DataComponentType<WayfinderData> data = AddonDataComponentRegistry.WAYFINDER_DATA.get();
        registry.setDefaultComparison(wayfinder, Comparison.compareData(stack -> stack.getItemStack().get(data)));

        EmiStack previous = EmiStack.of(wayfinder);
        for (RecipeHolder<LocateStructureRecipe> recipe : registry.getRecipeManager().getAllRecipesFor(AddonRecipeRegistry.LOCATE_STRUCTURE_TYPE.get()).stream()
                .sorted(Comparator.comparing(r -> r.value().getName().getString()))
                .toList()) {
            Component name = recipe.value().getName();
            ItemStack stack = new ItemStack(wayfinder);
            stack.set(data, new WayfinderData(name));
            stack.set(DataComponents.ITEM_NAME, wayfinder.getDescription().copy().append(": ").append(name));

            EmiStack emiStack = EmiStack.of(stack);
            registry.addEmiStackAfter(emiStack, previous);
            previous = emiStack;
        }
    }
}
