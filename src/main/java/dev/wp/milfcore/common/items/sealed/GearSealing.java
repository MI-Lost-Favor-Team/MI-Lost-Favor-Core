package dev.wp.milfcore.common.items.sealed;

import com.alessandro.astages.engine.loot.ALootProcessor;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.affix.ItemAffixes;
import dev.shadowsoffire.apotheosis.loot.AffixLootEntry;
import dev.shadowsoffire.apotheosis.loot.AffixLootRegistry;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootController;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.tiers.Constraints;
import dev.shadowsoffire.apotheosis.tiers.GenContext;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import dev.wp.milfcore.registries.MILFDataComponents;
import dev.wp.milfcore.registries.MILFItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.Util;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public final class GearSealing {
    private static final Map<LootCategory, GearGroup> GROUPS = Map.ofEntries(
            Map.entry(Apoth.LootCategories.MELEE_WEAPON, GearGroup.WEAPON),
            Map.entry(Apoth.LootCategories.TRIDENT, GearGroup.WEAPON),
            Map.entry(Apoth.LootCategories.BOW, GearGroup.WEAPON),
            Map.entry(Apoth.LootCategories.HELMET, GearGroup.ARMOR),
            Map.entry(Apoth.LootCategories.CHESTPLATE, GearGroup.ARMOR),
            Map.entry(Apoth.LootCategories.LEGGINGS, GearGroup.ARMOR),
            Map.entry(Apoth.LootCategories.BOOTS, GearGroup.ARMOR),
            Map.entry(Apoth.LootCategories.SHIELD, GearGroup.ARMOR),
            Map.entry(Apoth.LootCategories.BREAKER, GearGroup.TOOL),
            Map.entry(Apoth.LootCategories.SHEARS, GearGroup.TOOL)
    );

    private GearSealing() {
    }

    public static void sealLoot(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (loot.stream().noneMatch(GearSealing::hasAffixes)) {
            return;
        }
        GenContext genContext = GenContext.forLoot(context);
        if (genContext != null) {
            loot.replaceAll(stack -> hasAffixes(stack) ? seal(stack, genContext, context) : stack);
        }
    }

    private static boolean hasAffixes(ItemStack stack) {
        return stack.has(Apoth.Components.RARITY) && !stack.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY).isEmpty();
    }

    private static ItemStack seal(ItemStack found, GenContext genContext, LootContext context) {
        MinecraftServer server = context.getLevel().getServer();
        DynamicHolder<LootRarity> rarity = AffixHelper.getRarity(found);
        GearGroup group = GROUPS.get(LootCategory.forItem(found));
        if (group == null || !rarity.isBound() || UnsealingRecipe.find(server.getRecipeManager(), rarity.getId()).isEmpty()) {
            return found;
        }

        List<ItemStack> options = rollOptions(found, group, rarity.get(), genContext, context);
        if (options.size() < SealedChoice.OPTION_COUNT) {
            return found;
        }
        ItemStack sealed = new ItemStack(MILFItems.SEALED_GEAR.get());
        AffixHelper.setRarity(sealed, rarity.get());
        sealed.set(MILFDataComponents.SEALED_CHOICE, SealedChoice.close(server, group.id(), options));
        return sealed;
    }

    private static List<ItemStack> rollOptions(ItemStack found, GearGroup group, LootRarity rarity, GenContext genContext, LootContext context) {
        List<ItemStack> options = new ArrayList<>(List.of(found.copy()));
        Set<Item> used = new HashSet<>(Set.of(found.getItem()));
        Set<Item> restricted = new HashSet<>();
        Predicate<AffixLootEntry> suitable = entry -> GROUPS.get(entry.getType()) == group
                && (entry.rarities().isEmpty() || entry.rarities().contains(rarity))
                && !restricted.contains(entry.stack().getItem());

        while (options.size() < SealedChoice.OPTION_COUNT) {
            AffixLootEntry entry = pick(genContext, suitable.and(candidate -> !used.contains(candidate.stack().getItem())));
            if (entry == null) {
                entry = pick(genContext, suitable);
            }
            if (entry == null) {
                break;
            }
            ItemStack option = LootController.createLootItem(entry.stack(), entry.getType(), rarity, genContext);
            if (isRestricted(option, context)) {
                restricted.add(entry.stack().getItem());
            } else {
                used.add(option.getItem());
                options.add(option);
            }
        }
        Util.shuffle(options, genContext.rand());
        return options;
    }

    @Nullable
    private static AffixLootEntry pick(GenContext context, Predicate<AffixLootEntry> filter) {
        return AffixLootRegistry.INSTANCE.getRandomItem(context, Constraints.eval(context), filter);
    }

    private static boolean isRestricted(ItemStack option, LootContext context) {
        List<ItemStack> loot = new ArrayList<>(List.of(option));
        ALootProcessor.apply(loot.listIterator(), context);
        return loot.isEmpty() || loot.getFirst() != option;
    }
}
