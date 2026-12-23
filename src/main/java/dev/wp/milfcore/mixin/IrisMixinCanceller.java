package dev.wp.milfcore.mixin;

import com.bawnorton.mixinsquared.api.MixinCanceller;

import java.util.List;

public final class IrisMixinCanceller implements MixinCanceller {
    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return mixinClassName.equals("net.irisshaders.iris.mixin.texture.MixinResourceLocation");
    }
}
