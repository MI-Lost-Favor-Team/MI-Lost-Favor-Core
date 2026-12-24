package dev.wp.milfcore.common.compat.milf;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.StorageHelper;
import appeng.helpers.WirelessTerminalMenuHost;
import appeng.items.tools.powered.WirelessTerminalItem;
import appeng.menu.locator.MenuLocators;
import de.mari_023.ae2wtlib.api.registration.WTDefinition;
import de.mari_023.ae2wtlib.api.terminal.ItemWT;
import dev.saeta.milf.util.MaterialSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;

record TerminalSource(ServerPlayer player, WirelessTerminalMenuHost<?> host, IActionSource source) implements MaterialSource {
    private static final boolean AE2WTLIB = ModList.get().isLoaded("ae2wtlib_api");

    static void add(ServerPlayer player, ItemStack stack, LinkedSources sources) {
        if (!(stack.getItem() instanceof WirelessTerminalItem terminal)) return;
        if (AE2WTLIB && terminal instanceof ItemWT && WTDefinition.ofOrNull(stack) == null) return;
        IGrid grid = terminal.getLinkedGrid(stack, player.level(), null);
        if (grid == null) return;
        WirelessTerminalMenuHost<?> host = terminal.getMenuHost(player, MenuLocators.forStack(stack), null);
        if (host != null && host.getLinkStatus().connected()) sources.add(grid, new TerminalSource(player, host, IActionSource.ofPlayer(player, host)));
    }

    @Override
    public int count(Ingredient wanted, int limit) {
        int found = 0;
        for (ItemStack template : wanted.getItems()) {
            if (found >= limit) break;
            found += extract(template, limit - found, Actionable.SIMULATE);
        }
        return found;
    }

    @Override
    public List<ItemStack> take(Ingredient wanted, int amount) {
        List<ItemStack> taken = new ArrayList<>();
        int remaining = amount;
        for (ItemStack template : wanted.getItems()) {
            if (remaining <= 0) break;
            int extracted = extract(template, remaining, Actionable.MODULATE);
            if (extracted > 0) taken.add(template.copyWithCount(extracted));
            remaining -= extracted;
        }
        return taken;
    }

    @Override
    public void giveBack(ItemStack stack) {
        long inserted = StorageHelper.poweredInsert(host, host.getInventory(), AEItemKey.of(stack), stack.getCount(), source);
        ItemStack rest = stack.copyWithCount(stack.getCount() - (int) inserted);
        if (!rest.isEmpty() && !player.getInventory().add(rest)) player.drop(rest, false);
    }

    private int extract(ItemStack template, int amount, Actionable mode) {
        return (int) StorageHelper.poweredExtraction(host, host.getInventory(), AEItemKey.of(template), amount, source, mode);
    }
}
