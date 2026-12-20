package dev.wp.milfcore.common.util;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.wp.milfcore.mixin.common.minecraft.LootPoolBuilderAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.TagEntry;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public final class InjectedLootPools {
    private InjectedLootPools() {
    }

    public static void collapse(LootPool.Builder pool, Function<Set<ResourceLocation>, TagKey<Item>> classifier) {
        LootPoolBuilderAccessor access = (LootPoolBuilderAccessor) pool;
        List<LootPoolEntryContainer> entries = access.milf$entries().build();
        if (entries.size() < 2) {
            return;
        }
        Set<ResourceLocation> items = new HashSet<>();
        for (LootPoolEntryContainer entry : entries) {
            ResourceLocation item = bareItem(entry);
            if (item == null || !items.add(item)) {
                return;
            }
        }
        TagKey<Item> tag = classifier.apply(Set.copyOf(items));
        if (tag != null) {
            access.milf$setEntries(ImmutableList.<LootPoolEntryContainer>builder().add(TagEntry.expandTag(tag).build()));
        }
    }

    private static ResourceLocation bareItem(LootPoolEntryContainer entry) {
        if (!(entry instanceof LootItem)) {
            return null;
        }
        JsonElement json = LootPoolEntries.CODEC.encodeStart(JsonOps.INSTANCE, entry).result().orElse(null);
        if (!(json instanceof JsonObject object) || object.size() != 2 || !object.has("name")) {
            return null;
        }
        return ResourceLocation.tryParse(object.get("name").getAsString());
    }
}
