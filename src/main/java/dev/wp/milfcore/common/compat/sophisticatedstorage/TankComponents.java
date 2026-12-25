package dev.wp.milfcore.common.compat.sophisticatedstorage;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankItemContents;
import net.p3pp3rf1y.sophisticatedstorage.init.ModDataComponents;
import net.p3pp3rf1y.sophisticatedstorage.item.TankBlockItem;

import java.util.function.Supplier;

public final class TankComponents {
    private static final String REMEMBERED_TAG = "milf:locked_fluid";

    private TankComponents() {
    }

    public static void trim(ItemStack stack) {
        if (!(stack.getItem() instanceof TankBlockItem item)) return;
        remove(stack, ModCoreDataComponents.SORT_BY);
        remove(stack, ModCoreDataComponents.NUMBER_OF_INVENTORY_SLOTS);
        removeDefault(stack, ModDataComponents.TANK_ITEM_MODE, TankBlockItem.Mode.PLACE_TANK);
        if (!stack.has(ModDataComponents.TANK_UPGRADES)) removeDefault(stack, ModCoreDataComponents.NUMBER_OF_UPGRADE_SLOTS, ((TankBlock) item.getBlock()).getTier().upgradeSlots());
    }

    public static void trimEmptied(ItemStack stack) {
        if (TankItemContents.hasContents(stack) || stack.has(ModCoreDataComponents.LINKED_STORAGE_ENDPOINT)) return;
        remove(stack, ModDataComponents.PACKED);
        remove(stack, ModCoreDataComponents.STORAGE_UUID);
        removeDefault(stack, ModDataComponents.TANK_HEIGHT, 1);
        removeDefault(stack, ModDataComponents.LOCKED, false);
        removeDefault(stack, ModDataComponents.LOCK_VISIBLE, true);
        removeDefault(stack, ModDataComponents.SHOWS_TIER, true);
        removeDefault(stack, ModDataComponents.UPGRADES_VISIBLE, false);
    }

    public static void writeRemembered(ItemStack stack, CompoundTag fluid) {
        if (fluid.isEmpty() && !stack.has(DataComponents.CUSTOM_DATA)) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (fluid.isEmpty()) tag.remove(REMEMBERED_TAG);
            else tag.put(REMEMBERED_TAG, fluid.copy());
        });
    }

    public static CompoundTag readRemembered(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null || !data.contains(REMEMBERED_TAG) ? new CompoundTag() : data.copyTag().getCompound(REMEMBERED_TAG);
    }

    private static void remove(ItemStack stack, Supplier<? extends DataComponentType<?>> type) {
        if (stack.has(type.get())) stack.remove(type.get());
    }

    private static <T> void removeDefault(ItemStack stack, Supplier<DataComponentType<T>> type, T value) {
        if (value.equals(stack.get(type.get()))) stack.remove(type.get());
    }
}
