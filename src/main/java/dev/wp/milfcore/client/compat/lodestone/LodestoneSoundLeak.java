package dev.wp.milfcore.client.compat.lodestone;

import dev.wp.milfcore.mixin.client.lodestone.CachedBlockEntitySoundInstanceAccessor;

public final class LodestoneSoundLeak {
    private LodestoneSoundLeak() {
    }

    public static void clear() {
        CachedBlockEntitySoundInstanceAccessor.milf$activeSounds().clear();
    }
}
