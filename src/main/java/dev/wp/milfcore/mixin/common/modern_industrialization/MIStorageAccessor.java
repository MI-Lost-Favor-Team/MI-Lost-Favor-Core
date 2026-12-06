package dev.wp.milfcore.mixin.common.modern_industrialization;

import aztech.modern_industrialization.inventory.MIStorage;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Restriction(require = @Condition("modern_industrialization"))
@Mixin(value = MIStorage.class, remap = false)
public interface MIStorageAccessor {
    @Accessor("stacks")
    List<?> milf$stacks();
}
