package dev.wp.milfcore.mixin.client.apothic_enchanting;

import dev.wp.milfcore.client.ClientConfig;
import dev.shadowsoffire.apothic_enchanting.library.EnchLibraryScreen;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("apothic_enchanting"))
@Mixin(value = EnchLibraryScreen.class, remap = false)
public abstract class EnchLibraryScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void milf$skipSearchAutofocus(CallbackInfo ci) {
        if (ClientConfig.APOTHIC_SEARCH_DISABLE_AUTOFOCUS.get()) {
            ((Screen) (Object) this).setFocused(null);
        }
    }
}
