package dev.wp.milfcore.mixin.common.astages;

import com.alessandro.astages.api.constant.AStageType;
import com.alessandro.astages.api.holder.AHolder;
import com.alessandro.astages.api.holder.AStageHolder;
import com.alessandro.astages.api.loot.ALootPayload;
import com.alessandro.astages.api.manager.AManager;
import com.alessandro.astages.api.util.AStagesUtils;
import com.alessandro.astages.engine.server.manager.ALootManager;
import com.alessandro.astages.engine.server.restriction.ALootRestriction;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("astages"))
@Mixin(value = ALootManager.class, remap = false)
public abstract class ALootManagerMixin {
    @Inject(
            method = "getRestriction(Lcom/alessandro/astages/api/holder/AHolder;Lnet/minecraft/world/item/ItemStack;Lcom/alessandro/astages/api/loot/ALootPayload;)Lcom/alessandro/astages/engine/server/restriction/ALootRestriction;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void milf$checkRestrictionFirst(AHolder holder, ItemStack stack, ALootPayload payload, CallbackInfoReturnable<ALootRestriction> cir) {
        @SuppressWarnings("unchecked")
        AManager<ALootRestriction, Void, ItemStack> manager = (AManager<ALootRestriction, Void, ItemStack>) (Object) this;
        AStageHolder stages = holder.getStages();
        if (holder.isServerActive() && !milf$find(manager, stages, AStageType.SERVER, stack, payload)) {
            cir.setReturnValue(null);
            return;
        }
        if (!holder.isPlayerActive()) {
            cir.setReturnValue(null);
            return;
        }
        for (ALootRestriction restriction : manager.getRegistry()) {
            if (restriction.isRestricted(stack, payload) && !AStagesUtils.hasStage(stages, AStageType.PLAYER, restriction.getStage())) {
                cir.setReturnValue(restriction);
                return;
            }
        }
        cir.setReturnValue(null);
    }

    private static boolean milf$find(AManager<ALootRestriction, Void, ItemStack> manager, AStageHolder stages, AStageType type, ItemStack stack, ALootPayload payload) {
        for (ALootRestriction restriction : manager.getRegistry()) {
            if (restriction.isRestricted(stack, payload) && !AStagesUtils.hasStage(stages, type, restriction.getStage())) return true;
        }
        return false;
    }
}
