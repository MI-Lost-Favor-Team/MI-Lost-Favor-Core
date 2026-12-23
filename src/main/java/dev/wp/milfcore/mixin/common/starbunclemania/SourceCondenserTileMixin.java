package dev.wp.milfcore.mixin.common.starbunclemania;

import com.hollingsworth.arsnouveau.common.block.tile.ModdedTile;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

@Restriction(require = {@Condition("starbunclemania"), @Condition("ars_nouveau")})
@Mixin(targets = "alexthw.starbunclemania.common.block.fluids.SourceCondenserTile", remap = false)
public abstract class SourceCondenserTileMixin {
    @Unique
    private int milf$syncedAmount = -1;

    @Redirect(
            method = "tick",
            remap = false,
            at = @At(value = "INVOKE", target = "Lalexthw/starbunclemania/common/block/fluids/SourceCondenserTile;updateBlock()Z", remap = false)
    )
    private boolean milf$updateOnChange(@Coerce ModdedTile tile) {
        if (!(tile.getLevel() instanceof ServerLevel level)) return false;
        IFluidHandler tank = level.getCapability(Capabilities.FluidHandler.BLOCK, tile.getBlockPos(), null);
        int amount = tank == null ? (int) (level.getGameTime() / 20) : tank.getFluidInTank(0).getAmount();
        if (amount == milf$syncedAmount) return false;
        milf$syncedAmount = amount;
        return tile.updateBlock();
    }
}
