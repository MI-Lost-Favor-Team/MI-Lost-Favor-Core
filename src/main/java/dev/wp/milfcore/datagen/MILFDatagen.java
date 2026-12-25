package dev.wp.milfcore.datagen;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.datagen.curios.MILFCuriosProvider;
import dev.wp.milfcore.datagen.lang.MILFAnimusEnglishProvider;
import dev.wp.milfcore.datagen.lang.MILFEnglishProvider;
import dev.wp.milfcore.datagen.lang.MILFReliquifiedArtifactsEnglishProvider;
import dev.wp.milfcore.datagen.lang.MILFReliquifiedArtifactsRussianProvider;
import dev.wp.milfcore.datagen.lang.MILFRussianProvider;
import dev.wp.milfcore.datagen.loot.MILFBlockLoot;
import dev.wp.milfcore.datagen.models.MILFBlockStateProvider;
import dev.wp.milfcore.datagen.models.MILFItemModelProvider;
import dev.wp.milfcore.datagen.tags.MILFItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID)
public class MILFDatagen {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(event.includeClient(), new MILFItemModelProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new MILFBlockStateProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new MILFEnglishProvider(packOutput));
        generator.addProvider(event.includeClient(), new MILFRussianProvider(packOutput));
        generator.addProvider(event.includeClient(), new MILFAnimusEnglishProvider(packOutput));
        generator.addProvider(event.includeClient(), new MILFReliquifiedArtifactsEnglishProvider(packOutput));
        generator.addProvider(event.includeClient(), new MILFReliquifiedArtifactsRussianProvider(packOutput));

        generator.addProvider(event.includeServer(), new LootTableProvider(packOutput, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(MILFBlockLoot::new, LootContextParamSets.BLOCK)), lookupProvider));
        generator.addProvider(event.includeServer(), new MILFItemTagsProvider(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new MILFCuriosProvider(packOutput, existingFileHelper, lookupProvider));
    }
}
