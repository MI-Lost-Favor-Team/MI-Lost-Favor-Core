package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.nbt.CompoundTag;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageWrapper;
import net.p3pp3rf1y.sophisticatedstorage.block.TankStorageWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = StorageWrapper.class, remap = false)
public abstract class StorageWrapperMixin {
    @ModifyReturnValue(method = {"saveData", "saveCanonicalData"}, at = @At("RETURN"), require = 3, remap = false)
    private CompoundTag milf$dropItemSettings(CompoundTag original) {
        if (!((Object) this instanceof TankStorageWrapper)) return original;
        original.remove(StorageWrapper.SORT_BY_TAG);
        original.remove(StorageWrapper.NUMBER_OF_INVENTORY_SLOTS_TAG);
        original.remove("columnsTaken");
        return original;
    }
}
