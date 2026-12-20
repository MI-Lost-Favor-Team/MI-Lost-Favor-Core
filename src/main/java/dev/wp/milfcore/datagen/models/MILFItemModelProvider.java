package dev.wp.milfcore.datagen.models;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class MILFItemModelProvider extends ItemModelProvider {
    public MILFItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MILostFavorCore.NAMESPACE, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(MILFItems.UNKNOWN_ARTIFACT.get());
        withExistingParent("phantom_plush", modLoc("block/phantom_plush"));
    }
}
