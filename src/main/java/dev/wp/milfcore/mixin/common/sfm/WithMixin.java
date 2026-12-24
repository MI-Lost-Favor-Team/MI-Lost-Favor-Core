package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.resourcetype.ResourceType;
import ca.teamdman.sfml.ast.With;
import ca.teamdman.sfml.ast.WithClause;
import dev.wp.milfcore.common.compat.sfm.WithMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings({"rawtypes", "unchecked"})
@Restriction(require = @Condition("sfm"))
@Mixin(value = With.class, remap = false)
public abstract class WithMixin {
    @Unique
    private final WithMemo milf$memo = new WithMemo();

    @Redirect(
            method = "matchesStack",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lca/teamdman/sfml/ast/WithClause;matchesStack(Lca/teamdman/sfm/common/resourcetype/ResourceType;Ljava/lang/Object;)Z"
            )
    )
    private boolean milf$memoizeByResource(WithClause condition, ResourceType type, Object stack) {
        return milf$memo.matches(condition, type, stack);
    }
}
