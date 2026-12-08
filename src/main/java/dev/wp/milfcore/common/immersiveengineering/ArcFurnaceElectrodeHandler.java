package dev.wp.milfcore.common.immersiveengineering;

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
        return inventory.insertItem(ArcFurnaceLogic.FIRST_ELECTRODE_SLOT + slot, stack, simulate);
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return inventory.getSlotLimit(ArcFurnaceLogic.FIRST_ELECTRODE_SLOT + slot);
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return stack.is(IEItems.Misc.GRAPHITE_ELECTRODE.get());
    }
}
