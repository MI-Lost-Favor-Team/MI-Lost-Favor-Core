package dev.wp.milfcore.common.compat.immersiveengineering;

import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.arcfurnace.ArcFurnaceLogic;
import blusunrize.immersiveengineering.common.register.IEItems;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.NotNull;

public record ArcFurnaceElectrodeHandler(IItemHandlerModifiable inventory) implements IItemHandler {
    @Override
    public int getSlots() {
        return ArcFurnaceLogic.ELECTRODE_COUNT;
    }

    @Override
    public @NotNull ItemStack getStackInSlot(int slot) {
        return inventory.getStackInSlot(ArcFurnaceLogic.FIRST_ELECTRODE_SLOT + slot);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (!isItemValid(slot, stack)) {
            return stack;
        }
        if (!getStackInSlot(slot).isEmpty()) {
            return stack;
        }
        ItemStack rest = inventory.insertItem(ArcFurnaceLogic.FIRST_ELECTRODE_SLOT + slot, stack.copyWithCount(1), simulate);
        return rest.isEmpty() ? stack.copyWithCount(stack.getCount() - 1) : stack;
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return stack.is(IEItems.Misc.GRAPHITE_ELECTRODE.get());
    }
}
