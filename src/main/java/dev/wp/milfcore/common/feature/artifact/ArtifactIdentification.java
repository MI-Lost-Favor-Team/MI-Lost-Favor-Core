package dev.wp.milfcore.common.feature.artifact;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.Optional;

public final class ArtifactIdentification {
    private static final int FEED_COOLDOWN = 10;

    private ArtifactIdentification() {
    }

    public static void feed(ServerPlayer player) {
        ItemStack artifact = player.getMainHandItem();
        ResourceLocation relic = UnknownArtifacts.relic(artifact);
        if (!UnknownArtifacts.is(artifact) || relic == null || player.getCooldowns().isOnCooldown(artifact.getItem())) {
            return;
        }
        if (!BuiltInRegistries.ITEM.containsKey(relic)) {
            MILostFavorCore.LOGGER.warn("Unknown artifact points to missing relic {}", relic);
            return;
        }
        ArtifactIdentificationRecipe recipe = ArtifactIdentificationRecipe.find(player.server.getRecipeManager(), artifact).orElse(null);
        if (recipe == null) {
            return;
        }
        int progress = UnknownArtifacts.progress(artifact);
        Optional<SizedIngredient> step = recipe.step(progress);
        if (step.isEmpty()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.get(relic)));
            return;
        }
        ItemStack offered = player.getOffhandItem();
        if (!step.get().test(offered)) {
            return;
        }
        offered.consume(1, player);
        UnknownArtifacts.setProgress(artifact, progress + 1);
        player.getCooldowns().addCooldown(artifact.getItem(), FEED_COOLDOWN);
    }
}
