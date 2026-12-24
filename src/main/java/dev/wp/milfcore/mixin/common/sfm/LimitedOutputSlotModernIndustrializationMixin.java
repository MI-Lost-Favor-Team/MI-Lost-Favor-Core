package dev.wp.milfcore.mixin.common.sfm;

import aztech.modern_industrialization.inventory.ConfigurableItemStack;
import aztech.modern_industrialization.inventory.MIFluidStorage;
import aztech.modern_industrialization.inventory.MIItemStorage;
import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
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

    @ModifyExpressionValue(
            method = "isDone",
            remap = false,
            at = @At(value = "INVOKE", target = "Lca/teamdman/sfm/common/resourcetype/ResourceType;getSlots(Ljava/lang/Object;)I")
    )
    private int milf$skipSlotsThatRefusePipes(int slots) {
        if (!(handler instanceof MIItemStorage.ItemHandler itemHandler)) return slots;
        List<?> stacks = ((MIStorageAccessor) ((MIItemHandlerAccessor) itemHandler).milf$storage()).milf$stacks();
        return slot >= 0 && slot < stacks.size() && !((AbstractConfigurableStackAccessor) stacks.get(slot)).milf$pipesInsert() ? 0 : slots;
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

    @ModifyReturnValue(method = "insert(Ljava/lang/Object;Z)Ljava/lang/Object;", at = @At("RETURN"), remap = false)
    private Object milf$classifyAfterInsert(Object result, Object stack, boolean simulate) {
        if (!simulate) milf$classify();
        else if (handler instanceof MIFluidStorage.FluidHandler && stack instanceof FluidStack fluid && !fluid.isEmpty()
                && result instanceof FluidStack remainder && remainder.getAmount() == fluid.getAmount()) {
            FluidRefusals.remember(handler, fluid);
        }
        return result;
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
