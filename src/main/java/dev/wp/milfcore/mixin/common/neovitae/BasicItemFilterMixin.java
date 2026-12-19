package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.api.routing.IFilterKey;
import com.breakinblocks.neovitae.common.routing.BasicItemFilter;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.wp.milfcore.common.compat.neovitae.RoutingScanMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Restriction(require = @Condition("neovitae"))
@Mixin(value = BasicItemFilter.class, remap = false)
public abstract class BasicItemFilterMixin {
    @Shadow
    protected List<IFilterKey> requestList;

    @Shadow
    protected IItemHandler itemHandler;

    @Shadow
    public abstract boolean doStacksMatch(IFilterKey filterStack, ItemStack testStack);

    @Unique
    private final RoutingScanMemo.Scan milf$scan = new RoutingScanMemo.Scan();

    @Inject(method = "transferThroughInputFilter", at = @At("HEAD"), remap = false)
    private void milf$beginScan(CallbackInfoReturnable<Integer> cir) {
        milf$scan.begin(itemHandler.getSlots());
    }

    @Inject(method = "transferThroughInputFilter", at = @At("RETURN"), remap = false)
    private void milf$finishScan(CallbackInfoReturnable<Integer> cir) {
        milf$scan.finish(cir.getReturnValue());
    }

    @WrapOperation(
            method = "transferThroughInputFilter",
            remap = false,
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/items/IItemHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack milf$cachedStack(IItemHandler handler, int slot, Operation<ItemStack> original) {
        if (milf$scan.replaying()) {
            ItemStack cached = milf$scan.stack(slot);
            if (cached != null) {
                return cached;
            }
        }
        ItemStack stack = original.call(handler, slot);
        milf$scan.recordStack(slot, stack);
        return stack;
    }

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
        boolean matches = false;
        for (IFilterKey filterStack : requestList) {
            if (doStacksMatch(filterStack, inputStack)) {
                matches = true;
                break;
            }
        }
        if (!matches) {
            return ItemStack.EMPTY;
        }
        if (milf$scan.replaying()) {
            int cached = milf$scan.extractable(slot);
            if (cached >= 0) {
                return cached == 1 ? inputStack : ItemStack.EMPTY;
            }
        }
        ItemStack result = original.call(handler, slot, amount, simulate);
        milf$scan.recordExtractable(slot, !result.isEmpty());
        return result;
    }
}
