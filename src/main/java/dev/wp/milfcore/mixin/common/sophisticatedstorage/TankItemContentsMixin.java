package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.wp.milfcore.common.compat.sophisticatedstorage.RememberedFluid;
import dev.wp.milfcore.common.compat.sophisticatedstorage.TankComponents;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedstorage.block.TankItemContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = TankItemContents.class, remap = false)
public abstract class TankItemContentsMixin {
    @Inject(method = "write", at = @At("TAIL"), remap = false)
    private static void milf$trim(ItemStack stack, CompoundTag data, HolderLookup.Provider registries, CallbackInfo ci) {
        TankComponents.trim(stack);
        TankComponents.writeRemembered(stack, data.getCompound("contents").getCompound("tankFluid").getCompound(RememberedFluid.TAG));
    }

    @ModifyReturnValue(method = "read", at = @At("RETURN"), remap = false)
    private static CompoundTag milf$readRemembered(CompoundTag original, ItemStack stack) {
        CompoundTag remembered = TankComponents.readRemembered(stack);
        if (!remembered.isEmpty()) original.getCompound("contents").getCompound("tankFluid").put(RememberedFluid.TAG, remembered);
        return original;
    }

    @Inject(method = "clearContents", at = @At("TAIL"), remap = false)
    private static void milf$clearRemembered(ItemStack stack, CallbackInfo ci) {
        TankComponents.writeRemembered(stack, new CompoundTag());
    }
}
