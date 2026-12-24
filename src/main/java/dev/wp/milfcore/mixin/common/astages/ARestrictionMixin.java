package dev.wp.milfcore.mixin.common.astages;

import com.alessandro.astages.api.restriction.ARestriction;
import com.alessandro.astages.api.store.Attribute;
import com.alessandro.astages.api.store.container.AttributeStore;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("astages"))
@Mixin(value = ARestriction.class, remap = false)
public abstract class ARestrictionMixin {
    @Shadow
    @Final
    private AttributeStore attributes;

    @WrapWithCondition(
            method = "get",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/alessandro/astages/api/restriction/ARestriction;checkAttribute(Lcom/alessandro/astages/api/store/Attribute;)V"
            )
    )
    private boolean milf$skipAllowedAttributesRebuild(ARestriction restriction, Attribute<?> attribute) {
        return !this.attributes.containsKey(attribute);
    }
}
