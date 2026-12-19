package dev.wp.milfcore.common.sophisticatedcore;

import dev.wp.milfcore.mixin.common.sophisticatedcore.CachedFailedInsertInventoryHandlerAccessor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedcore.controller.ControllerBlockEntityBase;
import net.p3pp3rf1y.sophisticatedcore.inventory.CachedFailedInsertInventoryHandler;
import net.p3pp3rf1y.sophisticatedcore.inventory.IItemHandlerSimpleInserter;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;
import org.jetbrains.annotations.Nullable;

public final class BulkInsert {
    private BulkInsert() {
    }

    @Nullable
    public static IItemHandlerSimpleInserter target(IItemHandler handler) {
        Object inner = handler instanceof CachedFailedInsertInventoryHandler<?> wrapper
                ? ((CachedFailedInsertInventoryHandlerAccessor) wrapper).milf$wrapped().get()
                : handler;
        if (inner instanceof ITrackedContentsItemHandler || inner instanceof ControllerBlockEntityBase) {
            return (IItemHandlerSimpleInserter) inner;
        }
        return null;
    }

    public static ItemStack insert(IItemHandlerSimpleInserter target, ItemStack stack) {
        ItemStack remaining = stack.copy();
        while (!remaining.isEmpty()) {
            int before = remaining.getCount();
            remaining = target.insertItem(remaining, false);
            if (remaining.getCount() == before) {
                return remaining;
            }
        }
        return ItemStack.EMPTY;
    }
}
