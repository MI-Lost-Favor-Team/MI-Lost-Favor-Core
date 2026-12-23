package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.api.routing.IFilterKey;
import com.breakinblocks.neovitae.api.routing.IItemFilter;
import com.breakinblocks.neovitae.common.routing.BasicItemFilter;
import dev.wp.milfcore.common.compat.neovitae.RoutingOutputRejection;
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
import org.spongepowered.asm.mixin.injection.Redirect;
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

    @Unique
    private IItemFilter milf$output;

    @Unique
    private ItemStack milf$last;

    @Inject(method = "transferThroughInputFilter", at = @At("HEAD"), remap = false)
    private void milf$beginScan(IItemFilter outputFilter, int maxTransfer, CallbackInfoReturnable<Integer> cir) {
        milf$output = outputFilter;
        milf$scan.begin(itemHandler.getSlots());
    }

    @Inject(method = "transferThroughInputFilter", at = @At("RETURN"), remap = false)
    private void milf$finishScan(IItemFilter outputFilter, int maxTransfer, CallbackInfoReturnable<Integer> cir) {
        milf$output = null;
        milf$last = null;
        milf$scan.finish(cir.getReturnValue());
    }

    @Redirect(
            method = "transferThroughInputFilter",
            remap = false,
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/items/IItemHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack milf$cachedStack(IItemHandler handler, int slot) {
        ItemStack stack = null;
        if (milf$scan.replaying()) {
            stack = milf$scan.stack(slot);
        }
        if (stack == null) {
            stack = handler.getStackInSlot(slot);
            milf$scan.recordStack(slot, stack);
        }
        if (RoutingOutputRejection.rejects(milf$output, stack)) {
            stack = ItemStack.EMPTY;
        }
        milf$last = stack;
        return stack;
    }

    @Redirect(
            method = "transferThroughInputFilter",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/items/IItemHandler;extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;",
                    ordinal = 0
            )
    )
    private ItemStack milf$matchBeforeSimulatedExtract(IItemHandler handler, int slot, int amount, boolean simulate) {
        ItemStack inputStack = milf$last;
        boolean matches = false;
        for (int i = 0, size = requestList.size(); i < size; i++) {
            if (doStacksMatch(requestList.get(i), inputStack)) {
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
        ItemStack result = handler.extractItem(slot, amount, simulate);
        milf$scan.recordExtractable(slot, !result.isEmpty());
        return result;
    }

    @Redirect(
            method = "transferThroughInputFilter",
            remap = false,
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/items/IItemHandler;getSlots()I")
    )
    private int milf$hoistedSlots(IItemHandler handler) {
        return milf$scan.slots();
    }

    @Redirect(
            method = "initializeFilter(Ljava/util/List;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/neoforged/neoforge/items/IItemHandler;Z)V",
            remap = false,
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/items/IItemHandler;getSlots()I")
    )
    private int milf$skipScanWithoutKeys(IItemHandler handler) {
        return requestList.isEmpty() ? 0 : handler.getSlots();
    }
}
