package dev.wp.milfcore.mixin.common.eidolon_repraised;

import alexthw.eidolon_repraised.common.item.AthameItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.items.knife.RitualKnifeItem;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("eidolon_repraised"))
@Mixin(AthameItem.class)
public abstract class AthameItemMixin {

    @WrapOperation(method = "useOn", at = @At(value = "CONSTANT", args = "classValue=alexthw/eidolon_repraised/common/item/AthameItem"))
    private boolean milf$applyKnifeLooting(Object item, Operation<Boolean> original) {
        return original.call(item) || item instanceof RitualKnifeItem;
    }
}
