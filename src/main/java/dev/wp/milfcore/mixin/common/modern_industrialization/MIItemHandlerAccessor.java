package dev.wp.milfcore.mixin.common.modern_industrialization;

import aztech.modern_industrialization.inventory.MIItemStorage;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("modern_industrialization"))
@Mixin(value = MIItemStorage.ItemHandler.class, remap = false)
public interface MIItemHandlerAccessor {
    @Accessor("this$0")
    MIItemStorage milf$storage();
}
