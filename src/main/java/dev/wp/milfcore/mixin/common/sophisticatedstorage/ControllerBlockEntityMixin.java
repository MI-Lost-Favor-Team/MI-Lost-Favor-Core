package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wp.milfcore.common.util.TickScope;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.p3pp3rf1y.sophisticatedstorage.block.ControllerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = ControllerBlockEntity.class, remap = false)
public abstract class ControllerBlockEntityMixin {
    @Unique
    private record SharedDelegates(long epoch, List<IFluidHandler> handlers) {
    }

    @Unique
    private volatile SharedDelegates milf$shared;

    @WrapMethod(method = "lambda$getExternalFluidHandler$0", remap = false)
    private List<IFluidHandler> milf$shareDelegates(Operation<List<IFluidHandler>> original) {
        if (!TickScope.active()) {
            return original.call();
        }
        long epoch = TickScope.epoch();
        SharedDelegates cached = milf$shared;
        if (cached != null && cached.epoch() == epoch) {
            return cached.handlers();
        }
        List<IFluidHandler> handlers = original.call();
        milf$shared = new SharedDelegates(epoch, handlers);
        return handlers;
    }
}
