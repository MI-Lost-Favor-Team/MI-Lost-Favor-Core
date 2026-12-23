package dev.wp.milfcore.mixin.common.modern_industrialization;

import aztech.modern_industrialization.inventory.MIInventory;
import aztech.modern_industrialization.inventory.MIItemStorage;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("modern_industrialization"))
@Mixin(value = MIInventory.class, remap = false)
public abstract class MIInventoryMixin {
    @Shadow
    @Final
    public MIItemStorage itemStorage;

    @WrapOperation(
            method = "autoExtractItems",
            remap = false,
            at = @At(value = "INVOKE", target = "Laztech/modern_industrialization/inventory/FilledItemStorage;isFull(Lnet/neoforged/neoforge/items/IItemHandler;)Z", remap = false)
    )
    private boolean milf$skipFullScanWhenNothingToMove(IItemHandler target, Operation<Boolean> original) {
        IItemHandler own = this.itemStorage.itemHandler;
        int slots = own.getSlots();
        for (int index = 0; index < slots; index++) {
            ItemStack stack = own.getStackInSlot(index);
            if (!stack.isEmpty()) return original.call(target);
        }
        return true;
    }
}
