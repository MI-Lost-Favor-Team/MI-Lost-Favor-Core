package dev.wp.milfcore.datagen.loot;

import dev.wp.milfcore.registries.MILFBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MILFBlockLoot extends BlockLootSubProvider {
    private static final List<ResourceLocation> EXTERNAL_DROP_SELF = List.of(
            ResourceLocation.fromNamespaceAndPath("animusnv", "arcane_rune"));

    public MILFBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(MILFBlocks.PHANTOM_PLUSH.get());
        externalBlocks().forEach(this::dropSelf);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        List<Block> blocks = new ArrayList<>(MILFBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get).toList());
        blocks.addAll(externalBlocks());
        return blocks;
    }

    private static List<Block> externalBlocks() {
        return EXTERNAL_DROP_SELF.stream().flatMap(id -> BuiltInRegistries.BLOCK.getOptional(id).stream()).toList();
    }
}
