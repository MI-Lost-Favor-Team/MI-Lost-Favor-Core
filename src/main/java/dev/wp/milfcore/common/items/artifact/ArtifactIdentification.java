package dev.wp.milfcore.common.items.artifact;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class ArtifactIdentification {
    private static final int FEED_COOLDOWN = 5;

    private ArtifactIdentification() {
    }

    public static void feed(ServerPlayer player) {
        ItemStack artifact = player.getMainHandItem();
        ResourceLocation relic = UnknownArtifacts.relic(player.server, artifact);
        if (!UnknownArtifacts.is(artifact) || relic == null || player.getCooldowns().isOnCooldown(artifact.getItem())) {
            return;
        }
        if (!BuiltInRegistries.ITEM.containsKey(relic)) {
            MILostFavorCore.LOGGER.warn("Unknown artifact points to missing relic {}", relic);
            return;
        }
        ArtifactIdentificationRecipe recipe = ArtifactIdentificationRecipe.find(player.server.getRecipeManager(), relic, UnknownArtifacts.tier(artifact)).orElse(null);
        if (recipe == null) {
            return;
        }
        int progress = UnknownArtifacts.progress(artifact);
        ArtifactStep step = ArtifactStep.of(recipe, progress);
        if (step.done()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.get(relic)));
            showRevealToOthers(player);
            return;
        }
        ItemStack offered = step.findIn(player);
        if (offered.isEmpty()) {
            return;
        }
        offered.consume(1, player);
        UnknownArtifacts.setProgress(artifact, recipe, progress + 1);
        player.getCooldowns().addCooldown(artifact.getItem(), FEED_COOLDOWN);
        player.level().playSound(null, player, SoundEvents.VAULT_INSERT_ITEM, SoundSource.PLAYERS, 0.7F, 0.9F + player.getRandom().nextFloat() * 0.2F);
    }

    private static void showRevealToOthers(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 hands = player.getEyePosition().add(player.getLookAngle().scale(0.7)).subtract(0, 0.4, 0);
        level.playSound(player, player, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.PLAYERS, 1F, 1F);
        level.playSound(player, player, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1F, 0.8F);
        for (ServerPlayer viewer : level.players()) {
            if (viewer != player) {
                level.sendParticles(viewer, ParticleTypes.FIREWORK, false, hands.x, hands.y, hands.z, 24, 0.05, 0.05, 0.05, 0.12);
            }
        }
    }
}
