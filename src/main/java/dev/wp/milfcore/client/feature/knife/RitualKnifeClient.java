package dev.wp.milfcore.client.feature.knife;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.knife.RitualKnifeItem;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class RitualKnifeClient {
    private RitualKnifeClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(MILFItems.RITUAL_KNIFE.get(), MILostFavorCore.locate("knife_form"),
                (stack, level, entity, seed) -> RitualKnifeItem.form(stack).ordinal()));
    }
}
