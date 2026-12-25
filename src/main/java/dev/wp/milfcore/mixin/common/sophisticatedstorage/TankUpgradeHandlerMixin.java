package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.p3pp3rf1y.sophisticatedstorage.block.TankUpgradeHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = TankUpgradeHandler.class, remap = false)
public abstract class TankUpgradeHandlerMixin {
    @ModifyExpressionValue(
            method = "setStackInSlot",
            at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedstorage/block/TankUpgradeHandler;canReplace(ILnet/minecraft/world/item/ItemStack;)Z"),
            remap = false
    )
    private boolean milf$acceptSyncAndSettings(boolean original, int slot, ItemStack stack) {
        return original || Thread.currentThread().getThreadGroup() != SidedThreadGroups.SERVER
                || ItemStack.isSameItem(((TankUpgradeHandler) (Object) this).getStackInSlot(slot), stack);
    }

    @ModifyExpressionValue(
            method = "extractItem",
            at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedstorage/block/TankUpgradeHandler;canReplace(ILnet/minecraft/world/item/ItemStack;)Z"),
            remap = false
    )
    private boolean milf$leaveRefusalToTheSlot(boolean original, int slot, int amount, boolean simulate) {
        return original || simulate;
    }
}
