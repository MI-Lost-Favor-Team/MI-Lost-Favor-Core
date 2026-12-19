package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.IInputResourceTracker;
import ca.teamdman.sfm.common.program.LimitedInputSlot;
import dev.wp.milfcore.common.compat.sfm.StackMatchMemo;
import ca.teamdman.sfm.common.resourcetype.ResourceType;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("sfm"))
@Mixin(value = LimitedInputSlot.class, remap = false)
public abstract class LimitedInputSlotMixin {
    @Unique
    private int milf$slots = -1;

    @Unique
    private final StackMatchMemo milf$matchMemo = new StackMatchMemo();

    @Inject(
            method = "init(Ljava/lang/Object;Lca/teamdman/sfml/ast/Label;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;ILca/teamdman/sfm/common/program/IInputResourceTracker;Ljava/lang/Object;Lca/teamdman/sfm/common/resourcetype/ResourceType;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void milf$resetCaches(CallbackInfo ci) {
        milf$slots = -1;
        milf$matchMemo.reset();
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
        if (milf$slots < 0) {
            milf$slots = original.call(type, handler);
        }
        return milf$slots;
    }

    @WrapOperation(
            method = "isDone",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfm/common/program/IInputResourceTracker;matchesStack(Ljava/lang/Object;)Z"
            )
    )
    private boolean milf$cacheMatch(IInputResourceTracker tracker, Object stack, Operation<Boolean> original) {
        int cached = milf$matchMemo.lookup(stack);
        if (cached >= 0) {
            return cached == 1;
        }
        boolean value = original.call(tracker, stack);
        milf$matchMemo.store(stack, value);
        return value;
    }
}
