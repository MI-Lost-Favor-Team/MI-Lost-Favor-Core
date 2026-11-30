package dev.wp.milfcore.mixin.common.embers;

import com.rekindled.embers.blockentity.PipeBlockEntityBase;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Restriction(require = @Condition("embers"))
@Mixin(targets = "com.rekindled.embers.blockentity.PipeNetworkUtil$PipeStep", remap = false)
public interface PipeStepAccessor {
    @Invoker(value = "pipe", remap = false)
    PipeBlockEntityBase milf$pipe();
}
