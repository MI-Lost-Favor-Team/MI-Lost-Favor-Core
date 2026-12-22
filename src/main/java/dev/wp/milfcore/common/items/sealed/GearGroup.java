package dev.wp.milfcore.common.items.sealed;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;
import java.util.Locale;

public enum GearGroup {
    WEAPON(Items.DIAMOND_SWORD, Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.MACE),
    ARMOR(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.SHIELD),
    TOOL(Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE, Items.FISHING_ROD, Items.SHEARS);

    private final List<Item> items;

    GearGroup(Item... items) {
        this.items = List.of(items);
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public boolean accepts(Holder<Enchantment> enchantment) {
        return items.stream().anyMatch(item -> new ItemStack(item).isPrimaryItemFor(enchantment));
    }
}
