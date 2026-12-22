package dev.wp.milfcore.common.items.sealed;

import dev.wp.milfcore.registries.MILFDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public abstract class SealedItem extends Item {

    protected SealedItem(Properties properties) {
        super(properties);
    }

    public abstract ResourceLocation unsealingTarget(ItemStack stack);

    public abstract int color(ItemStack stack);

    protected abstract void onUse(ServerPlayer player, ItemStack stack);

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.has(MILFDataComponents.SEALED_CHOICE)) {
            return InteractionResultHolder.pass(stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            onUse(serverPlayer, stack);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        SealedChoice choice = stack.get(MILFDataComponents.SEALED_CHOICE);
        return choice == null
                ? super.getName(stack)
                : Component.translatable(getDescriptionId() + "." + choice.kind()).withColor(color(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        SealedChoice choice = stack.get(MILFDataComponents.SEALED_CHOICE);
        if (choice == null) {
            return;
        }
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
        if (choice.paid()) {
            tooltip.add(Component.translatable(getDescriptionId() + ".paid").withStyle(ChatFormatting.GREEN));
        } else if (context.level() != null) {
            UnsealingRecipe.find(context.level().getRecipeManager(), unsealingTarget(stack)).ifPresent(recipe ->
                    tooltip.add(Component.translatable(getDescriptionId() + ".cost", recipe.describeCost()).withStyle(ChatFormatting.GRAY)));
        }
    }
}
