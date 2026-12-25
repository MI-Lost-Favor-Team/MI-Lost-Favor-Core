package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import dev.wp.milfcore.common.compat.sophisticatedstorage.TankComponents;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedstorage.crafting.StorageTierUpgradeRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = StorageTierUpgradeRecipe.class, remap = false)
public abstract class StorageTierUpgradeRecipeMixin {
    @Inject(method = "updateTankUpgradeSlots", at = @At("TAIL"), remap = false)
    private static void milf$trim(ItemStack upgradedStorage, CallbackInfo ci) {
        TankComponents.trim(upgradedStorage);
    }
}
