package dev.wp.milfcore.common.compat.hexerei;

import net.minecraft.core.RegistryAccess;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class WoodcutterRecipeFilter {
    public static volatile boolean enabled = true;

    private static final List<TagKey<Item>> TAGS = List.of(
            ItemTags.BOATS, ItemTags.SIGNS, ItemTags.WOODEN_SLABS, ItemTags.WOODEN_STAIRS, ItemTags.WOODEN_DOORS,
            ItemTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_BUTTONS, ItemTags.WOODEN_FENCES, ItemTags.FENCE_GATES, ItemTags.WOODEN_PRESSURE_PLATES
    );

    private static Collection<RecipeHolder<?>> relevant;

    private WoodcutterRecipeFilter() {
    }

    public static void reset() {
        relevant = null;
    }

    public static Collection<RecipeHolder<?>> relevant(RecipeManager manager, RegistryAccess access) {
        if (!enabled) return manager.getRecipes();
        Collection<RecipeHolder<?>> cached = relevant;
        if (cached != null) return cached;
        List<RecipeHolder<?>> out = new ArrayList<>();
        for (RecipeHolder<?> holder : manager.getRecipes()) {
            if (holder.value().getType() != RecipeType.CRAFTING) continue;
            ItemStack output = holder.value().getResultItem(access);
            for (TagKey<Item> tag : TAGS) {
                if (output.is(tag)) {
                    out.add(holder);
                    break;
                }
            }
        }
        relevant = out;
        return out;
    }
}
