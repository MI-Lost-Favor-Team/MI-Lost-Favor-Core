package dev.wp.milfcore.mixin;

import com.bawnorton.mixinsquared.api.MixinCanceller;

import java.util.List;
import java.util.Set;

public final class ElysiumMixinCanceller implements MixinCanceller {
    private static final Set<String> CANCELLED = Set.of(
            "net.jadenxgamer.elysium_api.impl.mixin.item.ItemStackMixin",
            "net.jadenxgamer.elysium_api.impl.mixin.item.IItemExtensionMixin"
    );

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return CANCELLED.contains(mixinClassName);
    }
}
