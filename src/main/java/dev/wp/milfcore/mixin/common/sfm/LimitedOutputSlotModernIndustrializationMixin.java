package dev.wp.milfcore.mixin.common.sfm;

import aztech.modern_industrialization.inventory.ConfigurableItemStack;
import aztech.modern_industrialization.inventory.MIFluidStorage;
import aztech.modern_industrialization.inventory.MIItemStorage;
import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import dev.wp.milfcore.common.compat.sfm.FluidRefusals;
import dev.wp.milfcore.common.compat.sfm.OutputSlotFilter;
import dev.wp.milfcore.mixin.common.modern_industrialization.AbstractConfigurableStackAccessor;
import dev.wp.milfcore.mixin.common.modern_industrialization.MIItemHandlerAccessor;
import dev.wp.milfcore.mixin.common.modern_industrialization.MIStorageAccessor;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Restriction(require = {@Condition("sfm"), @Condition("modern_industrialization")})
@Mixin(value = LimitedOutputSlot.class, remap = false)
public abstract class LimitedOutputSlotModernIndustrializationMixin {
    @Shadow
    public Object handler;

    @Shadow
    public int slot;

    @Inject(method = "isDone", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$skipSlotsThatRefusePipes(CallbackInfoReturnable<Boolean> cir) {
        if (!(handler instanceof MIItemStorage.ItemHandler itemHandler)) return;
        List<?> stacks = ((MIStorageAccessor) ((MIItemHandlerAccessor) itemHandler).milf$storage()).milf$stacks();
        if (slot >= 0 && slot < stacks.size() && !((AbstractConfigurableStackAccessor) stacks.get(slot)).milf$pipesInsert()) cir.setReturnValue(true);
    }

    @Inject(
            method = "init(Ljava/lang/Object;Lca/teamdman/sfml/ast/Label;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;ILca/teamdman/sfm/common/program/IOutputResourceTracker;Ljava/lang/Object;Lca/teamdman/sfm/common/resourcetype/ResourceType;)V",
            at = @At("RETURN"),
            remap = false
    )
    private void milf$classifyOnInit(CallbackInfo ci) {
        milf$classify();
    }

    @Inject(method = "insert(Ljava/lang/Object;Z)Ljava/lang/Object;", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$repeatRefusal(Object stack, boolean simulate, CallbackInfoReturnable<Object> cir) {
        if (!(handler instanceof MIFluidStorage.FluidHandler)) return;
        if (!simulate) FluidRefusals.forget(handler);
        else if (stack instanceof FluidStack fluid && FluidRefusals.refused(handler, fluid)) cir.setReturnValue(fluid);
    }

    @Inject(method = "insert(Ljava/lang/Object;Z)Ljava/lang/Object;", at = @At("RETURN"), remap = false)
    private void milf$classifyAfterInsert(Object stack, boolean simulate, CallbackInfoReturnable<Object> cir) {
        if (!simulate) milf$classify();
        else if (handler instanceof MIFluidStorage.FluidHandler && stack instanceof FluidStack fluid && !fluid.isEmpty()
                && cir.getReturnValue() instanceof FluidStack remainder && remainder.getAmount() == fluid.getAmount()) {
            FluidRefusals.remember(handler, fluid);
        }
    }

    @Unique
    private void milf$classify() {
        OutputSlotFilter filter = (OutputSlotFilter) (Object) this;
        if (!(handler instanceof MIItemStorage.ItemHandler itemHandler)) {
            filter.milf$setOnly(null);
            return;
        }
        List<?> stacks = ((MIStorageAccessor) ((MIItemHandlerAccessor) itemHandler).milf$storage()).milf$stacks();
        if (slot < 0 || slot >= stacks.size() || !(stacks.get(slot) instanceof ConfigurableItemStack configurable)) {
            filter.milf$setOnly(null);
            return;
        }
        filter.milf$setOnly(configurable.getAmount() > 0 ? configurable.getVariant().getItem() : configurable.getLockedInstance());
    }
}
