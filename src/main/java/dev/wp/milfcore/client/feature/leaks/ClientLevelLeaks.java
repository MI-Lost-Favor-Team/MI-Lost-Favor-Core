package dev.wp.milfcore.client.feature.leaks;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.client.compat.lodestone.LodestoneSoundLeak;
import dev.wp.milfcore.client.compat.mowziesmobs.AnimatorLeak;
import dev.wp.milfcore.client.compat.simplyswords.IonboundBeamLeak;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class ClientLevelLeaks {
    private ClientLevelLeaks() {
    }

    @SubscribeEvent
    public static void onUnload(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) {
            return;
        }
        ModList mods = ModList.get();
        if (mods.isLoaded("lodestone")) {
            LodestoneSoundLeak.clear();
        }
        if (mods.isLoaded("mowziesmobs")) {
            AnimatorLeak.clear();
        }
        if (mods.isLoaded("simplyswords")) {
            IonboundBeamLeak.clear();
        }
    }
}
