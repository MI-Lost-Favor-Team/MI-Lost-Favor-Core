package dev.wp.milfcore.common.items.sealed;

import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class SealedGearItem extends SealedItem {

    public SealedGearItem(Properties properties) {
        super(properties);
    }

    @Override
    public ResourceLocation unsealingTarget(ItemStack stack) {
        return AffixHelper.getRarity(stack).getId();
    }

    @Override
    public int color(ItemStack stack) {
        return AffixHelper.getRarity(stack).getOptional().map(rarity -> rarity.color().getValue()).orElse(0xFFFFFF);
    }

    @Override
    protected void onUse(ServerPlayer player, ItemStack stack) {
        Unsealing.open(player, stack);
    }
}
