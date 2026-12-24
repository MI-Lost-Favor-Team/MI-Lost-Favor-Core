package dev.wp.milfcore.common.items.artifact;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;
import java.util.Optional;

public record ArtifactStep(Optional<SizedIngredient> ingredient, int remaining, boolean last,
                           List<SizedIngredient> upcoming) {

    public static ArtifactStep of(ArtifactIdentificationRecipe recipe, int progress) {
        return new ArtifactStep(recipe.step(progress), recipe.remaining(progress), recipe.step(progress + 1).isEmpty(), recipe.upcoming(progress, 3));
    }

    public boolean done() {
        return ingredient.isEmpty();
    }

    public boolean accepts(ItemStack stack) {
        return ingredient.isPresent() && ingredient.get().ingredient().test(stack);
    }

    public ItemStack findIn(Player player) {
        if (accepts(player.getOffhandItem())) return player.getOffhandItem();
        for (ItemStack stack : player.getInventory().items) if (accepts(stack)) return stack;
        return ItemStack.EMPTY;
    }
}
