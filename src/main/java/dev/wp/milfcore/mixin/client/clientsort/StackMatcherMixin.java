package dev.wp.milfcore.mixin.client.clientsort;

import dev.terminalmc.clientsort.client.order.StackMatcher;
import dev.wp.milfcore.client.compat.clientsort.MatcherComponents;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.component.DataComponentMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Restriction(require = @Condition("clientsort"))
@Mixin(value = StackMatcher.class, remap = false)
public abstract class StackMatcherMixin implements MatcherComponents {
    @Shadow
    @Final
    private DataComponentMap components;

    @Override
    public DataComponentMap milf$components() {
        return components;
    }
}
