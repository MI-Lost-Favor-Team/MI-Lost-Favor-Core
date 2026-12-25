package dev.wp.milfcore.common.compat.ars_nouveau;

import com.hollingsworth.arsnouveau.client.container.CraftingTerminalMenu;
import com.hollingsworth.arsnouveau.client.container.StoredItemStack;
import com.hollingsworth.arsnouveau.common.block.tile.CraftingLecternTile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public final class LecternCrafting {
    private LecternCrafting() {
    }

    public static void fill(CraftingTerminalMenu menu, ServerPlayer player, int amount) {
        LecternTerminal terminal = (LecternTerminal) menu;
        CraftingLecternTile lectern = terminal.milf$lectern();
        CraftingContainer grid = lectern.getCraftingInv(player);
        ItemStack[] remainders = remainders(menu, grid);
        int batches = Math.min(amount, gridBatches(grid, remainders));
        if (batches <= 1) return;
        List<List<Integer>> groups = groups(grid, remainders);
        lectern.updateItems();
        Map<StoredItemStack, Long> stored = lectern.getStacks(terminal.milf$tab());
        for (List<Integer> group : groups) {
            ItemStack stack = grid.getItem(group.getFirst());
            long available = stored.getOrDefault(new StoredItemStack(stack), 0L);
            for (ItemStack held : player.getInventory().items) if (ItemStack.isSameItemSameComponents(held, stack)) available += held.getCount();
            batches = (int) Math.min(batches, 1 + available / group.size());
        }
        for (List<Integer> group : groups) {
            ItemStack stack = grid.getItem(group.getFirst()).copyWithCount(1);
            int needed = (batches - 1) * group.size();
            int taken = takeFromInventory(player.getInventory(), stack, needed);
            while (taken < needed) {
                StoredItemStack pulled = lectern.pullStack(new StoredItemStack(stack), needed - taken, terminal.milf$tab());
                if (pulled == null) break;
                taken += (int) pulled.getQuantity();
            }
            for (int i = 0; i < group.size(); i++) {
                int added = taken / group.size() + (i < taken % group.size() ? 1 : 0);
                grid.getItem(group.get(i)).grow(added);
            }
        }
        lectern.setChanged();
    }

    public static void craft(CraftingTerminalMenu menu, ServerPlayer player, int amount) {
        LecternTerminal terminal = (LecternTerminal) menu;
        CraftingContainer grid = terminal.milf$lectern().getCraftingInv(player);
        int result = menu.getResultSlotIndex();
        int batches = Math.min(amount, gridBatches(grid, remainders(menu, grid)));
        for (int i = 0; i < batches; i++) {
            ItemStack output = menu.getSlot(result).getItem();
            if (output.isEmpty() || !hasRoom(menu, player, grid, output)) return;
            menu.clicked(result, 0, ClickType.PICKUP, player);
            ItemStack crafted = menu.getCarried().copy();
            player.getInventory().add(crafted);
            menu.setCarried(crafted.isEmpty() ? ItemStack.EMPTY : crafted);
            if (!menu.getCarried().isEmpty()) return;
            ItemStack next = menu.getSlot(result).getItem();
            if (!next.isEmpty() && !ItemStack.isSameItemSameComponents(next, output)) return;
        }
    }

    private static ItemStack[] remainders(CraftingTerminalMenu menu, CraftingContainer grid) {
        ItemStack[] remainders = new ItemStack[grid.getContainerSize()];
        Arrays.fill(remainders, ItemStack.EMPTY);
        if (!(menu.getSlot(menu.getResultSlotIndex()).container instanceof ResultContainer result) || result.getRecipeUsed() == null
                || !(result.getRecipeUsed().value() instanceof CraftingRecipe recipe)) {
            return remainders;
        }
        CraftingInput.Positioned positioned = grid.asPositionedCraftInput();
        CraftingInput input = positioned.input();
        List<ItemStack> remaining = recipe.getRemainingItems(input);
        for (int row = 0; row < input.height(); row++) {
            for (int column = 0; column < input.width(); column++) {
                int index = column + row * input.width();
                if (index < remaining.size()) remainders[column + positioned.left() + (row + positioned.top()) * grid.getWidth()] = remaining.get(index);
            }
        }
        return remainders;
    }

    private static boolean kept(ItemStack stack, ItemStack remainder) {
        return !stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, remainder);
    }

    private static int gridBatches(CraftingContainer grid, ItemStack[] remainders) {
        int batches = Integer.MAX_VALUE;
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack stack = grid.getItem(i);
            if (!stack.isEmpty() && !kept(stack, remainders[i])) batches = Math.min(batches, stack.getMaxStackSize());
        }
        return batches == Integer.MAX_VALUE ? 1 : batches;
    }

    private static List<List<Integer>> groups(CraftingContainer grid, ItemStack[] remainders) {
        List<List<Integer>> groups = new ArrayList<>();
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack stack = grid.getItem(i);
            if (stack.isEmpty() || kept(stack, remainders[i])) continue;
            List<Integer> group = null;
            for (List<Integer> candidate : groups) if (ItemStack.isSameItemSameComponents(grid.getItem(candidate.getFirst()), stack)) group = candidate;
            if (group == null) groups.add(group = new ArrayList<>());
            group.add(i);
        }
        return groups;
    }

    private static int takeFromInventory(Inventory inventory, ItemStack stack, int needed) {
        int taken = 0;
        for (int i = 0; i < inventory.items.size() && taken < needed; i++) if (ItemStack.isSameItemSameComponents(inventory.items.get(i), stack)) taken += inventory.removeItem(i, needed - taken).getCount();
        return taken;
    }

    private static boolean hasRoom(CraftingTerminalMenu menu, ServerPlayer player, CraftingContainer grid, ItemStack output) {
        LecternTerminal terminal = (LecternTerminal) menu;
        ItemStack[] remainders = remainders(menu, grid);
        List<ItemStack> returned = new ArrayList<>();
        for (int i = 0; i < remainders.length; i++) if (!remainders[i].isEmpty() && !kept(grid.getItem(i), remainders[i])) merge(returned, remainders[i]);
        List<ItemStack> incoming = new ArrayList<>();
        for (ItemStack stack : returned) {
            ItemStack rejected = terminal.milf$lectern().pushStack(stack.copy(), terminal.milf$tab(), true);
            if (!rejected.isEmpty()) incoming.add(rejected);
        }
        incoming.add(output);
        return fits(player.getInventory(), incoming);
    }

    private static void merge(List<ItemStack> stacks, ItemStack added) {
        for (ItemStack stack : stacks) {
            if (ItemStack.isSameItemSameComponents(stack, added)) {
                stack.grow(added.getCount());
                return;
            }
        }
        stacks.add(added.copy());
    }

    private static boolean fits(Inventory inventory, List<ItemStack> incoming) {
        List<ItemStack> slots = new ArrayList<>(inventory.items.size());
        for (ItemStack stack : inventory.items) slots.add(stack.copy());
        for (ItemStack stack : incoming) {
            int limit = inventory.getMaxStackSize(stack);
            int left = stack.getCount();
            for (ItemStack slot : slots) {
                if (!ItemStack.isSameItemSameComponents(slot, stack)) continue;
                int moved = Math.clamp(limit - slot.getCount(), 0, left);
                slot.grow(moved);
                left -= moved;
            }
            for (int i = 0; i < slots.size() && left > 0; i++) {
                if (!slots.get(i).isEmpty()) continue;
                int moved = Math.min(limit, left);
                slots.set(i, stack.copyWithCount(moved));
                left -= moved;
            }
            if (left > 0) return false;
        }
        return true;
    }
}
