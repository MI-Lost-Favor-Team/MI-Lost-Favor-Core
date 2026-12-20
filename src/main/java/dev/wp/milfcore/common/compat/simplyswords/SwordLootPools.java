package dev.wp.milfcore.common.compat.simplyswords;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.sweenus.simplyswords.util.ModLootTableModifiers;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class SwordLootPools {
    private static final String NAMESPACE = "simplyswords";
    private static final List<String> WEAPONS = List.of(
            "longsword", "twinblade", "rapier", "cutlass", "katana", "spear", "glaive", "warglaive",
            "sai", "claymore", "greathammer", "chakram", "greataxe", "scythe", "halberd");
    public static final Set<ResourceLocation> STANDARD = weapons("iron", "gold");
    public static final Set<ResourceLocation> RARE = weapons("diamond");
    public static final TagKey<Item> STANDARD_TAG = TagKey.create(Registries.ITEM, MILostFavorCore.locate("loot/simplyswords/standard"));
    public static final TagKey<Item> RARE_TAG = TagKey.create(Registries.ITEM, MILostFavorCore.locate("loot/simplyswords/rare"));
    private static final TagKey<Item> UNIQUES_TAG = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(NAMESPACE, "lootable_uniques"));

    private SwordLootPools() {
    }

    public static TagKey<Item> tag(Set<ResourceLocation> items) {
        if (items.equals(STANDARD)) {
            return STANDARD_TAG;
        }
        if (items.equals(RARE)) {
            return RARE_TAG;
        }
        if (items.stream().allMatch(SwordLootPools::isUnique)) {
            return UNIQUES_TAG;
        }
        return null;
    }

    private static boolean isUnique(ResourceLocation id) {
        return id.getNamespace().equals(NAMESPACE) && ModLootTableModifiers.isLootableUnique(BuiltInRegistries.ITEM.get(id));
    }

    private static Set<ResourceLocation> weapons(String... materials) {
        return Set.of(materials).stream()
                .flatMap(material -> WEAPONS.stream().map(weapon -> ResourceLocation.fromNamespaceAndPath(NAMESPACE, material + "_" + weapon)))
                .collect(Collectors.toUnmodifiableSet());
    }
}