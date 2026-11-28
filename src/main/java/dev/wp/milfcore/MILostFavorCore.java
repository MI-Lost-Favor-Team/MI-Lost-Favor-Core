package dev.wp.milfcore;

import com.mojang.logging.LogUtils;
import dev.wp.milfcore.networking.MILFCorePackets;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(MILostFavorCore.MOD_ID)
public class MILostFavorCore {
    public static final String MOD_ID = "milfcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MILostFavorCore(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(MILFCorePackets::register);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    public static ResourceLocation locate(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
