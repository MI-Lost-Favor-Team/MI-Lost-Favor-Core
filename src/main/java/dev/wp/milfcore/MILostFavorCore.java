package dev.wp.milfcore;

import com.mojang.logging.LogUtils;
import dev.wp.milfcore.client.ClientConfig;
import dev.wp.milfcore.common.CommonConfig;
import dev.wp.milfcore.common.feature.advancement.TeamAdvancements;
import dev.wp.milfcore.common.items.artifact.ArtifactIdentificationRecipe;
import dev.wp.milfcore.common.items.sealed.UnsealingRecipe;
import dev.wp.milfcore.common.compat.simplyswords.SwarmBeeIndex;
import dev.wp.milfcore.common.compat.wayward_attributes.DynamicWeaponSweep;
import dev.wp.milfcore.common.feature.stage.TeamStages;
import dev.wp.milfcore.networking.MILFCorePackets;
import dev.wp.milfcore.registries.MILFBlocks;
import dev.wp.milfcore.registries.MILFCreativeTabs;
import dev.wp.milfcore.registries.MILFDataComponents;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.slf4j.Logger;

@Mod(MILostFavorCore.MOD_ID)
public class MILostFavorCore {
    public static final String MOD_ID = "milfcore";
    public static final String NAMESPACE = "milf";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MILostFavorCore(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(MILFCorePackets::register);
        MILFBlocks.register(modEventBus);
        MILFItems.register(modEventBus);
        MILFDataComponents.register(modEventBus);
        MILFCreativeTabs.register(modEventBus);
        ArtifactIdentificationRecipe.register(modEventBus);
        UnsealingRecipe.register(modEventBus);
        CommonConfig.register(modContainer);

        if (ModList.get().isLoaded("embersteamsandclaims")) {
            TeamAdvancements.register();
            if (ModList.get().isLoaded("astages")) {
                TeamStages.register();
            }
        }

        if (ModList.get().isLoaded("simplyswords")) {
            SwarmBeeIndex.register();
        }
        if (ModList.get().isLoaded("wayward_attributes")) {
            DynamicWeaponSweep.register();
        }

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientConfig.register(modContainer);
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }
    }

    public static ResourceLocation locate(String path) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
    }
}
