package dev.wp.milfcore.mixin.client.apotheosis;

import dev.wp.milfcore.client.ClientConfig;
import dev.shadowsoffire.apotheosis.socket.gem.storage.GemCaseScreen;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("apotheosis"))
@Mixin(value = GemCaseScreen.class, remap = false)
public abstract class GemCaseScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void milf$skipSearchAutofocus(CallbackInfo ci) {
        if (ClientConfig.APOTHIC_SEARCH_DISABLE_AUTOFOCUS.get()) {
            ((Screen) (Object) this).setFocused(null);
        }
    }
}
