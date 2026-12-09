package dev.wp.milfcore.mixin.common.sophisticatedcore;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("sophisticatedcore"))
@Mixin(value = InventoryHandler.class, remap = false)
public abstract class InventoryHandlerMixin {
    @ModifyExpressionValue(
            method = "extractItemInternal",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I", remap = false)
    )
    private int milf$extractWholeAmount(int original, @Local(argsOnly = true, ordinal = 1) int amount) {
        return amount;
    }
}
