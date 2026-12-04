package dev.wp.milfcore.mixin.client.enigmaticlegacyplus;

import auviotre.enigmatic.legacy.contents.item.books.LivingOde;
import auviotre.enigmatic.legacy.handlers.TooltipHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Restriction(require = @Condition("enigmaticlegacyplus"))
@Mixin(value = LivingOde.class, remap = false)
public abstract class LivingOdeTooltipMixin {
    @WrapOperation(
            method = "appendHoverText",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lauviotre/enigmatic/legacy/handlers/TooltipHandler;line(Ljava/util/List;Ljava/lang/String;)V"
            )
    )
    private void milf$rewriteProtectionTooltip(List<Component> lines, String key, Operation<Void> original) {
        original.call(lines, switch (key) {
            case "tooltip.enigmaticlegacy.animalGuidebook1" -> "tooltip.milfcore.ode_to_living_animals";
            case "tooltip.enigmaticlegacy.odeToLiving2" -> "tooltip.milfcore.ode_to_living_revoke";
            case "tooltip.enigmaticlegacy.odeToLiving3" -> "tooltip.milfcore.ode_to_living_kind";
            case "tooltip.enigmaticlegacy.odeToLiving4" -> "tooltip.milfcore.ode_to_living_use";
            default -> key;
        });
    }

    @Inject(method = "appendHoverText", at = @At("TAIL"), remap = false)
    private void milf$appendResetHint(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag, CallbackInfo ci) {
        TooltipHandler.line(lines, "tooltip.milfcore.ode_to_living_reset");
    }
}
