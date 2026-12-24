package dev.wp.milfcore.common.items.knife;

import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;

public final class BloodOffering {

    public static final int DURATION = 80;
    public static final int PRICK_AT = 12;
    public static final int DROP_INTERVAL = 20;
    public static final int FILLED_AT = PRICK_AT + DROP_INTERVAL * 3;
    private static final float BLOOD_COST = 4F;

    private BloodOffering() {
    }

    static boolean holdsVial(LivingEntity entity) {
        return entity.getOffhandItem().is(MILFItems.CRIMSON_VEIL_VIAL);
    }

    static InteractionResultHolder<ItemStack> start(Player player, ItemStack knife) {
        if (!RitualKnifeItem.form(knife).hasChosenPath()) return refuse(player, knife, "undecided");
        if (player.getHealth() <= BLOOD_COST) return refuse(player, knife, "too_weak");
        player.startUsingItem(InteractionHand.MAIN_HAND);
        return InteractionResultHolder.consume(knife);
    }

    private static InteractionResultHolder<ItemStack> refuse(Player player, ItemStack knife, String reason) {
        player.displayClientMessage(Component.translatable("item.milf.crimson_veil_vial." + reason), true);
        return InteractionResultHolder.fail(knife);
    }

    static void finish(Player player, ItemStack knife) {
        Level level = player.level();
        player.getCooldowns().addCooldown(knife.getItem(), 20);
        player.hurt(player.damageSources().magic(), BLOOD_COST);
        player.setItemInHand(InteractionHand.OFF_HAND, ItemUtils.createFilledResult(player.getOffhandItem(), player, MILFItems.CRIMSON_VEIL_ELIXIR.toStack()));
        level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1F, 0.6F);
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1F, 0.8F);
    }
}
