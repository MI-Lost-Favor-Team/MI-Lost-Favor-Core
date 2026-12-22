package dev.wp.milfcore.common.items.sealed;

import dev.wp.milfcore.common.CommonConfig;
import dev.wp.milfcore.registries.MILFDataComponents;
import dev.wp.milfcore.registries.MILFItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class TomeSealing {
    private TomeSealing() {
    }

    public static void sealLoot(ObjectArrayList<ItemStack> loot, LootContext context) {
        loot.replaceAll(stack -> stack.is(Items.ENCHANTED_BOOK) ? seal(stack, context) : stack);
    }

    private static ItemStack seal(ItemStack book, LootContext context) {
        MinecraftServer server = context.getLevel().getServer();
        ItemEnchantments found = book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (found.isEmpty() || UnsealingRecipe.find(server.getRecipeManager(), FadedTomeItem.UNSEALING_TARGET).isEmpty()) {
            return book;
        }

        List<Holder<Enchantment>> kept = shuffleAllowed(found.keySet().stream(), context);
        List<Holder<Enchantment>> random = shuffleAllowed(server.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getOrCreateTag(EnchantmentTags.ON_RANDOM_LOOT).stream()
                .filter(enchantment -> !enchantment.is(EnchantmentTags.CURSE) && !kept.contains(enchantment)), context);
        if (kept.size() + random.size() < SealedChoice.OPTION_COUNT) {
            return book;
        }

        String theme = theme(kept.isEmpty() ? random.getFirst() : kept.getFirst());
        Set<Holder<Enchantment>> picked = new LinkedHashSet<>(kept);
        random.stream().filter(enchantment -> theme(enchantment).equals(theme)).forEach(picked::add);
        picked.addAll(random);

        List<ItemStack> options = Util.toShuffledList(picked.stream().limit(SealedChoice.OPTION_COUNT).map(enchantment -> kept.contains(enchantment)
                ? EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, found.getLevel(enchantment)))
                : randomLevelBook(enchantment, context)), context.getRandom());
        ItemStack tome = new ItemStack(MILFItems.FADED_TOME.get());
        tome.set(MILFDataComponents.SEALED_CHOICE, SealedChoice.close(server, theme, options));
        return tome;
    }

    private static List<Holder<Enchantment>> shuffleAllowed(Stream<Holder<Enchantment>> enchantments, LootContext context) {
        return Util.toShuffledList(enchantments.filter(enchantment -> !CommonConfig.isBlacklistedFromTomes(enchantment)), context.getRandom());
    }

    private static ItemStack randomLevelBook(Holder<Enchantment> enchantment, LootContext context) {
        return EnchantRandomlyFunction.randomEnchantment().withEnchantment(enchantment).build().apply(new ItemStack(Items.BOOK), context);
    }

    private static String theme(Holder<Enchantment> enchantment) {
        List<GearGroup> groups = Arrays.stream(GearGroup.values()).filter(group -> group.accepts(enchantment)).toList();
        return groups.size() == 1 ? groups.getFirst().id() : "any";
    }
}
