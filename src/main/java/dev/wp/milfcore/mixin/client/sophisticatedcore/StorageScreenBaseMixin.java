package dev.wp.milfcore.mixin.client.sophisticatedcore;

import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.config.SidebarSide;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Restriction(require = {@Condition("sophisticatedcore"), @Condition("emi")})
@Mixin(value = StorageScreenBase.class, remap = false)
public abstract class StorageScreenBaseMixin {
    private static final int MILF$EMI_SEARCH_BAR_RESERVE = 46;
    private static final int MILF$MIN_SCREEN_HEIGHT = StorageScreenBase.HEIGHT_WITHOUT_STORAGE_SLOTS + 18;

    @ModifyVariable(method = "updateDimensionsAndSlotPositions", at = @At("HEAD"), argsOnly = true)
    private int milf$reserveEmiSearchBar(int height) {
        if (!EmiConfig.enabled || EmiConfig.searchSidebar == SidebarSide.NONE) {
            return height;
        }
        return Math.max(height - MILF$EMI_SEARCH_BAR_RESERVE, Math.min(height, MILF$MIN_SCREEN_HEIGHT));
    }
}
