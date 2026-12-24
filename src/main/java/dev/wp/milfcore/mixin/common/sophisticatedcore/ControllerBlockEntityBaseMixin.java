package dev.wp.milfcore.mixin.common.sophisticatedcore;

import dev.wp.milfcore.common.util.TickScope;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import net.p3pp3rf1y.sophisticatedcore.controller.ControllerBlockEntityBase;
import net.p3pp3rf1y.sophisticatedcore.controller.ControllerStorageKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.ref.WeakReference;
import java.util.List;

@Restriction(require = @Condition("sophisticatedcore"))
@Mixin(value = ControllerBlockEntityBase.class, remap = false)
public abstract class ControllerBlockEntityBaseMixin {
    @Shadow
    @Final
    private List<ControllerStorageKey> storageKeys;

    @Shadow
    private List<Integer> baseIndexes;

    @Shadow
    private WeakReference<IItemHandlerModifiable>[] cachedHandlers;

    @Shadow
    private boolean runtimeUnloaded;

    @Unique
    private long[] milf$verifiedEpoch = new long[0];

    @Unique
    private int milf$lastIndex;

    @Inject(method = "getIndexForSlot", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$binarySearchIndex(int slot, CallbackInfoReturnable<Integer> cir) {
        if (slot < 0) {
            cir.setReturnValue(-1);
            return;
        }
        int size = baseIndexes.size();
        for (int hint = milf$lastIndex, end = hint + 2; hint < end && hint < size; hint++) {
            if (slot < baseIndexes.get(hint) && (hint == 0 || slot >= baseIndexes.get(hint - 1))) {
                milf$lastIndex = hint;
                cir.setReturnValue(hint);
                return;
            }
        }
        int low = 0;
        int high = size;
        while (low < high) {
            int mid = (low + high) >>> 1;
            if (slot - baseIndexes.get(mid) < 0) high = mid;
            else low = mid + 1;
        }
        if (low < size) milf$lastIndex = low;
        cir.setReturnValue(low < size ? low : -1);
    }

    @Inject(method = "getHandlerFromIndex", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$reuseVerifiedHandler(int index, CallbackInfoReturnable<IItemHandlerModifiable> cir) {
        if (runtimeUnloaded || index < 0 || index >= milf$verifiedEpoch.length || index >= cachedHandlers.length
                || !TickScope.active() || milf$verifiedEpoch[index] != TickScope.epoch()) {
            return;
        }
        WeakReference<IItemHandlerModifiable> ref = cachedHandlers[index];
        IItemHandlerModifiable handler = ref == null ? null : ref.get();
        if (handler != null) cir.setReturnValue(handler);
    }

    @Inject(method = "getHandlerFromIndex", at = @At("RETURN"), remap = false)
    private void milf$markHandlerVerified(int index, CallbackInfoReturnable<IItemHandlerModifiable> cir) {
        if (!TickScope.active() || index < 0 || index >= storageKeys.size() || cir.getReturnValue() == EmptyItemHandler.INSTANCE) return;
        if (milf$verifiedEpoch.length < storageKeys.size()) milf$verifiedEpoch = new long[storageKeys.size()];
        milf$verifiedEpoch[index] = TickScope.epoch();
    }
}
