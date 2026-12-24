package dev.wp.milfcore.common.compat.milf;

import com.github.jarva.arsadditions.common.item.curios.WarpIndex;
import com.github.jarva.arsadditions.common.item.data.WarpBindData;
import com.hollingsworth.arsnouveau.api.item.inv.FilterableItemHandler;
import com.hollingsworth.arsnouveau.client.container.StoredItemStack;
import com.hollingsworth.arsnouveau.common.block.tile.CraftingLecternTile;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import dev.saeta.milf.util.MaterialSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;

record LecternSource(ServerPlayer player, CraftingLecternTile lectern) implements MaterialSource {
    static void add(ServerPlayer player, ItemStack stack, LinkedSources sources) {
        if (!(stack.getItem() instanceof WarpIndex index)) return;
        WarpBindData data = WarpBindData.fromItemStack(stack).orElse(null);
        if (data == null || !index.canActivate(player.level(), stack, player, InteractionHand.MAIN_HAND)) return;
        ServerLevel level = player.server.getLevel(data.dimension());
        if (level == null || !level.isLoaded(data.blockPos()) || !level.getBlockState(data.blockPos()).is(BlockRegistry.CRAFTING_LECTERN.get())) return;
        if (!(level.getBlockEntity(data.blockPos()) instanceof CraftingLecternTile tile)) return;
        CraftingLecternTile main = tile.getMainLectern();
        if (main != null) sources.add(main, new LecternSource(player, main));
    }

    @Override
    public int count(Ingredient wanted, int limit) {
        ItemStack[] templates = wanted.getItems();
        long found = 0;
        for (FilterableItemHandler filterable : lectern.getInvManager(null).getInventory()) {
            IItemHandler handler = filterable.getHandler();
            for (int slot = 0; slot < handler.getSlots() && found < limit; slot++) {
                ItemStack stored = handler.getStackInSlot(slot);
                if (matches(templates, stored) && !handler.extractItem(slot, 1, true).isEmpty()) found += stored.getCount();
            }
        }
        return (int) Math.min(found, limit);
    }

    @Override
    public List<ItemStack> take(Ingredient wanted, int amount) {
        List<ItemStack> taken = new ArrayList<>();
        int remaining = amount;
        for (ItemStack template : wanted.getItems()) {
            while (remaining > 0) {
                StoredItemStack pulled = lectern.pullStack(new StoredItemStack(template), remaining, null);
                if (pulled == null) break;
                ItemStack stack = pulled.getActualStack();
                taken.add(stack);
                remaining -= stack.getCount();
            }
        }
        return taken;
    }

    @Override
    public void giveBack(ItemStack stack) {
        ItemStack rest = lectern.pushStack(stack, null);
        if (!rest.isEmpty() && !player.getInventory().add(rest)) player.drop(rest, false);
    }

    private static boolean matches(ItemStack[] templates, ItemStack stored) {
        for (ItemStack template : templates) {
            if (ItemStack.isSameItemSameComponents(stored, template)) return true;
        }
        return false;
    }
}
