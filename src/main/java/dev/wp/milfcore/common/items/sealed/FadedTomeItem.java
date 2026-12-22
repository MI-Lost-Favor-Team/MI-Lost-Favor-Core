package dev.wp.milfcore.common.items.sealed;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.registries.MILFDataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

public class FadedTomeItem extends SealedItem {
    public static final ResourceLocation UNSEALING_TARGET = MILostFavorCore.locate("faded_tome");
    private static final TagKey<Block> RESTORING_BLOCKS = TagKey.create(Registries.BLOCK, MILostFavorCore.locate("restores_faded_tomes"));

    public FadedTomeItem(Properties properties) {
        super(properties);
    }

    @Override
    public ResourceLocation unsealingTarget(ItemStack stack) {
        return UNSEALING_TARGET;
    }

    @Override
    public int color(ItemStack stack) {
        return 0xC8A86B;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (!stack.has(MILFDataComponents.SEALED_CHOICE) || !context.getLevel().getBlockState(context.getClickedPos()).is(RESTORING_BLOCKS)) {
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer player) {
            Unsealing.open(player, stack);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onUse(ServerPlayer player, ItemStack stack) {
        Unsealing.refuse(player, Component.translatable(getDescriptionId() + ".needs_table"));
    }
}
