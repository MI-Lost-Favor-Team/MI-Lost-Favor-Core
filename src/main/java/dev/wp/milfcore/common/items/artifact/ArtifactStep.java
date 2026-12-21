package dev.wp.milfcore.common.items.artifact;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.Optional;

public record ArtifactStep(Optional<SizedIngredient> ingredient, int remaining, boolean last) {

    public static final Codec<ArtifactStep> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SizedIngredient.NESTED_CODEC.optionalFieldOf("ingredient").forGetter(ArtifactStep::ingredient),
            Codec.INT.fieldOf("remaining").forGetter(ArtifactStep::remaining),
            Codec.BOOL.fieldOf("last").forGetter(ArtifactStep::last)
    ).apply(instance, ArtifactStep::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArtifactStep> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC), ArtifactStep::ingredient,
            ByteBufCodecs.VAR_INT, ArtifactStep::remaining,
            ByteBufCodecs.BOOL, ArtifactStep::last,
            ArtifactStep::new
    );

    public static ArtifactStep of(ArtifactIdentificationRecipe recipe, int progress) {
        return new ArtifactStep(recipe.step(progress), recipe.remaining(progress), recipe.step(progress + 1).isEmpty());
    }

    public boolean done() {
        return ingredient.isEmpty();
    }

    public ItemStack findIn(Player player) {
        if (ingredient.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Ingredient wanted = ingredient.get().ingredient();
        if (wanted.test(player.getOffhandItem())) {
            return player.getOffhandItem();
        }
        for (ItemStack stack : player.getInventory().items) {
            if (wanted.test(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
