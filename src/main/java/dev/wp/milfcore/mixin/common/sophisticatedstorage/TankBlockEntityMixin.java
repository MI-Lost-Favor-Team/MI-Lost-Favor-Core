package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeHandler;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.TankStorageWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = TankBlockEntity.class, remap = false)
public abstract class TankBlockEntityMixin {
    @Shadow
    protected abstract TankStorageWrapper getLocalWrapper();

    @ModifyExpressionValue(
            method = "removeSegment",
            at = @At(value = "FIELD", target = "Lnet/p3pp3rf1y/sophisticatedstorage/block/TankBlockEntity;height:I"),
            remap = false
    )
    private int milf$emptyGroupSplits(int height) {
        return height > 1 && milf$isEmpty() ? 1 : height;
    }

    @Unique
    private boolean milf$isEmpty() {
        TankStorageWrapper wrapper = getLocalWrapper();
        if (!wrapper.getTankFluidHandler().getFluidInTank(0).isEmpty() || wrapper.hasContainerItems()) {
            return false;
        }
        UpgradeHandler upgrades = wrapper.getUpgradeHandler();
        for (int slot = 0; slot < upgrades.getSlots(); slot++) {
            if (!upgrades.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
