package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.IOutputResourceTracker;
import ca.teamdman.sfml.ast.OutputStatement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.sfm.StackMatchMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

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
        if (cached >= 0) {
            return cached == 1;
        }
        boolean value = original.call(tracker, stack);
        StackMatchMemo.sharedStore(tracker, stack, value);
        return value;
    }
}
