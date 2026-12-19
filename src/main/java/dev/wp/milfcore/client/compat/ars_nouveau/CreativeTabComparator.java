package dev.wp.milfcore.client.compat.ars_nouveau;

import com.hollingsworth.arsnouveau.client.container.StoredItemStack;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.neoforged.neoforge.client.CreativeModeTabSearchRegistry;

import java.util.Collection;
import java.util.List;

public final class CreativeTabComparator implements StoredItemStack.IStoredItemStackComparator {
    public static final int TYPE = 2;

    private final Order order;
    private boolean reversed;

    public CreativeTabComparator(boolean reversed) {
        this.reversed = reversed;
        this.order = Order.build();
    }

    @Override
    public int compare(StoredItemStack first, StoredItemStack second) {
        int result = Integer.compare(this.order.position(first.getStack()), this.order.position(second.getStack()));
        if (result == 0) {
            result = first.getDisplayName().compareTo(second.getDisplayName());
        }
        return this.reversed ? -result : result;
    }

    @Override
    public boolean isReversed() {
        return this.reversed;
    }

    @Override
    public void setReversed(boolean reversed) {
        this.reversed = reversed;
    }

    @Override
    public int type() {
        return TYPE;
    }

    private record Order(Object2IntMap<Item> itemPositions, Object2IntMap<ItemStack> stackPositions) {
        private static Order build() {
            buildTabs();
            Collection<ItemStack> displayed = CreativeModeTabs.searchTab().getDisplayItems();
            Object2IntMap<Item> itemPositions = new Object2IntOpenHashMap<>(displayed.size());
            itemPositions.defaultReturnValue(Integer.MAX_VALUE);
            Object2IntMap<ItemStack> stackPositions = new Object2IntOpenCustomHashMap<>(displayed.size(), ItemStackLinkedSet.TYPE_AND_TAG);
            stackPositions.defaultReturnValue(-1);
            int position = 0;
            for (ItemStack stack : displayed) {
                if (stack.isEmpty()) {
                    continue;
                }
                itemPositions.putIfAbsent(stack.getItem(), position);
                stackPositions.putIfAbsent(stack, position);
                position++;
            }
            return new Order(itemPositions, stackPositions);
        }

        private static void buildTabs() {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player == null || !CreativeModeTabs.searchTab().getDisplayItems().isEmpty()) {
                return;
            }
            HolderLookup.Provider registries = player.level().registryAccess();
            boolean permissions = player.canUseGameMasterBlocks() && minecraft.options.operatorItemsTab().get();
            if (!CreativeModeTabs.tryRebuildTabContents(player.connection.enabledFeatures(), permissions, registries)) {
                return;
            }
            SessionSearchTrees searchTrees = player.connection.searchTrees();
            for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
                if (tab.hasSearchBar()) {
                    List<ItemStack> items = List.copyOf(tab.getDisplayItems());
                    searchTrees.updateCreativeTooltips(registries, items, CreativeModeTabSearchRegistry.getNameSearchKey(tab));
                    searchTrees.updateCreativeTags(items, CreativeModeTabSearchRegistry.getTagSearchKey(tab));
                }
            }
        }

        private int position(ItemStack stack) {
            int position = this.stackPositions.getInt(stack);
            return position >= 0 ? position : this.itemPositions.getInt(stack.getItem());
        }
    }
}
