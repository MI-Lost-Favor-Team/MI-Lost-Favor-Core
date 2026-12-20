package dev.wp.milfcore.datagen.models;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.registries.MILFBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class MILFBlockStateProvider extends BlockStateProvider {
    public MILFBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MILostFavorCore.NAMESPACE, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        horizontalBlock(MILFBlocks.PHANTOM_PLUSH.get(), models().getExistingFile(modLoc("block/phantom_plush")));
    }
}
