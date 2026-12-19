package dev.wp.milfcore.mixin.common.enigmaticlegacyplus;

import auviotre.enigmatic.legacy.contents.item.rings.CursedRing;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wp.milfcore.common.compat.enigmaticgraves.EnigmaticGraves;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;

@Restriction(require = {@Condition("enigmaticlegacyplus"), @Condition("yigd")})
@Mixin(value = CursedRing.Events.class, remap = false)
public abstract class CursedRingEventsMixin {
    @WrapMethod(method = "onConfirmedDeath", remap = false)
    private static void milf$graveAfterConfirmedDeath(LivingDeathEvent event, Operation<Void> original) {
        try {
            original.call(event);
        } finally {
            EnigmaticGraves.afterConfirmedDeath(event);
        }
    }
}
