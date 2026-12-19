package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import dev.wp.milfcore.common.compat.sfm.BulkOutputSlot;
import dev.wp.milfcore.common.compat.sophisticatedcore.BulkTarget;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = {@Condition("sfm"), @Condition("sophisticatedcore")})
@Mixin(value = LimitedOutputSlot.class, remap = false)
public abstract class LimitedOutputSlotSophisticatedMixin implements BulkOutputSlot {
    @Unique
    private BulkTarget milf$bulk;

    @Inject(
            method = "init(Ljava/lang/Object;Lca/teamdman/sfml/ast/Label;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;ILca/teamdman/sfm/common/program/IOutputResourceTracker;Ljava/lang/Object;Lca/teamdman/sfm/common/resourcetype/ResourceType;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void milf$resetBulk(CallbackInfo ci) {
        milf$bulk = null;
    }

    @Override
    public Object milf$bulk() {
        return milf$bulk;
    }

    @Override
    public void milf$setBulk(Object target) {
        milf$bulk = (BulkTarget) target;
    }

    @Inject(method = "insert(Ljava/lang/Object;Z)Ljava/lang/Object;", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$simulateSlotless(Object stack, boolean simulate, CallbackInfoReturnable<Object> cir) {
        if (milf$bulk == null || !(stack instanceof ItemStack itemStack) || itemStack.isEmpty()) {
            return;
        }
        if (simulate) {
            cir.setReturnValue(milf$bulk.simulate(itemStack));
        } else {
            milf$bulk.inserted();
        }
    }
}
