package dev.wp.milfcore.client.lectern;

import com.hollingsworth.arsnouveau.client.container.StoredItemStack;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Creative tab order: the first position of an item in the creative search tab, variants (potions,
 * books) at their own position when the tab lists them separately, and a name tie break. Reads the
 * tab once per instance, so the order is current whenever a sort is selected or the screen opens.
 */
public final class CreativeTabComparator implements StoredItemStack.IStoredItemStackComparator {
    public static final int TYPE = 2;

    private final Order order;
    private boolean reversed;

    public CreativeTabComparator(boolean reversed) {
        this.reversed = reversed;
        this.order = Order.build();
    }

    @Override
    public int compare(StoredItemStack first, StoredItemStack second) {
        int result = Integer.compare(this.order.position(first.getStack()), this.order.position(second.getStack()));
        if (result == 0) {
            result = first.getDisplayName().compareTo(second.getDisplayName());
        }
        return this.reversed ? -result : result;
    }

    @Override
    public boolean isReversed() {
        return this.reversed;
    }

    @Override
    public void setReversed(boolean reversed) {
        this.reversed = reversed;
    }

    @Override
    public int type() {
        return TYPE;
    }

    private record Variant(ItemStack stack, int position) {
    }

    private static final class Order {
        private final Map<Item, Integer> firstPositions;
        private final Map<Item, List<Variant>> variants;

        private Order(Map<Item, Integer> firstPositions, Map<Item, List<Variant>> variants) {
            this.firstPositions = firstPositions;
            this.variants = variants;
        }

        private static Order build() {
            Collection<ItemStack> displayed = CreativeModeTabs.searchTab().getDisplayItems();
            Map<Item, Integer> firstPositions = new HashMap<>(displayed.size());
            Map<Item, List<Variant>> variants = new HashMap<>();
            Map<Item, DataComponentMap> firstSeen = new HashMap<>(displayed.size());
            int position = 0;
            for (ItemStack stack : displayed) {
                if (stack.isEmpty()) {
                    continue;
                }
                Item item = stack.getItem();
                DataComponentMap components = stack.getComponents();
                if (firstSeen.putIfAbsent(item, components) == null) {
                    firstPositions.put(item, position);
                } else if (!components.equals(firstSeen.get(item))) {
                    variants.computeIfAbsent(item, key -> new ArrayList<>(2)).add(new Variant(stack.copy(), position));
                }
                position++;
            }
            return new Order(firstPositions, variants);
        }

        private int position(ItemStack stack) {
            List<Variant> itemVariants = this.variants.get(stack.getItem());
            if (itemVariants != null) {
                for (Variant variant : itemVariants) {
                    if (ItemStack.isSameItemSameComponents(variant.stack(), stack)) {
                        return variant.position();
                    }
                }
            }
            Integer position = this.firstPositions.get(stack.getItem());
            return position != null ? position : Integer.MAX_VALUE;
        }
    }
}
