package dev.wp.milfcore.mixin.common.eidolon_repraised;

import alexthw.eidolon_repraised.common.spell.DarkTouchSpell;
import alexthw.eidolon_repraised.common.spell.LightTouchSpell;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.wp.milfcore.common.items.knife.KnifeRebirth;
import dev.wp.milfcore.common.items.knife.RitualKnifeItem;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("eidolon_repraised"))
@Mixin(value = {DarkTouchSpell.class, LightTouchSpell.class}, remap = false)
public abstract class TouchSpellMixin {

    @ModifyReturnValue(method = "touchResult", at = @At("RETURN"))
    private ItemStack milf$rebirthKnife(ItemStack result, ItemStack touched, Player player) {
        ItemStack reborn = KnifeRebirth.reborn(touched, result);
        if (reborn.getItem() instanceof RitualKnifeItem && reborn != touched) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1F, 0.7F);
        }
        return reborn;
    }
}
