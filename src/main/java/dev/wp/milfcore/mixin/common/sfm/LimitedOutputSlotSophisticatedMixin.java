package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import dev.wp.milfcore.common.compat.sfm.BulkOutputSlot;
import dev.wp.milfcore.common.compat.sophisticatedcore.BulkTarget;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = {@Condition("sfm"), @Condition("sophisticatedcore")})
@Mixin(value = LimitedOutputSlot.class, remap = false)
public abstract class LimitedOutputSlotSophisticatedMixin {
    @Inject(method = "insert(Ljava/lang/Object;Z)Ljava/lang/Object;", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$simulateSlotless(Object stack, boolean simulate, CallbackInfoReturnable<Object> cir) {
        if (!(((BulkOutputSlot) this).milf$bulk() instanceof BulkTarget target) || !(stack instanceof ItemStack itemStack) || itemStack.isEmpty()) return;
        if (simulate) cir.setReturnValue(target.simulate(itemStack));
        else target.inserted();
    }
}
