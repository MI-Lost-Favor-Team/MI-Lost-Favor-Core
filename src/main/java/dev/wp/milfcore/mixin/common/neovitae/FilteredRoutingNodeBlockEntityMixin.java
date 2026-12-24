package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.common.blockentity.routing.FilteredRoutingNodeBlockEntity;
import dev.wp.milfcore.common.compat.neovitae.NodeCapabilities;
import dev.wp.milfcore.common.compat.neovitae.NodeCapabilityHolder;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Restriction(require = @Condition("neovitae"))
@Mixin(value = FilteredRoutingNodeBlockEntity.class, remap = false)
public abstract class FilteredRoutingNodeBlockEntityMixin implements NodeCapabilityHolder {
    @Unique
    private NodeCapabilities milf$capabilities;

    @Override
    public NodeCapabilities milf$capabilities() {
        if (milf$capabilities == null) milf$capabilities = new NodeCapabilities();
        return milf$capabilities;
    }
}
