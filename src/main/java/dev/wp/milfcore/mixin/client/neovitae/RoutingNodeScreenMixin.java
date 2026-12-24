package dev.wp.milfcore.mixin.client.neovitae;

import com.breakinblocks.neovitae.client.screen.RoutingNodeScreen;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("neovitae"))
@Mixin(value = RoutingNodeScreen.class, remap = false)
public abstract class RoutingNodeScreenMixin {
    @Shadow
    private Button modeButton;

    @Inject(method = "updateWidgets", at = @At("TAIL"), remap = false)
    private void milf$allowModeChangeOnDisabledFace(CallbackInfo ci) {
        modeButton.active = modeButton.visible;
    }
}
