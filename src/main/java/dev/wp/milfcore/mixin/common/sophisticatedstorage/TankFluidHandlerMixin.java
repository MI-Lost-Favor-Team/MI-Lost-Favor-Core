package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import dev.wp.milfcore.common.compat.sophisticatedstorage.RememberedFluid;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedstorage.block.ContentsFilteredFluidHandler;
import net.p3pp3rf1y.sophisticatedstorage.block.TankFluidHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = TankFluidHandler.class, remap = false)
public abstract class TankFluidHandlerMixin implements RememberedFluid {
    @Shadow
    private FluidStack contents;

    @Shadow
    @Final
    private ContentsFilteredFluidHandler lockedHandler;

    @Unique
    private static final String MILF$TAG = "lockedFluid";

    @Unique
    private FluidStack milf$remembered = FluidStack.EMPTY;

    @Override
    public FluidStack milf$remembered() {
        return milf$remembered;
    }

    @Inject(method = "onContentsChanged", at = @At("TAIL"), remap = false)
    private void milf$remember(CallbackInfo ci) {
        if (!contents.isEmpty()) {
            milf$remembered = contents.copy();
        } else if (!lockedHandler.isLocked().getAsBoolean()) {
            milf$remembered = FluidStack.EMPTY;
        }
    }

    @Inject(method = "save", at = @At("RETURN"), remap = false)
    private void milf$save(HolderLookup.Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
        if (contents.isEmpty() && !milf$remembered.isEmpty()) {
            cir.getReturnValue().put(MILF$TAG, milf$remembered.save(registries));
        }
    }

    @Inject(method = "load", at = @At("RETURN"), remap = false)
    private void milf$load(HolderLookup.Provider registries, CompoundTag tag, CallbackInfo ci) {
        milf$remembered = contents.isEmpty() ? FluidStack.parseOptional(registries, tag.getCompound(MILF$TAG)) : contents.copy();
    }
}
