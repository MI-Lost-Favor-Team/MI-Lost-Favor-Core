package dev.wp.milfcore.client.feature.sealed;

import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.registries.MILFDataComponents;
import dev.wp.milfcore.registries.MILFItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class SealedItemsClient {
    private SealedItemsClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(MILFItems.SEALED_GEAR.get(), MILostFavorCore.locate("mythic"),
                (stack, level, entity, seed) -> stack.has(MILFDataComponents.SEALED_CHOICE)
                        && AffixHelper.getRarity(stack).getId().getPath().equals("mythic") ? 1F : 0F));
    }
}
