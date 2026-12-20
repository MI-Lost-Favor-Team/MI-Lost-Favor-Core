package dev.wp.milfcore.mixin.common.smallships;

import com.talhanation.smallships.world.dockyard.DockyardRecipe;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("smallships"))
@Mixin(DockyardRecipe.class)
public abstract class DockyardRecipeMixin {
    @Inject(method = "isWoodSelectable", at = @At("HEAD"), cancellable = true)
    private static void milf$hideUntexturedWoods(Boat.Type type, Player player, CallbackInfoReturnable<Boolean> cir) {
        String name = type.getName();
        if (name.startsWith("malum:") || name.equals("wormwood")) {
            cir.setReturnValue(false);
        }
    }
}
