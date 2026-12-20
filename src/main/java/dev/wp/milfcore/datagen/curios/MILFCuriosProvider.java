package dev.wp.milfcore.datagen.curios;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.feature.pouch.TemporalPouches;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import top.theillusivec4.curios.api.CuriosDataProvider;

import java.util.concurrent.CompletableFuture;

public class MILFCuriosProvider extends CuriosDataProvider {
    public MILFCuriosProvider(PackOutput output, ExistingFileHelper existingFileHelper, CompletableFuture<HolderLookup.Provider> registries) {
        super(MILostFavorCore.NAMESPACE, output, existingFileHelper, registries);
    }

    @Override
    public void generate(HolderLookup.Provider registries, ExistingFileHelper existingFileHelper) {
        createSlot(TemporalPouches.SLOT)
                .order(10000)
                .icon(MILostFavorCore.locate("slot/" + TemporalPouches.SLOT))
                .size(1)
                .addCosmetic(false);
        createEntities(TemporalPouches.SLOT)
                .addPlayer()
                .addSlots(TemporalPouches.SLOT);
    }
}
