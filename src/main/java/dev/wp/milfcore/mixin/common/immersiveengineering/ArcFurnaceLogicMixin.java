package dev.wp.milfcore.mixin.common.immersiveengineering;

import blusunrize.immersiveengineering.api.multiblocks.blocks.component.IMultiblockComponent.CapabilityRegistrar;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.arcfurnace.ArcFurnaceLogic;
import dev.wp.milfcore.common.compat.immersiveengineering.ArcFurnaceElectrodeHandler;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("immersiveengineering"))
@Mixin(value = ArcFurnaceLogic.class, remap = false)
public abstract class ArcFurnaceLogicMixin {
    @Inject(method = "registerCapabilities", at = @At("RETURN"))
    private void milf$exposeElectrodes(CapabilityRegistrar<ArcFurnaceLogic.State> register, CallbackInfo ci) {
        register.registerAtBlockPos(Capabilities.ItemHandler.BLOCK, new BlockPos(2, 4, 2),
                state -> new ArcFurnaceElectrodeHandler(state.inventory));
    }
}
