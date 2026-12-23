package dev.wp.milfcore.mixin;

import com.bawnorton.mixinsquared.api.MixinCanceller;

import java.util.List;
import java.util.Set;

public final class CitResewnMixinCanceller implements MixinCanceller {
    private static final Set<String> CANCELLED = Set.of(
            "schm.shsupercm.citresewn.mixin.types.item.ItemStackMixin",
            "schm.shsupercm.citresewn.mixin.types.armor.ItemStackMixin",
            "schm.shsupercm.citresewn.mixin.types.elytra.ItemStackMixin",
            "schm.shsupercm.citresewn.mixin.types.enchantment.ItemStackMixin"
    );

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return CANCELLED.contains(mixinClassName);
    }
}
