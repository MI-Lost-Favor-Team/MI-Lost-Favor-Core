package dev.wp.milfcore.common.compat.simplybows;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class BowLootPools {
    public static final Set<ResourceLocation> UNIQUE_BOWS = ids(Stream.of("vine", "ice", "bubble", "bee", "blossom", "earth", "echo")
            .map(bow -> bow + "_bow/" + bow + "_bow"));
    public static final Set<ResourceLocation> RUNE_ETCHINGS = ids(Stream.of("pain", "grace", "bounty", "chaos")
            .map(rune -> "upgrades/rune_etching_" + rune));
    public static final TagKey<Item> UNIQUE_BOWS_TAG = TagKey.create(Registries.ITEM, MILostFavorCore.locate("loot/simplybows/unique_bows"));
    public static final TagKey<Item> RUNE_ETCHINGS_TAG = TagKey.create(Registries.ITEM, MILostFavorCore.locate("loot/simplybows/rune_etchings"));

    private BowLootPools() {
    }

    public static TagKey<Item> tag(Set<ResourceLocation> items) {
        if (items.equals(UNIQUE_BOWS)) {
            return UNIQUE_BOWS_TAG;
        }
        if (items.equals(RUNE_ETCHINGS)) {
            return RUNE_ETCHINGS_TAG;
        }
        return null;
    }

    private static Set<ResourceLocation> ids(Stream<String> paths) {
        return paths.map(path -> ResourceLocation.fromNamespaceAndPath("simplybows", path)).collect(Collectors.toUnmodifiableSet());
    }
}
