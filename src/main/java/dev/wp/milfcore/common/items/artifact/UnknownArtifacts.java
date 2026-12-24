package dev.wp.milfcore.common.items.artifact;

import dev.wp.milfcore.registries.MILFDataComponents;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class UnknownArtifacts {
    private static final String RELIC = "relic";
    private static final String SEAL = "seal";
    private static final String TIER = "tier";
    private static final String PROGRESS = "progress";

    private UnknownArtifacts() {
    }

    public static boolean is(ItemStack stack) {
        return stack.is(MILFItems.UNKNOWN_ARTIFACT);
    }

    public static ItemStack create(String relic, String tier) {
        ItemStack stack = new ItemStack(MILFItems.UNKNOWN_ARTIFACT.get());
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putString(RELIC, relic);
            tag.putString(TIER, tier);
        });
        return stack;
    }

    public static void unseal(MinecraftServer server, ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        if (!data.contains(SEAL)) return;
        String relic = ArtifactSeal.get(server).open(data.copyTag().getByteArray(SEAL));
        if (relic == null) return;
        stack.remove(MILFDataComponents.ARTIFACT_STEP);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.remove(SEAL);
            tag.remove("runes");
            tag.putString(RELIC, relic);
        });
    }

    @Nullable
    public static ResourceLocation relic(ItemStack stack) {
        String relic = data(stack).getString(RELIC);
        return relic.isEmpty() ? null : ResourceLocation.tryParse(relic);
    }

    public static ItemStack relicStack(ItemStack stack) {
        ResourceLocation relic = relic(stack);
        return relic == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(relic));
    }

    public static ArtifactTier tier(ItemStack stack) {
        return ArtifactTier.byName(data(stack).getString(TIER));
    }

    public static int progress(ItemStack stack) {
        return data(stack).getInt(PROGRESS);
    }

    public static void setProgress(ItemStack stack, int progress) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(PROGRESS, progress));
    }

    @Nullable
    public static ArtifactStep step(Level level, ItemStack stack) {
        ResourceLocation relic = relic(stack);
        if (relic == null) return null;
        return ArtifactIdentificationRecipe.find(level.getRecipeManager(), relic, tier(stack))
                .map(recipe -> ArtifactStep.of(recipe, progress(stack)))
                .orElse(null);
    }

    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
}
