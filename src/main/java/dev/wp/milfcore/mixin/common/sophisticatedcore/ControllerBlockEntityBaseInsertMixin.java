package dev.wp.milfcore.mixin.common.sophisticatedcore;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.controller.ControllerBlockEntityBase;
import net.p3pp3rf1y.sophisticatedcore.controller.ControllerStorageKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

@Restriction(require = @Condition("sophisticatedcore"))
@Mixin(value = ControllerBlockEntityBase.class, remap = false)
public abstract class ControllerBlockEntityBaseInsertMixin {
    @Unique
    private Set<ControllerStorageKey> milf$simulatedStorages;

    @WrapMethod(method = "insertItem(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/item/ItemStack;", remap = false)
    private ItemStack milf$simulateEachStorageOnce(ItemStack stack, boolean simulate, boolean insertIntoAnyEmpty, Operation<ItemStack> original) {
        if (!simulate) {
            return original.call(stack, simulate, insertIntoAnyEmpty);
        }
        Set<ControllerStorageKey> outer = milf$simulatedStorages;
        milf$simulatedStorages = new HashSet<>();
        try {
            return original.call(stack, simulate, insertIntoAnyEmpty);
        } finally {
            milf$simulatedStorages = outer;
        }
    }

    @Inject(
            method = "insertIntoStorage(Lnet/p3pp3rf1y/sophisticatedcore/controller/ControllerStorageKey;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void milf$skipSimulatedStorage(ControllerStorageKey storageKey, ItemStack remaining, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
        if (simulate && milf$simulatedStorages != null && !milf$simulatedStorages.add(storageKey)) {
            cir.setReturnValue(remaining);
        }
    }
}
