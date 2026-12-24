package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.LimitedInputSlot;
import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import ca.teamdman.sfml.ast.LabelAccess;
import ca.teamdman.sfml.ast.NumberRangeSet;
import ca.teamdman.sfml.ast.OutputStatement;
import com.llamalad7.mixinextras.sugar.Local;
import dev.wp.milfcore.common.compat.sophisticatedcore.SfmBulkTargets;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;

@SuppressWarnings({"rawtypes", "unchecked"})
@Restriction(require = {@Condition("sfm"), @Condition("sophisticatedcore")})
@Mixin(value = OutputStatement.class, remap = false)
public abstract class OutputStatementSophisticatedMixin {
    @Shadow
    public abstract LabelAccess labelAccess();

    @Shadow
    public abstract boolean emptySlotsOnly();

    @Inject(
            method = "tick(Lca/teamdman/sfm/common/program/ProgramContext;)V",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfml/ast/OutputStatement;gatherSlots(Lca/teamdman/sfm/common/program/ProgramContext;Ljava/util/function/Consumer;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void milf$assignBulkTargets(
            CallbackInfo ci,
            @Local(ordinal = 0) ArrayDeque<LimitedInputSlot> inputs,
            @Local(ordinal = 1) ArrayDeque<LimitedOutputSlot> outputs
    ) {
        if (!emptySlotsOnly() && labelAccess().slots() == NumberRangeSet.MAX_RANGE) SfmBulkTargets.assign(inputs, outputs);
    }
}
