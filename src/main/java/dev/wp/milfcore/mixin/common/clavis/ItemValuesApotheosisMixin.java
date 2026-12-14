package dev.wp.milfcore.mixin.common.clavis;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.socket.gem.GemItem;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import it.hurts.shatterbyte.clavis.common.data.ItemValues;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = {@Condition("clavis"), @Condition("apotheosis")})
@Mixin(value = ItemValues.class, remap = false)
public abstract class ItemValuesApotheosisMixin {
    @ModifyReturnValue(method = "getValue", at = @At("RETURN"))
    private static double milf$apotheosisQuality(double value, ItemStack stack) {
        if (stack.getItem() instanceof GemItem) {
            return value * milf$purityFactor(GemItem.getPurity(stack));
        }
        DynamicHolder<LootRarity> rarity = AffixHelper.getRarity(stack);
        if (rarity == null || !rarity.isBound()) {
            return value;
        }
        return value * switch (rarity.getId().getPath()) {
            case "uncommon" -> 1.5;
            case "rare" -> 2.5;
            case "epic" -> 4.0;
            case "mythic" -> 6.0;
            default -> 1.0;
        };
    }

    private static double milf$purityFactor(Purity purity) {
        if (purity == null) {
            return 1.0;
        }
        return switch (purity.getSerializedName()) {
            case "chipped" -> 1.5;
            case "flawed" -> 2.0;
            case "normal" -> 3.0;
            case "flawless" -> 4.5;
            case "perfect" -> 6.0;
            default -> 1.0;
        };
    }
}
