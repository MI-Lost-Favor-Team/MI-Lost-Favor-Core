package dev.wp.milfcore.client.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.wp.milfcore.client.compat.ars_additions.WayfinderEmiStacks;
import net.neoforged.fml.ModList;

@EmiEntrypoint
public class MilfEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        if (ModList.get().isLoaded("ars_additions")) WayfinderEmiStacks.register(registry);
    }
}
