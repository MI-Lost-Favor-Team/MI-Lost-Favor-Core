package dev.wp.milfcore.mixin;

import com.bawnorton.mixinsquared.canceller.MixinCancellerRegistrar;
import me.fallenbreath.conditionalmixin.api.mixin.RestrictiveMixinConfigPlugin;

import java.util.List;
import java.util.Set;

/**
 * Mixin gating lives in {@code @Restriction} on the mixin classes; this plugin only has to extend
 * {@link RestrictiveMixinConfigPlugin} for it to be read in {@code shouldApplyMixin}.
 */
public class MixinPlugin extends RestrictiveMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
        super.onLoad(mixinPackage);
        MixinCancellerRegistrar.register(new ElysiumMixinCanceller());
        MixinCancellerRegistrar.register(new CitResewnMixinCanceller());
        MixinCancellerRegistrar.register(new IrisMixinCanceller());
        MixinCancellerRegistrar.register(new FwaMixinCanceller());
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }
}
