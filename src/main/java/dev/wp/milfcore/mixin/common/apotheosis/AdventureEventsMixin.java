package dev.wp.milfcore.mixin.common.apotheosis;

import dev.shadowsoffire.apotheosis.AdventureEvents;
import dev.shadowsoffire.placebo.events.AnvilLandEvent;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("apotheosis"))
@Mixin(value = AdventureEvents.class, remap = false)
public abstract class AdventureEventsMixin {
    @Inject(method = "gemSmashing", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$disableGemSmashing(AnvilLandEvent event, CallbackInfo ci) {
        ci.cancel();
    }
}
