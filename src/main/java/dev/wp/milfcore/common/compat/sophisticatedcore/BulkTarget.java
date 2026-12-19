package dev.wp.milfcore.common.compat.sophisticatedcore;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.inventory.IItemHandlerSimpleInserter;

import java.util.ArrayList;
import java.util.List;

public final class BulkTarget {
    private final IItemHandlerSimpleInserter target;
    private final Int2ObjectOpenHashMap<List<ItemStack>> refused;

    public BulkTarget(IItemHandlerSimpleInserter target, boolean memo) {
        this.target = target;
        this.refused = memo ? new Int2ObjectOpenHashMap<>() : null;
    }

    public ItemStack simulate(ItemStack stack) {
        int hash = 0;
        if (refused != null) {
            hash = ItemStack.hashItemAndComponents(stack);
            List<ItemStack> candidates = refused.get(hash);
            if (candidates != null) {
                for (ItemStack candidate : candidates) {
                    if (ItemStack.isSameItemSameComponents(candidate, stack)) {
                        return stack;
                    }
                }
            }
        }
        ItemStack remainder = target.insertItem(stack, true);
        if (refused != null && remainder.getCount() >= stack.getCount()) {
            refused.computeIfAbsent(hash, key -> new ArrayList<>(1)).add(stack.copyWithCount(1));
        }
        return remainder;
    }

    public void inserted() {
        if (refused != null && !refused.isEmpty()) {
            refused.clear();
        }
    }
}
