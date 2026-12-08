package dev.wp.milfcore.mixin.common.immersiveengineering;

import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.arcfurnace.ArcFurnaceInputHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Restriction(require = @Condition("immersiveengineering"))
@Mixin(value = ArcFurnaceInputHandler.class, remap = false)
public abstract class ArcFurnaceInputHandlerMixin {
    @WrapMethod(method = "insertItem")
    private ItemStack milf$limitToStackSize(int slot, ItemStack stack, boolean simulate, Operation<ItemStack> original) {
        int max = stack.getMaxStackSize();
        if (stack.isEmpty() || stack.getCount() <= max) {
            return original.call(slot, stack, simulate);
        }
        ItemStack rest = original.call(slot, stack.copyWithCount(max), simulate);
        return stack.copyWithCount(stack.getCount() - max + rest.getCount());
    }
}
