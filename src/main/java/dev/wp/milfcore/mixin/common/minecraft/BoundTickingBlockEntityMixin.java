package dev.wp.milfcore.mixin.common.minecraft;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wp.milfcore.common.tick.TickScope;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;

@Restriction(require = @Condition("sophisticatedcore"))
@Mixin(targets = "net.minecraft.world.level.chunk.LevelChunk$BoundTickingBlockEntity")
public abstract class BoundTickingBlockEntityMixin {
    @WrapMethod(method = "tick")
    private void milf$scopeBlockEntityTick(Operation<Void> original) {
        TickScope.enter();
        try {
            original.call();
        } finally {
            TickScope.exit();
        }
    }
}
