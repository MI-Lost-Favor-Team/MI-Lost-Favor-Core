package dev.wp.milfcore.common.compat.sophisticatedcore;

import dev.wp.milfcore.mixin.common.sophisticatedcore.CachedFailedInsertInventoryHandlerAccessor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedcore.controller.ControllerBlockEntityBase;
import net.p3pp3rf1y.sophisticatedcore.inventory.CachedFailedInsertInventoryHandler;
import net.p3pp3rf1y.sophisticatedcore.inventory.IItemHandlerSimpleInserter;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public final class BulkInsert {
    private static final Object NONE = new Object();

    private BulkInsert() {
    }

    @Nullable
    public static IItemHandlerSimpleInserter cachedTarget(Map<Object, Object> cache, Object handler) {
        Object target = cache.get(handler);
        if (target == null) {
            IItemHandlerSimpleInserter found = handler instanceof IItemHandler itemHandler ? target(itemHandler) : null;
            target = found == null ? NONE : found;
            cache.put(handler, target);
        }
        return target == NONE ? null : (IItemHandlerSimpleInserter) target;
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
