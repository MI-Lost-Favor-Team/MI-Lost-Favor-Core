package dev.wp.milfcore.mixin.common.modern_industrialization;

import aztech.modern_industrialization.inventory.AbstractConfigurableStack;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("modern_industrialization"))
@Mixin(value = AbstractConfigurableStack.class, remap = false)
public interface AbstractConfigurableStackAccessor {
    @Accessor("pipesInsert")
    boolean milf$pipesInsert();
}
