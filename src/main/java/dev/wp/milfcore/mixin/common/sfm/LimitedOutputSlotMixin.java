package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.IOutputResourceTracker;
import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import ca.teamdman.sfm.common.resourcetype.ResourceType;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.compat.sfm.BulkOutputSlot;
import dev.wp.milfcore.common.compat.sfm.OutputSlotFilter;
import dev.wp.milfcore.common.compat.sfm.StackMatchMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("sfm"))
@Mixin(value = LimitedOutputSlot.class, remap = false)
public abstract class LimitedOutputSlotMixin implements OutputSlotFilter, BulkOutputSlot {
    @Unique
    private Object milf$bulk;

    @Unique
    private int milf$slots = -1;

    @Unique
    private Object milf$only;

    @Unique
    private Object milf$maxStackKey;

    @Unique
    private long milf$maxStack;

    @Unique
    private Object milf$limitKey;

    @Unique
    private long milf$limit;

    @Shadow
    private Object stackInSlotCache;

    @Unique
    private final StackMatchMemo milf$matchMemo = new StackMatchMemo();

    @Inject(
            method = "init(Ljava/lang/Object;Lca/teamdman/sfml/ast/Label;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;ILca/teamdman/sfm/common/program/IOutputResourceTracker;Ljava/lang/Object;Lca/teamdman/sfm/common/resourcetype/ResourceType;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void milf$resetCaches(CallbackInfo ci) {
        milf$slots = -1;
        milf$only = null;
        milf$bulk = null;
        milf$maxStackKey = null;
        milf$limitKey = null;
        milf$matchMemo.reset();
    }

    @Override
    public Object milf$bulk() {
        return milf$bulk;
    }

    @Override
    public void milf$setBulk(Object target) {
        milf$bulk = target;
    }

    @Override
    public Object milf$only() {
        return milf$only;
    }

    @Override
    public void milf$setOnly(Object item) {
        milf$only = item;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
            method = "isDone",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfm/common/resourcetype/ResourceType;getSlots(Ljava/lang/Object;)I"
            )
    )
    private int milf$cacheSlots(ResourceType type, Object handler, Operation<Integer> original) {
        if (milf$slots < 0) milf$slots = original.call(type, handler);
        return milf$slots;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
            method = "isDone",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfm/common/resourcetype/ResourceType;getMaxStackSize(Ljava/lang/Object;)J"
            )
    )
    private long milf$cacheMaxStack(ResourceType type, Object stack, Operation<Long> original) {
        if (milf$maxStackKey != stack) {
            milf$maxStack = original.call(type, stack);
            milf$maxStackKey = stack;
        }
        return milf$maxStack;
    }

    @WrapOperation(
            method = "isDone",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfm/common/program/IOutputResourceTracker;matchesStack(Ljava/lang/Object;)Z"
            )
    )
    private boolean milf$cacheMatch(IOutputResourceTracker tracker, Object stack, Operation<Boolean> original) {
        int cached = milf$matchMemo.lookup(stack);
        if (cached >= 0) return cached == 1;
        boolean value = original.call(tracker, stack);
        milf$matchMemo.store(stack, value);
        return value;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
            method = "isDone",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfm/common/resourcetype/ResourceType;getMaxStackSizeForSlot(Ljava/lang/Object;I)J"
            )
    )
    private long milf$cacheSlotLimit(ResourceType type, Object handler, int slot, Operation<Long> original) {
        Object key = stackInSlotCache;
        if (key == null || milf$limitKey != key) {
            milf$limit = original.call(type, handler, slot);
            milf$limitKey = key;
        }
        return milf$limit;
    }
}
