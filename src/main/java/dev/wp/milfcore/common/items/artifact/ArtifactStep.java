package dev.wp.milfcore.common.items.artifact;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;
import java.util.Optional;

public record ArtifactStep(Optional<SizedIngredient> ingredient, int remaining, boolean last,
                           List<SizedIngredient> upcoming) {

    private static final int FORESEEN_STEPS = 3;

    public static final Codec<ArtifactStep> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SizedIngredient.NESTED_CODEC.optionalFieldOf("ingredient").forGetter(ArtifactStep::ingredient),
            Codec.INT.fieldOf("remaining").forGetter(ArtifactStep::remaining),
            Codec.BOOL.fieldOf("last").forGetter(ArtifactStep::last),
            SizedIngredient.NESTED_CODEC.listOf().optionalFieldOf("upcoming", List.of()).forGetter(ArtifactStep::upcoming)
    ).apply(instance, ArtifactStep::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArtifactStep> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC), ArtifactStep::ingredient,
            ByteBufCodecs.VAR_INT, ArtifactStep::remaining,
            ByteBufCodecs.BOOL, ArtifactStep::last,
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), ArtifactStep::upcoming,
            ArtifactStep::new
    );

    public static ArtifactStep of(ArtifactIdentificationRecipe recipe, int progress) {
        return new ArtifactStep(recipe.step(progress), recipe.remaining(progress), recipe.step(progress + 1).isEmpty(), recipe.upcoming(progress, FORESEEN_STEPS));
    }

    public boolean done() {
        return ingredient.isEmpty();
    }

    public boolean accepts(ItemStack stack) {
        return ingredient.isPresent() && ingredient.get().ingredient().test(stack);
    }

    public ItemStack findIn(Player player) {
        if (accepts(player.getOffhandItem())) {
            return player.getOffhandItem();
        }
        for (ItemStack stack : player.getInventory().items) {
            if (accepts(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
