package dev.wp.milfcore.mixin.common.reliquified_artifacts;

import com.llamalad7.mixinextras.sugar.Local;
import dev.wp.milfcore.common.compat.reliquified_artifacts.ImmortalityCooldown;
import it.hurts.shatterbyte.reliquified_artifacts.items.charm.CrystalHeartItem;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("reliquified_artifacts"))
@Mixin(value = CrystalHeartItem.CommonEvents.class, remap = false)
public abstract class CrystalHeartItemCommonEventsMixin {
    @Inject(method = "onLivingIncomingDamage", at = @At(value = "INVOKE", target = "Lit/hurts/sskirillss/relics/utils/RelicStacks$Entry;addMetric(Ljava/lang/String;D)V"), remap = false)
    private static void milf$startImmortalityCooldown(LivingIncomingDamageEvent event, CallbackInfo ci, @Local RelicStacks.Entry source) {
        ImmortalityCooldown.start(source);
    }
}
