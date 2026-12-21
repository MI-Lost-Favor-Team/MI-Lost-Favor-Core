package dev.wp.milfcore.common.items.artifact;

import dev.wp.milfcore.registries.MILFDataComponents;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.apache.commons.lang3.RandomStringUtils;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public final class UnknownArtifacts {
    private static final String RELIC = "relic";
    private static final String SEAL = "seal";
    private static final String RUNES = "runes";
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

    public static ItemStack seal(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (!data.contains(RELIC) || server == null) {
            return stack;
        }
        String relic = data.copyTag().getString(RELIC);
        byte[] sealed = ArtifactSeal.get(server).close(relic);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.remove(RELIC);
            tag.putByteArray(SEAL, sealed);
            tag.putString(RUNES, RandomStringUtils.randomAlphabetic(6, 12).toLowerCase(Locale.ROOT));
        });
        ArtifactIdentificationRecipe.find(server.getRecipeManager(), ResourceLocation.parse(relic), tier(stack))
                .ifPresent(recipe -> setProgress(stack, recipe, progress(stack)));
        return stack;
    }

    @Nullable
    public static ResourceLocation relic(MinecraftServer server, ItemStack stack) {
        CompoundTag data = data(stack);
        String relic = data.contains(SEAL) ? ArtifactSeal.get(server).open(data.getByteArray(SEAL)) : data.getString(RELIC);
        return relic == null || relic.isEmpty() ? null : ResourceLocation.tryParse(relic);
    }

    public static ArtifactTier tier(ItemStack stack) {
        return ArtifactTier.byName(data(stack).getString(TIER));
    }

    public static int progress(ItemStack stack) {
        return data(stack).getInt(PROGRESS);
    }

    public static void setProgress(ItemStack stack, ArtifactIdentificationRecipe recipe, int progress) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(PROGRESS, progress));
        stack.set(MILFDataComponents.ARTIFACT_STEP, ArtifactStep.of(recipe, progress));
    }

    @Nullable
    public static ArtifactStep step(ItemStack stack) {
        return stack.get(MILFDataComponents.ARTIFACT_STEP);
    }

    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
}
