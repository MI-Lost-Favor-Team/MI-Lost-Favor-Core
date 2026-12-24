package dev.wp.milfcore.common.compat.animus;

import com.breakinblocks.animusnv.items.sigils.effects.BuilderSigilEffect;
import com.breakinblocks.animusnv.items.sigils.effects.ChainsSigilEffect;
import com.breakinblocks.animusnv.items.sigils.effects.ConsumptionSigilEffect;
import com.breakinblocks.animusnv.items.sigils.effects.EquivalencySigilEffect;
import com.breakinblocks.animusnv.items.sigils.effects.TemporalDominanceSigilEffect;
import com.breakinblocks.animusnv.items.sigils.effects.TranspositionSigilEffect;
import com.breakinblocks.neovitae.api.sigil.ISigilEffect;
import com.breakinblocks.neovitae.api.sigil.effects.NecromancySigilEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public final class SigilClicks {
    private SigilClicks() {
    }

    public static boolean endsOnBlock(ISigilEffect effect, Player player, ItemStack sigil) {
        return effect instanceof EquivalencySigilEffect
                || effect instanceof TemporalDominanceSigilEffect
                || effect instanceof TranspositionSigilEffect
                || effect instanceof ConsumptionSigilEffect
                || effect instanceof BuilderSigilEffect && player != null && holdsBuildingBlock(player, sigil);
    }

    public static boolean endsOnMob(ISigilEffect effect, Player player) {
        return effect instanceof EquivalencySigilEffect
                || effect instanceof TranspositionSigilEffect
                || effect instanceof ConsumptionSigilEffect
                || effect instanceof ChainsSigilEffect
                || effect instanceof NecromancySigilEffect && player.isShiftKeyDown();
    }

    private static boolean holdsBuildingBlock(Player player, ItemStack sigil) {
        ItemStack other = player.getMainHandItem() == sigil ? player.getOffhandItem() : player.getMainHandItem();
        return other.getItem() instanceof BlockItem;
    }
}
