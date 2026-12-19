package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.LimitedInputSlot;
import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import ca.teamdman.sfml.ast.LabelAccess;
import ca.teamdman.sfml.ast.NumberRangeSet;
import ca.teamdman.sfml.ast.OutputStatement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.wp.milfcore.common.compat.sfm.BulkOutputView;
import dev.wp.milfcore.common.compat.sophisticatedcore.SfmBulkTargets;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayDeque;
import java.util.Iterator;

@SuppressWarnings({"rawtypes", "unchecked"})
@Restriction(require = {@Condition("sfm"), @Condition("sophisticatedcore")})
@Mixin(value = OutputStatement.class, remap = false)
public abstract class OutputStatementSophisticatedMixin {
    @Shadow
    public abstract LabelAccess labelAccess();

    @Shadow
    public abstract boolean emptySlotsOnly();

    @Unique
    private ArrayDeque milf$bulkPreparedFor;

    @Unique
    private BulkOutputView milf$bulkView;

    @WrapOperation(
            method = "tick(Lca/teamdman/sfm/common/program/ProgramContext;)V",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/ArrayDeque;iterator()Ljava/util/Iterator;",
                    ordinal = 1
            )
    )
    private Iterator<LimitedOutputSlot> milf$skipBulkSiblings(
            ArrayDeque<LimitedOutputSlot> outputs,
            Operation<Iterator<LimitedOutputSlot>> original,
            @Local(ordinal = 0) ArrayDeque<LimitedInputSlot> inputs,
            @Local(ordinal = 0) LimitedInputSlot input
    ) {
        Iterator<LimitedOutputSlot> iterator = original.call(outputs);
        if (milf$bulkPreparedFor != outputs) {
            milf$bulkPreparedFor = outputs;
            milf$bulkView = !emptySlotsOnly() && labelAccess().slots() == NumberRangeSet.MAX_RANGE
                    && SfmBulkTargets.assign(inputs, outputs) ? new BulkOutputView(outputs) : null;
        }
        if (milf$bulkView == null) {
            return iterator;
        }
        Object stack = input.peekStackInSlot();
        return milf$bulkView.iterator(stack instanceof ItemStack itemStack && !itemStack.isEmpty() ? itemStack.getItem() : null);
    }
}
