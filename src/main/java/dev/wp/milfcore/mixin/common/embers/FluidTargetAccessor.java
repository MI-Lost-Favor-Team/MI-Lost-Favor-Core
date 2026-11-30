package dev.wp.milfcore.mixin.common.embers;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Restriction(require = @Condition("embers"))
@Mixin(targets = "com.rekindled.embers.blockentity.PipeNetworkUtil$FluidTarget", remap = false)
public interface FluidTargetAccessor {
    @Invoker(value = "path", remap = false)
    List<?> milf$path();
}
