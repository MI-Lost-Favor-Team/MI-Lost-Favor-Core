package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.IOutputResourceTracker;
import ca.teamdman.sfm.common.program.LimitedInputSlot;
import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import ca.teamdman.sfm.common.program.ProgramContext;
import ca.teamdman.sfm.common.resourcetype.ResourceType;
import ca.teamdman.sfml.ast.OutputStatement;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.wp.milfcore.common.compat.sfm.FluidRefusals;
import dev.wp.milfcore.common.compat.sfm.StackMatchMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("sfm"))
@Mixin(value = OutputStatement.class, remap = false)
public abstract class OutputStatementMixin {
    @WrapOperation(
            method = "moveTo",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfm/common/program/IOutputResourceTracker;matchesStack(Ljava/lang/Object;)Z"
            )
    )
    private static boolean milf$cacheDestinationMatch(IOutputResourceTracker tracker, Object stack, Operation<Boolean> original) {
        int cached = StackMatchMemo.sharedLookup(tracker, stack);
        if (cached >= 0) return cached == 1;
        boolean value = original.call(tracker, stack);
        StackMatchMemo.sharedStore(tracker, stack, value);
        return value;
    }

    @Inject(method = "tick(Lca/teamdman/sfm/common/program/ProgramContext;)V", at = @At("HEAD"), remap = false)
    private void milf$forgetRefusals(CallbackInfo ci) {
        FluidRefusals.clear();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapWithCondition(
            method = "gatherSlotsForCap",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfm/common/program/IOutputResourceTracker;updateRetentionObservation(Lca/teamdman/sfm/common/resourcetype/ResourceType;Ljava/lang/Object;)V"
            )
    )
    private boolean milf$observeOnlyFiniteRetention(IOutputResourceTracker tracker, ResourceType type, Object stack) {
        return tracker.getResourceLimit().limit().retention().number().value() != Long.MAX_VALUE;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
            method = "moveTo",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfm/common/program/LimitedOutputSlot;insert(Ljava/lang/Object;Z)Ljava/lang/Object;",
                    ordinal = 0
            )
    )
    private static Object milf$simulateWhatWillMove(
            LimitedOutputSlot slot,
            Object stack,
            boolean simulate,
            Operation<Object> original,
            ProgramContext context,
            LimitedInputSlot source,
            @Local(ordinal = 0) long amountAvailableToMove
    ) {
        if (!simulate || !(stack instanceof ItemStack sourceStack) || sourceStack.getCount() <= 1) return original.call(slot, stack, simulate);
        int count = sourceStack.getCount();
        long limit = Math.min(count, amountAvailableToMove);
        limit = Math.min(limit, source.tracker.getMaxTransferable(source.type, stack));
        limit = Math.min(limit, slot.tracker.getMaxTransferable(slot.type, stack));
        int chunk = (int) limit;
        if (chunk <= 0) return original.call(slot, stack, true);
        ItemStack remainder = (ItemStack) original.call(slot, chunk == count ? sourceStack : sourceStack.copyWithCount(chunk), true);
        if (remainder.getCount() >= chunk) {
            int single = Math.min(chunk, sourceStack.getMaxStackSize());
            if (single < chunk) {
                chunk = single;
                remainder = (ItemStack) original.call(slot, sourceStack.copyWithCount(chunk), true);
            }
        }
        return chunk == count ? remainder : sourceStack.copyWithCount(remainder.getCount() + count - chunk);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
            method = "moveTo",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfm/common/resourcetype/ResourceType;getMaxStackSize(Ljava/lang/Object;)J"
            )
    )
    private static long milf$noStackCapOnItems(ResourceType type, Object stack, Operation<Long> original) {
        return stack instanceof ItemStack ? Long.MAX_VALUE : original.call(type, stack);
    }
}
