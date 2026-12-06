package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.blockentity.ManagerBlockEntity;
import ca.teamdman.sfml.ast.Program;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.sfm.ManagerTickScope;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("sfm"))
@Mixin(value = ManagerBlockEntity.class, remap = false)
public abstract class ManagerBlockEntityMixin {
    @WrapOperation(
            method = "serverTick",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfml/ast/Program;tick(Lca/teamdman/sfm/common/blockentity/ManagerBlockEntity;)Z"
            )
    )
    private static boolean milf$scopeProgramTick(Program program, ManagerBlockEntity manager, Operation<Boolean> original) {
        ManagerTickScope.enter();
        try {
            return original.call(program, manager);
        } finally {
            ManagerTickScope.exit();
        }
    }
}
