package dev.wp.milfcore.mixin.common.yigd;

import com.b1n_ry.yigd.events.ServerEventHandler;
import dev.wp.milfcore.common.compat.enigmaticgraves.EnigmaticGraves;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = {@Condition("yigd"), @Condition("enigmaticlegacyplus")})
@Mixin(value = ServerEventHandler.class, remap = false)
public abstract class ServerEventHandlerMixin {
    @Inject(method = "onLivingDeath", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$deferToEnigmaticDeath(LivingDeathEvent event, CallbackInfo ci) {
        if (!EnigmaticGraves.isDispatching()) {
            ci.cancel();
        }
    }
}
