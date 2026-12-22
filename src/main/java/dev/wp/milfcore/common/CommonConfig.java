package dev.wp.milfcore.common;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class CommonConfig {
    public static final ModConfigSpec.DoubleValue RARITY_UNCOMMON;
    public static final ModConfigSpec.DoubleValue RARITY_RARE;
    public static final ModConfigSpec.DoubleValue RARITY_EPIC;
    public static final ModConfigSpec.DoubleValue RARITY_MYTHIC;

    public static final ModConfigSpec.DoubleValue PURITY_CHIPPED;
    public static final ModConfigSpec.DoubleValue PURITY_FLAWED;
    public static final ModConfigSpec.DoubleValue PURITY_NORMAL;
    public static final ModConfigSpec.DoubleValue PURITY_FLAWLESS;
    public static final ModConfigSpec.DoubleValue PURITY_PERFECT;

    public static final ModConfigSpec.ConfigValue<List<? extends String>> TOME_ENCHANTMENT_BLACKLIST;

    private static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Clavis lock difficulty multipliers for Apotheosis loot. The item value is multiplied by these numbers.")
                .push("clavis_apotheosis");

        builder.comment("Affixed gear, by Apotheosis rarity.").push("rarity");
        RARITY_UNCOMMON = builder.defineInRange("uncommon", 5.0, 0.0, 10000.0);
        RARITY_RARE = builder.defineInRange("rare", 15.0, 0.0, 10000.0);
        RARITY_EPIC = builder.defineInRange("epic", 32.0, 0.0, 10000.0);
        RARITY_MYTHIC = builder.defineInRange("mythic", 50.0, 0.0, 10000.0);
        builder.pop();

        builder.comment("Gems, by purity.").push("purity");
        PURITY_CHIPPED = builder.defineInRange("chipped", 2.0, 0.0, 10000.0);
        PURITY_FLAWED = builder.defineInRange("flawed", 5.0, 0.0, 10000.0);
        PURITY_NORMAL = builder.defineInRange("normal", 10.0, 0.0, 10000.0);
        PURITY_FLAWLESS = builder.defineInRange("flawless", 32.0, 0.0, 10000.0);
        PURITY_PERFECT = builder.defineInRange("perfect", 50.0, 0.0, 10000.0);
        builder.pop(2);

        builder.comment("Faded tomes, which replace enchanted books found in loot.").push("faded_tomes");
        TOME_ENCHANTMENT_BLACKLIST = builder.comment("Enchantments that a faded tome never offers. Ids (minecraft:mending) or tags (#minecraft:treasure).")
                .defineListAllowEmpty("enchantment_blacklist", List.of(), () -> "minecraft:mending", CommonConfig::isIdOrTag);
        builder.pop();

        SPEC = builder.build();
    }

    private CommonConfig() {
    }

    private static boolean isIdOrTag(Object value) {
        return value instanceof String id && ResourceLocation.tryParse(id.startsWith("#") ? id.substring(1) : id) != null;
    }

    public static boolean isBlacklistedFromTomes(Holder<Enchantment> enchantment) {
        return TOME_ENCHANTMENT_BLACKLIST.get().stream().anyMatch(entry -> entry.startsWith("#")
                ? enchantment.is(TagKey.create(Registries.ENCHANTMENT, ResourceLocation.parse(entry.substring(1))))
                : enchantment.is(ResourceLocation.parse(entry)));
    }

    public static double rarityMultiplier(String rarity) {
        return switch (rarity) {
            case "uncommon" -> RARITY_UNCOMMON.get();
            case "rare" -> RARITY_RARE.get();
            case "epic" -> RARITY_EPIC.get();
            case "mythic" -> RARITY_MYTHIC.get();
            default -> 1.0;
        };
    }

    public static double purityMultiplier(String purity) {
        return switch (purity) {
            case "chipped" -> PURITY_CHIPPED.get();
            case "flawed" -> PURITY_FLAWED.get();
            case "normal" -> PURITY_NORMAL.get();
            case "flawless" -> PURITY_FLAWLESS.get();
            case "perfect" -> PURITY_PERFECT.get();
            default -> 1.0;
        };
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SPEC);
    }
}
