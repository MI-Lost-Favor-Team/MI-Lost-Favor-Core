package dev.wp.milfcore.common.items.sealed;

import dev.wp.milfcore.networking.payloads.SealedOptionsPayload;
import dev.wp.milfcore.registries.MILFDataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Optional;

public final class Unsealing {
    private Unsealing() {
    }

    public static void open(ServerPlayer player, ItemStack stack) {
        SealedChoice choice = stack.get(MILFDataComponents.SEALED_CHOICE);
        if (choice == null || !(stack.getItem() instanceof SealedItem item)) {
            return;
        }
        List<ItemStack> options = choice.open(player.server);
        if (options.isEmpty()) {
            return;
        }
        if (!choice.paid()) {
            Optional<UnsealingRecipe> recipe = UnsealingRecipe.find(player.server.getRecipeManager(), item.unsealingTarget(stack));
            if (recipe.isPresent() && !recipe.get().pay(player)) {
                refuse(player, Component.translatable("milf.sealed.cannot_pay", recipe.get().describeCost()));
                return;
            }
            stack.set(MILFDataComponents.SEALED_CHOICE, choice.withPaid());
            player.level().playSound(null, player, SoundEvents.VAULT_INSERT_ITEM, SoundSource.PLAYERS, 0.8F, 1F);
        }
        PacketDistributor.sendToPlayer(player, new SealedOptionsPayload(Component.translatable(item.getDescriptionId() + ".choose"), item.color(stack), options));
    }

    public static void refuse(ServerPlayer player, Component reason) {
        player.displayClientMessage(reason, true);
        player.playNotifySound(SoundEvents.VAULT_INSERT_ITEM_FAIL, SoundSource.PLAYERS, 0.8F, 1F);
    }

    public static void choose(ServerPlayer player, int option) {
        for (InteractionHand hand : InteractionHand.values()) {
            SealedChoice choice = player.getItemInHand(hand).get(MILFDataComponents.SEALED_CHOICE);
            if (choice == null || !choice.paid()) {
                continue;
            }
            List<ItemStack> options = choice.open(player.server);
            if (option >= 0 && option < options.size()) {
                player.setItemInHand(hand, options.get(option));
                showToOthers(player);
            }
            return;
        }
    }

    private static void showToOthers(ServerPlayer player) {
        Vec3 hands = player.getEyePosition().add(player.getLookAngle().scale(0.7)).subtract(0, 0.4, 0);
        player.serverLevel().playSound(player, player, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.PLAYERS, 1F, 1F);
        for (ServerPlayer viewer : player.serverLevel().players()) {
            if (viewer != player) {
                player.serverLevel().sendParticles(viewer, ParticleTypes.FIREWORK, false, hands.x, hands.y, hands.z, 16, 0.05, 0.05, 0.05, 0.1);
            }
        }
    }
}
