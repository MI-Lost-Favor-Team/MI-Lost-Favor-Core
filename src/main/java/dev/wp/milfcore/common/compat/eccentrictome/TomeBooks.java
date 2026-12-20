package dev.wp.milfcore.common.compat.eccentrictome;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public final class TomeBooks {
    public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(MILostFavorCore.NAMESPACE, "eccentrictome_books"));

    private static final boolean PATCHOULI = ModList.get().isLoaded("patchouli");
    private static final boolean MODONOMICON = ModList.get().isLoaded("modonomicon");

    private TomeBooks() {
    }

    public static boolean isBook(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(TAG)) {
            return true;
        }
        Item item = stack.getItem();
        return PATCHOULI && PatchouliBooks.isBookItem(item) || MODONOMICON && ModonomiconBooks.isBookItem(item);
    }
}
