package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.api.sigil.ISigilEffect;
import com.breakinblocks.neovitae.common.item.sigil.SigilItem;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.compat.animus.SigilClicks;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = {@Condition("neovitae"), @Condition("animusnv")})
@Mixin(value = SigilItem.class, remap = false)
public abstract class SigilItemMixin {
    @Shadow
    public abstract ISigilEffect getSigilEffect(ItemStack stack, Level level);

    @ModifyReturnValue(method = "useOnBlock", at = @At("RETURN"), remap = false)
    private InteractionResult milf$endBlockClick(InteractionResult result, UseOnContext context, ItemStack stack) {
        if (result != InteractionResult.PASS) return result;
        return SigilClicks.endsOnBlock(getSigilEffect(stack, context.getLevel()), context.getPlayer(), stack) ? InteractionResult.CONSUME : result;
    }

    @WrapOperation(
            method = "interactLivingEntity",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/breakinblocks/neovitae/common/item/sigil/SigilItem;use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;"
            )
    )
    private InteractionResultHolder<ItemStack> milf$endMobClick(
            SigilItem sigil,
            Level level,
            Player player,
            InteractionHand hand,
            Operation<InteractionResultHolder<ItemStack>> original,
            ItemStack stack
    ) {
        if (sigil.getBinding(stack) != null && SigilClicks.endsOnMob(getSigilEffect(stack, level), player)) return InteractionResultHolder.consume(player.getItemInHand(hand));
        return original.call(sigil, level, player, hand);
    }
}
