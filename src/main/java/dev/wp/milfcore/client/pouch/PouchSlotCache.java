package dev.wp.milfcore.client.pouch;

import dev.wp.milfcore.common.pouch.TemporalPouches;
import ky.someone.mods.gag.item.TemporalPouchItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class PouchSlotCache {
    private Player player;
    private TemporalPouches.SlotLocation location;

    public ItemStack find(Player player) {
        ItemStack stack = current(player);
        if (!stack.isEmpty()) {
            return stack;
        }
        location = TemporalPouches.locate(player);
        return location == null ? ItemStack.EMPTY : TemporalPouches.stackAt(player, location);
    }

    public ItemStack current(Player player) {
        if (player != this.player) {
            this.player = player;
            this.location = null;
        }
        if (location == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = TemporalPouches.stackAt(player, location);
        if (stack.getItem() instanceof TemporalPouchItem) {
            return stack;
        }
        location = null;
        return ItemStack.EMPTY;
    }

    public void reset() {
        player = null;
        location = null;
    }
}
