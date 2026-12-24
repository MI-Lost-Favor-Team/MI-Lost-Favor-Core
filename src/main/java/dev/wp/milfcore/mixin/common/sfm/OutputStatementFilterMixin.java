package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.LimitedInputSlot;
import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.wp.milfcore.common.compat.sfm.BulkOutputSlot;
import dev.wp.milfcore.common.compat.sfm.OutputSlotFilter;
import dev.wp.milfcore.common.compat.sfm.OutputView;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Set;

@SuppressWarnings({"rawtypes", "unchecked"})
@Restriction(require = @Condition("sfm"))
@Mixin(value = ca.teamdman.sfml.ast.OutputStatement.class, remap = false)
public abstract class OutputStatementFilterMixin {
    @Unique
    private ArrayDeque milf$preparedFor;

    @Unique
    private OutputView milf$view;

    @WrapOperation(
            method = "tick(Lca/teamdman/sfm/common/program/ProgramContext;)V",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/ArrayDeque;iterator()Ljava/util/Iterator;",
                    ordinal = 1
            )
    )
    private Iterator<LimitedOutputSlot> milf$filterOutputs(
            ArrayDeque<LimitedOutputSlot> outputs,
            Operation<Iterator<LimitedOutputSlot>> original,
            @Local(ordinal = 0) ArrayDeque<LimitedInputSlot> inputs,
            @Local(ordinal = 0) LimitedInputSlot input
    ) {
        if (milf$preparedFor != outputs) milf$prepare(inputs, outputs);
        if (milf$view == null) return original.call(outputs);
        Object stack = input.peekStackInSlot();
        return milf$view.iterator(stack instanceof ItemStack itemStack && !itemStack.isEmpty() ? itemStack.getItem() : null);
    }

    @Unique
    private void milf$prepare(ArrayDeque<LimitedInputSlot> inputs, ArrayDeque<LimitedOutputSlot> outputs) {
        milf$preparedFor = outputs;
        milf$view = null;
        boolean anyFiltered = false;
        boolean anyBulk = false;
        for (LimitedOutputSlot slot : outputs) {
            anyFiltered |= ((OutputSlotFilter) slot).milf$only() != null;
            anyBulk |= ((BulkOutputSlot) slot).milf$bulk() != null;
        }
        if (anyFiltered) {
            Set<Object> inputHandlers = Collections.newSetFromMap(new IdentityHashMap<>());
            for (LimitedInputSlot slot : inputs) inputHandlers.add(slot.handler);
            anyFiltered = false;
            for (LimitedOutputSlot slot : outputs) {
                OutputSlotFilter filter = (OutputSlotFilter) slot;
                if (filter.milf$only() != null && inputHandlers.contains(slot.handler)) filter.milf$setOnly(null);
                anyFiltered |= filter.milf$only() != null;
            }
        }
        if (anyFiltered || anyBulk) milf$view = new OutputView(outputs);
    }
}
