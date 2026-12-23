package dev.wp.milfcore.mixin.client.clientsort;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.terminalmc.clientsort.client.order.CreativeSearchOrder;
import dev.wp.milfcore.client.compat.clientsort.IndexedStackPositions;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("clientsort"))
@Mixin(value = CreativeSearchOrder.class, remap = false)
public abstract class CreativeSearchOrderMixin {
    @WrapOperation(
            method = "<clinit>",
            remap = false,
            at = @At(value = "NEW", target = "Lit/unimi/dsi/fastutil/objects/Object2IntOpenHashMap;", remap = false)
    )
    private static Object2IntOpenHashMap milf$indexedMap(Operation<Object2IntOpenHashMap> original) {
        return new IndexedStackPositions();
    }
}
