package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.wp.milfcore.common.compat.sophisticatedstorage.RememberedFluid;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedstorage.block.ContentsFilteredFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = ContentsFilteredFluidHandler.class, remap = false)
public abstract class ContentsFilteredFluidHandlerMixin {
    @ModifyReturnValue(method = "matchesContents", at = @At("RETURN"), remap = false)
    private boolean milf$matchRemembered(boolean original, FluidStack resource) {
        if (original || resource.isEmpty()) {
            return original;
        }
        ContentsFilteredFluidHandler self = (ContentsFilteredFluidHandler) (Object) this;
        if (self.fluidHandler() instanceof RememberedFluid remembered) {
            FluidStack fluid = remembered.milf$remembered();
            return !fluid.isEmpty() && FluidStack.isSameFluidSameComponents(fluid, resource);
        }
        return false;
    }
}
