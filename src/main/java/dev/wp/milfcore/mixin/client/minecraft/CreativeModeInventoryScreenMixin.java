package dev.wp.milfcore.mixin.client.minecraft;

import dev.wp.milfcore.client.feature.creative.DeferredSearchTrees;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("betterstats"))
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void milf$buildSearchTabTrees(CallbackInfo ci) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) ((DeferredSearchTrees) connection.searchTrees()).milf$flushSearchTab();
    }
}
