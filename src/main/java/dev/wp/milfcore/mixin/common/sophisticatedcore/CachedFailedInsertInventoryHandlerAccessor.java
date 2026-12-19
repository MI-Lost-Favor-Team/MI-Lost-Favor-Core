package dev.wp.milfcore.mixin.common.sophisticatedcore;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.p3pp3rf1y.sophisticatedcore.inventory.CachedFailedInsertInventoryHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Supplier;

@Restriction(require = @Condition("sophisticatedcore"))
@Mixin(value = CachedFailedInsertInventoryHandler.class, remap = false)
public interface CachedFailedInsertInventoryHandlerAccessor {
    @Accessor("wrappedHandlerGetter")
    Supplier<?> milf$wrapped();
}
