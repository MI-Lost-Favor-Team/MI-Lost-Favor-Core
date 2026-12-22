package dev.wp.milfcore.common.items.artifact;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Optional;

public record ArtifactIdentificationRecipe(Optional<ArtifactTier> tier, Optional<ResourceLocation> relic,
                                           List<SizedIngredient> inputs) implements Recipe<RecipeInput> {

    private static final MapCodec<ArtifactIdentificationRecipe> CODEC = RecordCodecBuilder.<ArtifactIdentificationRecipe>mapCodec(instance -> instance.group(
            ArtifactTier.CODEC.optionalFieldOf("tier").forGetter(ArtifactIdentificationRecipe::tier),
            ResourceLocation.CODEC.optionalFieldOf("relic").forGetter(ArtifactIdentificationRecipe::relic),
            SizedIngredient.NESTED_CODEC.listOf(1, 64).fieldOf("inputs").forGetter(ArtifactIdentificationRecipe::inputs)
    ).apply(instance, ArtifactIdentificationRecipe::new)).validate(recipe -> recipe.tier.isPresent() || recipe.relic.isPresent()
            ? DataResult.success(recipe)
            : DataResult.error(() -> "Artifact identification recipe needs a tier or a relic"));

    private static final StreamCodec<RegistryFriendlyByteBuf, ArtifactIdentificationRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(NeoForgeStreamCodecs.enumCodec(ArtifactTier.class)), ArtifactIdentificationRecipe::tier,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), ArtifactIdentificationRecipe::relic,
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), ArtifactIdentificationRecipe::inputs,
            ArtifactIdentificationRecipe::new
    );

    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, MILostFavorCore.NAMESPACE);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MILostFavorCore.NAMESPACE);

    public static final DeferredHolder<RecipeType<?>, RecipeType<ArtifactIdentificationRecipe>> TYPE =
            TYPES.register("artifact_identification", () -> RecipeType.simple(MILostFavorCore.locate("artifact_identification")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ArtifactIdentificationRecipe>> SERIALIZER =
            SERIALIZERS.register("artifact_identification", () -> new RecipeSerializer<ArtifactIdentificationRecipe>() {
                @Override
                public MapCodec<ArtifactIdentificationRecipe> codec() {
                    return CODEC;
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, ArtifactIdentificationRecipe> streamCodec() {
                    return STREAM_CODEC;
                }
            });

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
        SERIALIZERS.register(modEventBus);
    }

    public static Optional<ArtifactIdentificationRecipe> find(RecipeManager recipes, ResourceLocation relic, ArtifactTier tier) {
        List<ArtifactIdentificationRecipe> all = recipes.getAllRecipesFor(TYPE.get()).stream().map(RecipeHolder::value).toList();
        return all.stream().filter(recipe -> recipe.relic.equals(Optional.of(relic))).findFirst()
                .or(() -> all.stream().filter(recipe -> recipe.relic.isEmpty() && recipe.tier.equals(Optional.of(tier))).findFirst());
    }

    private int stepIndex(int progress) {
        int index = 0;
        while (index < inputs.size() && progress >= inputs.get(index).count()) {
            progress -= inputs.get(index).count();
            index++;
        }
        return index;
    }

    public Optional<SizedIngredient> step(int progress) {
        return inputs.stream().skip(stepIndex(progress)).findFirst();
    }

    public List<SizedIngredient> upcoming(int progress, int limit) {
        return inputs.stream().skip(stepIndex(progress) + 1).limit(limit).toList();
    }

    public int remaining(int progress) {
        int needed = inputs.stream().limit(stepIndex(progress) + 1).mapToInt(SizedIngredient::count).sum();
        return Math.max(0, needed - progress);
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE.get();
    }
}
