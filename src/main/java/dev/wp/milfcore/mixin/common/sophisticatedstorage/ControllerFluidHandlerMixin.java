package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import dev.wp.milfcore.common.sfm.ControllerTankLayout;
import dev.wp.milfcore.common.sfm.ManagerTickMemo;
import dev.wp.milfcore.common.sfm.ManagerTickScope;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.p3pp3rf1y.sophisticatedstorage.block.ControllerFluidHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Supplier;

@Restriction(require = {@Condition("sophisticatedstorage"), @Condition("sfm")})
@Mixin(value = ControllerFluidHandler.class, remap = false)
public abstract class ControllerFluidHandlerMixin {
    @Shadow
    @Final
    @Mutable
    private Supplier<List<IFluidHandler>> delegates;

    @Unique
    private ControllerTankLayout milf$layout;

    @Unique
    private List<IFluidHandler> milf$layoutSource;

    @Unique
    private long milf$layoutEpoch = -1;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void milf$memoizeDelegates(Supplier<List<IFluidHandler>> delegates, CallbackInfo ci) {
        this.delegates = new ManagerTickMemo<>(delegates);
    }

    @Unique
    private ControllerTankLayout milf$layout() {
        if (!ManagerTickScope.active()) {
            return null;
        }
        List<IFluidHandler> list = delegates.get();
        long epoch = ManagerTickScope.epoch();
        if (milf$layout == null || milf$layoutSource != list || milf$layoutEpoch != epoch) {
            milf$layout = new ControllerTankLayout(list);
            milf$layoutSource = list;
            milf$layoutEpoch = epoch;
        }
        return milf$layout;
    }

    @Inject(method = "getTanks", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$getTanks(CallbackInfoReturnable<Integer> cir) {
        ControllerTankLayout layout = milf$layout();
        if (layout != null) {
            cir.setReturnValue(layout.total());
        }
    }

    @Inject(method = "getFluidInTank", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$getFluidInTank(int tank, CallbackInfoReturnable<FluidStack> cir) {
        ControllerTankLayout layout = milf$layout();
        if (layout == null) {
            return;
        }
        int index = layout.handlerIndex(tank);
        cir.setReturnValue(index < 0 ? FluidStack.EMPTY : layout.handler(index).getFluidInTank(layout.localTank(index, tank)).copy());
    }

    @Inject(method = "getTankCapacity", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$getTankCapacity(int tank, CallbackInfoReturnable<Integer> cir) {
        ControllerTankLayout layout = milf$layout();
        if (layout == null) {
            return;
        }
        int index = layout.handlerIndex(tank);
        cir.setReturnValue(index < 0 ? 0 : layout.handler(index).getTankCapacity(layout.localTank(index, tank)));
    }

    @Inject(method = "isFluidValid", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$isFluidValid(int tank, FluidStack stack, CallbackInfoReturnable<Boolean> cir) {
        ControllerTankLayout layout = milf$layout();
        if (layout == null) {
            return;
        }
        int index = layout.handlerIndex(tank);
        cir.setReturnValue(index >= 0 && layout.handler(index).isFluidValid(layout.localTank(index, tank), stack));
    }
}
