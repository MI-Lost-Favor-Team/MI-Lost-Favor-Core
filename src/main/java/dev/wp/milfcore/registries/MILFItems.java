package dev.wp.milfcore.registries;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.knife.KnifeForm;
import dev.wp.milfcore.common.items.knife.RitualKnifeItem;
import dev.wp.milfcore.common.items.veil.CrimsonVeilElixirItem;
import dev.wp.milfcore.common.items.veil.CrimsonVeilVialItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MILostFavorCore.NAMESPACE);

    public static final DeferredItem<Item> RITUAL_KNIFE = ITEMS.register("ritual_knife", () -> new RitualKnifeItem(new Item.Properties()
            .rarity(Rarity.UNCOMMON)
            .attributes(KnifeForm.ARTHANA.attributes())
            .component(DataComponents.UNBREAKABLE, new Unbreakable(false))
            .component(MILFDataComponents.KNIFE_FORM, KnifeForm.ARTHANA)));

    public static final DeferredItem<Item> CRIMSON_VEIL_VIAL = ITEMS.register("crimson_veil_vial", () -> new CrimsonVeilVialItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final DeferredItem<Item> CRIMSON_VEIL_ELIXIR = ITEMS.register("crimson_veil_elixir", () -> new CrimsonVeilElixirItem(new Item.Properties()
            .rarity(Rarity.EPIC)
            .food(new FoodProperties.Builder().nutrition(1).alwaysEdible().build())));

    public static void register(IEventBus eventBus) {
        ITEMS.addAlias(MILostFavorCore.locate("sealed_gear"), ResourceLocation.fromNamespaceAndPath("apothic_spoils", "sealed_gear"));
        ITEMS.addAlias(MILostFavorCore.locate("faded_tome"), ResourceLocation.fromNamespaceAndPath("apothic_spoils", "faded_scroll"));
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("apothic_spoils", "faded_tome"), ResourceLocation.fromNamespaceAndPath("apothic_spoils", "faded_scroll"));
        ITEMS.addAlias(MILostFavorCore.locate("unknown_artifact"), ResourceLocation.fromNamespaceAndPath("dormant_treasures", "dormant_treasure"));
        ITEMS.addAlias(MILostFavorCore.locate("artifact_dust"), ResourceLocation.fromNamespaceAndPath("dormant_treasures", "treasure_dust"));
        ITEMS.register(eventBus);
    }
}
