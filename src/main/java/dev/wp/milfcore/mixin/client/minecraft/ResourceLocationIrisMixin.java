package dev.wp.milfcore.mixin.client.minecraft;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("iris"))
@Mixin(ResourceLocation.class)
public abstract class ResourceLocationIrisMixin {
    @ModifyReturnValue(method = "isValidPath", at = @At("RETURN"))
    private static boolean milf$blockDummy(boolean valid, String path) {
        return valid && !path.equals("DUMMY");
    }

    @ModifyReturnValue(method = "validPathChar", at = @At("RETURN"))
    private static boolean milf$allowUppercase(boolean valid, char c) {
        return valid || c >= 'A' && c <= 'Z';
    }
}
