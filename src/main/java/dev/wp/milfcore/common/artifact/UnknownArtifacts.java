package dev.wp.milfcore.common.artifact;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

public final class UnknownArtifacts {
    private static final ResourceLocation ITEM_ID = ResourceLocation.fromNamespaceAndPath("milf", "unknown_artifact");

    private static final String RELIC = "relic";
    private static final String TIER = "tier";
    private static final String PROGRESS = "progress";

    private UnknownArtifacts() {
    }

    public static boolean is(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ITEM_ID);
    }

    @Nullable
    public static ResourceLocation relic(ItemStack stack) {
        String relic = data(stack).getString(RELIC);
        return relic.isEmpty() ? null : ResourceLocation.tryParse(relic);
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

    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
}
