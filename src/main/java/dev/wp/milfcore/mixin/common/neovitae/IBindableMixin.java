package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.item.IBindable;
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
@Mixin(value = IBindable.class, remap = false)
public interface IBindableMixin {
    @ModifyExpressionValue(method = "bind", at = @At(value = "NEW", target = "com/breakinblocks/neovitae/common/datacomponent/Binding"), remap = false)
    private Binding milf$keyOfBinding(Binding original, @Local(argsOnly = true) Player player, @Local(argsOnly = true) ItemStack stack) {
        return KeyOfBinding.resolve(player, stack, original);
    }
}
