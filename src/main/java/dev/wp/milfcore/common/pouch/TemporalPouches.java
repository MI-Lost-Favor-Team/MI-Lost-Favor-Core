package dev.wp.milfcore.common.pouch;

import ky.someone.mods.gag.config.GAGConfig;
import ky.someone.mods.gag.item.TemporalPouchItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.Map;

public final class TemporalPouches {
    private TemporalPouches() {
    }

    public static ItemStack fullest(Player player) {
        SlotLocation location = locate(player);
        return location == null ? ItemStack.EMPTY : stackAt(player, location);
    }

    public static SlotLocation locate(Player player) {
        SlotLocation best = null;
        int bestGrains = -1;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof TemporalPouchItem) {
                int grains = TemporalPouchItem.getStoredGrains(stack);
                if (grains > bestGrains) {
                    best = new SlotLocation(false, i, null);
                    bestGrains = grains;
                }
            }
        }
        ICuriosItemHandler curios = CuriosApi.getCuriosInventory(player).orElse(null);
        if (curios == null) {
            return best;
        }
        for (Map.Entry<String, ICurioStacksHandler> entry : curios.getCurios().entrySet()) {
            ICurioStacksHandler stacks = entry.getValue();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack stack = stacks.getStacks().getStackInSlot(i);
                if (stack.getItem() instanceof TemporalPouchItem) {
                    int grains = TemporalPouchItem.getStoredGrains(stack);
                    if (grains > bestGrains) {
                        best = new SlotLocation(true, i, entry.getKey());
                        bestGrains = grains;
                    }
                }
            }
        }
        return best;
    }

    public static ItemStack stackAt(Player player, SlotLocation location) {
        if (!location.curio()) {
            if (location.index() < 0 || location.index() >= player.getInventory().getContainerSize()) {
                return ItemStack.EMPTY;
            }
            return player.getInventory().getItem(location.index());
        }
        ICuriosItemHandler curios = CuriosApi.getCuriosInventory(player).orElse(null);
        if (curios == null) {
            return ItemStack.EMPTY;
        }
        ICurioStacksHandler stacks = curios.getCurios().get(location.curioId());
        if (stacks == null || location.index() < 0 || location.index() >= stacks.getSlots()) {
            return ItemStack.EMPTY;
        }
        return stacks.getStacks().getStackInSlot(location.index());
    }

    public static long storedTimeSeconds(ItemStack stack) {
        long grains = TemporalPouchItem.getStoredGrains(stack);
        return grains * GAGConfig.temporalPouch.durationPerUse() / GAGConfig.temporalPouch.grainsUsed();
    }

    public record SlotLocation(boolean curio, int index, String curioId) {
    }
}
