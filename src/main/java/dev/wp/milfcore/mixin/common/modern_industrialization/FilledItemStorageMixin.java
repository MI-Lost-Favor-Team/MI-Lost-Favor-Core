package dev.wp.milfcore.mixin.common.modern_industrialization;

import aztech.modern_industrialization.inventory.FilledItemStorage;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;

@Restriction(require = @Condition("modern_industrialization"))
@Mixin(value = FilledItemStorage.class, remap = false)
public interface FilledItemStorageMixin {
    @WrapMethod(method = "isFull(Lnet/neoforged/neoforge/items/IItemHandler;)Z", remap = false)
    private static boolean milf$hoistSlotCount(IItemHandler handler, Operation<Boolean> original) {
        if (handler instanceof FilledItemStorage) return original.call(handler);
        int slots = handler.getSlots();
        for (int index = 0; index < slots; index++) if (handler.getStackInSlot(index).getCount() < handler.getSlotLimit(index)) return false;
        return true;
    }
}
