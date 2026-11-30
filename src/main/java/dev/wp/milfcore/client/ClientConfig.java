package dev.wp.milfcore.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue TEMPORAL_POUCH_HUD = BUILDER
            .comment("Show the stored-time HUD for the fullest Temporal Pouch.")
            .define("temporalPouchHud", true);

    private static final ModConfigSpec SPEC = BUILDER.build();

    private ClientConfig() {
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
    }
}
