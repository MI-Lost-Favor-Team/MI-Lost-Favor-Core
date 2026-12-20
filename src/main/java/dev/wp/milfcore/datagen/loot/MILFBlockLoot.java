package dev.wp.milfcore.datagen.loot;

import dev.wp.milfcore.registries.MILFBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Set;

public class MILFBlockLoot extends BlockLootSubProvider {
    public MILFBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(MILFBlocks.PHANTOM_PLUSH.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return MILFBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get).toList();
    }
}
