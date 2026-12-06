package dev.wp.milfcore.mixin.common.modern_industrialization;

import aztech.modern_industrialization.inventory.FilledItemStorage;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("modern_industrialization"))
@Mixin(value = FilledItemStorage.class, remap = false)
public interface FilledItemStorageMixin {
    @Inject(method = "isFull", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$hoistSlotCount(IItemHandler handler, CallbackInfoReturnable<Boolean> cir) {
        if (handler instanceof FilledItemStorage) {
            return;
        }
        int slots = handler.getSlots();
        for (int index = 0; index < slots; index++) {
            if (handler.getStackInSlot(index).getCount() < handler.getSlotLimit(index)) {
                cir.setReturnValue(false);
                return;
            }
        }
        cir.setReturnValue(true);
    }
}
