package dev.wp.milfcore.registries;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.artifact.UnknownArtifactItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MILostFavorCore.NAMESPACE);

    public static final DeferredItem<Item> UNKNOWN_ARTIFACT = ITEMS.register("unknown_artifact", () -> new UnknownArtifactItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
