package dev.wp.milfcore.mixin.common.reliquified_artifacts;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.wp.milfcore.common.compat.reliquified_artifacts.ImmortalityCooldown;
import it.hurts.shatterbyte.reliquified_artifacts.items.charm.CrystalHeartItem;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("reliquified_artifacts"))
@Mixin(value = CrystalHeartItem.class, remap = false)
public abstract class CrystalHeartItemMixin {
    @ModifyReturnValue(method = "constructDefaultRelicTemplate", at = @At("RETURN"), remap = false)
    private RelicTemplate milf$addImmortalityCooldown(RelicTemplate template) {
        ImmortalityCooldown.addTo(template);
        return template;
    }
}
