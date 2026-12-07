package dev.wp.milfcore.mixin.client.findme;

import com.buuz135.findme.FindMeModClient;
import dev.architectury.event.EventResult;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("findme"))
@Mixin(value = FindMeModClient.class, remap = false)
public abstract class FindMeModClientMixin {
    @Inject(method = "lambda$init$2", at = @At("HEAD"), cancellable = true)
    private static void milf$requireHoveredStack(Minecraft mc, int keyCode, int scanCode, int action, int modifiers,
                                                 CallbackInfoReturnable<EventResult> cir) {
        boolean hovering = mc.level != null
                && !FindMeModClient.lastRenderedStack.isEmpty()
                && mc.level.getGameTime() - FindMeModClient.lastTooltipTime < 3;
        if (!hovering) {
            cir.setReturnValue(EventResult.pass());
        }
    }
}
