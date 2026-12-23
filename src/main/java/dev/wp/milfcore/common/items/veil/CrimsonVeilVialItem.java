package dev.wp.milfcore.common.items.veil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class CrimsonVeilVialItem extends Item {

    public CrimsonVeilVialItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(style -> style.withColor(0xC4455F).withItalic(true)));
        tooltip.add(Component.translatable(getDescriptionId() + ".usage").withStyle(ChatFormatting.GRAY));
    }
}
