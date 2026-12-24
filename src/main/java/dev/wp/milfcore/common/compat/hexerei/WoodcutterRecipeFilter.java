package dev.wp.milfcore.common.compat.hexerei;

import net.minecraft.core.RegistryAccess;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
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

    private WoodcutterRecipeFilter() {
    }

    public static Collection<RecipeHolder<?>> relevant(Collection<RecipeHolder<?>> recipes, RegistryAccess access) {
        if (!enabled) return recipes;
        List<RecipeHolder<?>> out = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value().getType() != RecipeType.CRAFTING) continue;
            ItemStack output = holder.value().getResultItem(access);
            for (TagKey<Item> tag : TAGS) {
                if (output.is(tag)) {
                    out.add(holder);
                    break;
                }
            }
        }
        return out;
    }
}
