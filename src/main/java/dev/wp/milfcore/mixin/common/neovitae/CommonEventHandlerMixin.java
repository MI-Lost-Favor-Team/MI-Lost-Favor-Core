package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.event.CommonEventHandler;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.wp.milfcore.common.compat.animus.KeyOfBinding;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = {@Condition("neovitae"), @Condition("animusnv")})
@Mixin(value = CommonEventHandler.class, remap = false)
public abstract class CommonEventHandlerMixin {
    @ModifyExpressionValue(method = "onInteract", at = @At(value = "NEW", target = "com/breakinblocks/neovitae/common/datacomponent/Binding", ordinal = 0), remap = false)
    private static Binding milf$keyOfBinding(Binding original, @Local Player player, @Local ItemStack held) {
        return KeyOfBinding.resolve(player, held, original);
    }
}
