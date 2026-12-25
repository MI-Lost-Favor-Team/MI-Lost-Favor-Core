package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import dev.wp.milfcore.common.compat.sophisticatedstorage.TankComponents;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.block.TankItemStorageWrapper$ItemFluidHandler", remap = false)
public abstract class TankItemFluidHandlerMixin {
    @Shadow
    @Final
    private ItemStack stack;

    @Inject(method = "drain*", at = @At("RETURN"), require = 2, remap = false)
    private void milf$trimEmptied(CallbackInfoReturnable<FluidStack> cir) {
        if (!cir.getReturnValue().isEmpty()) TankComponents.trimEmptied(stack);
    }
}
