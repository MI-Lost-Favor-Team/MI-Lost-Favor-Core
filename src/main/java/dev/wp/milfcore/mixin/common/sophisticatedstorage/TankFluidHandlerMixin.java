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

    @Shadow
    @Final
    private Runnable persist;

    @Unique
    private FluidStack milf$remembered = FluidStack.EMPTY;

    @Unique
    private boolean milf$rememberUnlocked;

    @Override
    public FluidStack milf$remembered() {
        return milf$remembered;
    }

    @Override
    public void milf$remember(FluidStack fluid) {
        if (!contents.isEmpty() || FluidStack.matches(milf$remembered, fluid)) return;
        milf$remembered = fluid.copy();
        persist.run();
    }

    @Override
    public void milf$rememberUnlocked() {
        milf$rememberUnlocked = true;
    }

    @Inject(method = "onContentsChanged", at = @At("HEAD"), remap = false)
    private void milf$trackContents(CallbackInfo ci) {
        if (!contents.isEmpty()) {
            if (!FluidStack.isSameFluidSameComponents(milf$remembered, contents)) milf$remembered = contents.copy();
        } else if (!milf$rememberUnlocked && !lockedHandler.isLocked().getAsBoolean()) milf$remembered = FluidStack.EMPTY;
    }

    @Inject(method = "save", at = @At("RETURN"), remap = false)
    private void milf$save(HolderLookup.Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
        if (contents.isEmpty() && !milf$remembered.isEmpty()) cir.getReturnValue().put(TAG, milf$remembered.save(registries));
    }

    @Inject(method = "load", at = @At("RETURN"), remap = false)
    private void milf$load(HolderLookup.Provider registries, CompoundTag tag, CallbackInfo ci) {
        milf$remembered = contents.isEmpty() ? FluidStack.parseOptional(registries, tag.getCompound(TAG)) : contents.copy();
    }
}
