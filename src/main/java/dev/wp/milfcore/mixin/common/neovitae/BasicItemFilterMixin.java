package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.api.routing.IFilterKey;
import com.breakinblocks.neovitae.common.routing.BasicItemFilter;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Restriction(require = @Condition("neovitae"))
@Mixin(value = BasicItemFilter.class, remap = false)
public abstract class BasicItemFilterMixin {
    @Shadow
    protected List<IFilterKey> requestList;

    @Shadow
    public abstract boolean doStacksMatch(IFilterKey filterStack, ItemStack testStack);

    @WrapOperation(
            method = "transferThroughInputFilter",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/items/IItemHandler;extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;",
                    ordinal = 0
            )
    )
    private ItemStack milf$matchBeforeSimulatedExtract(IItemHandler handler, int slot, int amount, boolean simulate, Operation<ItemStack> original, @Local ItemStack inputStack) {
        for (IFilterKey filterStack : requestList) {
            if (doStacksMatch(filterStack, inputStack)) {
                return original.call(handler, slot, amount, simulate);
            }
        }
        return ItemStack.EMPTY;
    }
}
