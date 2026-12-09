package dev.wp.milfcore.mixin.common.astages;

import com.alessandro.astages.api.restriction.ARestriction;
import com.alessandro.astages.api.store.Attribute;
import com.alessandro.astages.api.store.container.AttributeStore;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("astages"))
@Mixin(value = ARestriction.class, remap = false)
public abstract class ARestrictionMixin {
    @Shadow
    @Final
    private AttributeStore attributes;

    @Inject(method = "get", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$skipAllowedAttributesRebuild(Attribute<?> attribute, CallbackInfoReturnable<Object> cir) {
        if (this.attributes.containsKey(attribute)) {
            cir.setReturnValue(this.attributes.get(attribute));
        }
    }
}
