package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.wp.milfcore.common.compat.sophisticatedstorage.RememberedFluid;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedstorage.block.TankFluidHandler;
import net.p3pp3rf1y.sophisticatedstorage.block.TankLinkedStorageHostWrapper;
import net.p3pp3rf1y.sophisticatedstorage.block.TankStorageWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = TankStorageWrapper.class, remap = false)
public abstract class TankStorageWrapperMixin {
    @Shadow
    @Final
    private BooleanSupplier locked;

    @Shadow
    @Final
    private Supplier<HolderLookup.Provider> registries;

    @Shadow
    public abstract TankFluidHandler getTankFluidHandler();

    @ModifyExpressionValue(
            method = "getTankFluidHandler",
            at = @At(value = "NEW", target = "net/p3pp3rf1y/sophisticatedstorage/block/TankFluidHandler"),
            remap = false
    )
    private TankFluidHandler milf$rememberForLinkedEndpoints(TankFluidHandler original) {
        if ((Object) this instanceof TankLinkedStorageHostWrapper) ((RememberedFluid) (Object) original).milf$rememberUnlocked();
        return original;
    }

    @ModifyReturnValue(method = "partitionContents", at = @At("RETURN"), remap = false)
    private CompoundTag milf$keepRemembered(CompoundTag original, FluidStack fluid, List<ItemStack> upgrades, boolean retainSettings) {
        if (!retainSettings || !fluid.isEmpty() || !locked.getAsBoolean()) return original;
        FluidStack remembered = ((RememberedFluid) (Object) getTankFluidHandler()).milf$remembered();
        if (!remembered.isEmpty()) original.getCompound("contents").getCompound("tankFluid").put(RememberedFluid.TAG, remembered.save(registries.get()));
        return original;
    }
}
