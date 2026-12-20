package dev.wp.milfcore.datagen.tags;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.compat.eccentrictome.TomeBooks;
import dev.wp.milfcore.common.compat.simplybows.BowLootPools;
import dev.wp.milfcore.common.compat.simplyswords.SwordLootPools;
import dev.wp.milfcore.common.feature.pouch.TemporalPouches;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import website.eccentric.tome.EccentricConfig;

import java.util.concurrent.CompletableFuture;

public class MILFItemTagsProvider extends ItemTagsProvider {
    public MILFItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()), MILostFavorCore.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        IntrinsicTagAppender<Item> books = tag(TomeBooks.TAG);
        EccentricConfig.ITEMS.getDefault().forEach(id -> books.addOptional(ResourceLocation.parse(id)));

        tag(TemporalPouches.SLOT_ITEMS)
                .add(ResourceKey.create(Registries.ITEM, ResourceLocation.parse("gag:time_sand_pouch")))
                .addOptional(ResourceLocation.parse("animusnv:sigil_temporal_dominance"));

        SwordLootPools.STANDARD.stream().sorted().forEach(tag(SwordLootPools.STANDARD_TAG)::addOptional);
        SwordLootPools.RARE.stream().sorted().forEach(tag(SwordLootPools.RARE_TAG)::addOptional);
        BowLootPools.UNIQUE_BOWS.stream().sorted().forEach(tag(BowLootPools.UNIQUE_BOWS_TAG)::addOptional);
        BowLootPools.RUNE_ETCHINGS.stream().sorted().forEach(tag(BowLootPools.RUNE_ETCHINGS_TAG)::addOptional);
    }
}
